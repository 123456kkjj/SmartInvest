package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.config.SystemUserConfig;
import com.grgbanking.wangdao.base.constant.UserDataSourceConstant;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.utils.TokenUtil;
import com.grgbanking.wangdao.converter.SysUserConverter;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.user.*;
import com.grgbanking.wangdao.mapper.SysUserMapper;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import com.grgbanking.wangdao.service.system.ISysUserRoleService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import com.grgbanking.wangdao.utils.AESUtils;
import com.wuwenze.poi.ExcelKit;
import com.wuwenze.poi.handler.ExcelReadHandler;
import com.wuwenze.poi.pojo.ExcelErrorField;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import com.google.common.collect.Lists;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@Service
@Slf4j
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper,SysUser>
        implements ISysUserService {

    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private SysUserConverter userConverter;
    @Resource
    private BCryptPasswordEncoder passwordEncoder;
    @Resource
    private ISysUserRoleService userRoleService;
    @Resource
    private SystemUserConfig systemUserConfig;
    @Resource
    private IChatAuthService chatAuthService;
    @Resource
    private TokenUtil tokenUtil;

    @Override
    public SysUser saveSysUser(SaveSysUserModel saveSysUserModel) {
        // 数据校验
        this.saveValidate(null, saveSysUserModel);
        SysUser sysUser = userConverter.saveRequestToEntity(saveSysUserModel);
        if (Objects.isNull(sysUser.getHierarchy())) {
            // 添加用户默认等级是 1，不是管理员权限
            sysUser.setHierarchy((short) 1);
        }
        // 保存密码使用bCryptPasswordEncoder加密
        sysUser.setPassword(passwordEncoder.encode(saveSysUserModel.getPassword()));
        sysUser.setPasswdPlaintext(saveSysUserModel.getPassword());
        sysUser.setDataSource(Optional.ofNullable(saveSysUserModel.getDataSource()).orElse(UserDataSourceConstant.PC.getValue()));
        sysUser.setDataIdentify(Optional.ofNullable(saveSysUserModel.getDataIdentify()).orElse(UUID.fastUUID().toString(true)));
        Assert.isTrue(this.save(sysUser),"添加失败");

        // 添加默认角色
        userRoleService.addDefaultRole(sysUser.getId());

        return sysUser;
    }

    @Override
    public SysUser selectUserByUserName(String username) {
        return this.baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
    }

    @Override
    public SysUser selectUserByOpenid(String openid) {
        return this.baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDataIdentify, openid));
    }

    @Override
    public SysUser selectUserByPhone(String phoneNumber) {
        return this.baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getPhone, phoneNumber));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void deleteSysUser(Long id) {
        SysUser entity = getUserByIdThrowExceptionIfNotFound(id);
        Assert.isFalse(entity.getUsername().equals(systemUserConfig.getAdminUser()), "管理员账号不可删除");

        boolean result = this.removeById(id);

        if (result) {
            // 删除用户角色关系
            userRoleService.deleteByUserId(id);
            // 删除用户-助手权限
            chatAuthService.deleteByUserId(id);
        }

        Assert.isTrue(result,"删除失败");
    }

    @Override
    public void updateSysUser(Long id, SaveSysUserModel saveSysUserModel) {
        SysUser entity = getUserByIdThrowExceptionIfNotFound(id);
        // 数据校验
        this.saveValidate(id, saveSysUserModel);

        if (entity.getUsername().equals(systemUserConfig.getAdminUser())) {
            Assert.isFalse(saveSysUserModel.getUsername().equals(systemUserConfig.getAdminUser()), "管理员账号不可修改");
        }

        userConverter.updateRequestToEntity(saveSysUserModel, entity);
        Assert.isTrue(this.updateById(entity),"修改失败");
    }

    @Override
    public int updatePassword(@NonNull String oldPassword, @NonNull String newPassword) {
        Long userId = AuthenticationContextHolder.getUserId();
        SysUser user = getUserByIdThrowExceptionIfNotFound(userId);
        Assert.isTrue(passwordEncoder.matches(oldPassword, user.getPassword()),
                "旧密码输入错误，可联系管理员重置密码");
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswdPlaintext(newPassword);
        int rows = this.baseMapper.updateById(user);
        // 修改密码成功后注销该用户所有登录会话，强制重新登录
        tokenUtil.delLoginUserByUserId(String.valueOf(userId));
        return rows;
    }

    @Override
    public int resetUserPassword(@NonNull Long id, @NonNull String pwd) {
        // 密码解码
        String password = AESUtils.decrypt(pwd, AESUtils.DEFAULT_KEY);
        Assert.notBlank(password, "密码错误");

        // 只有admin账号才能直接使用新密码覆盖旧密码
        SysUser user = getUserByIdThrowExceptionIfNotFound(id);
        user.setPassword(passwordEncoder.encode(password));
        user.setPasswdPlaintext(password);
        return this.baseMapper.updateById(user);
    }

    @Override
    public String viewUserPassword(@NonNull Long id) {
        // 只有admin账号才能直接查看
        Assert.isTrue(systemUserConfig.getAdminUser().equals(AuthenticationContextHolder.getUsername()), "当前不是admin用户, 不能查看");
        SysUser user = getUserByIdThrowExceptionIfNotFound(id);
        return user.getPasswdPlaintext();
    }

    @Override
    public List<SysUserModel> listAll() {
        List<SysUser> sysUsers = this.list();
        return userConverter.entitiesToResponses(sysUsers);
    }

    @Override
    public SysUserModel queryById(Long id) {
        SysUser sysUser = this.baseMapper.selectById(id);
        Assert.notNull(sysUser,"当前无数据");
        return userConverter.entityToResponse(sysUser);
    }

    @Override
    public IPage<SysUserModel> pageQuery(PageQuerySysUser query) {
        IPage<SysUser> iPage = new Page<>(query.getPageNo(), query.getPageSize());

        Page<SysUserModel> dataPage = sysUserMapper.queryData(iPage, query);

        /*IPage<SysUser> entityPage = sysUserMapper.selectPage(iPage, Wrappers.<SysUser>lambdaQuery()
                .like(StringUtils.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername())
                .like(StringUtils.isNotBlank(query.getNickName()), SysUser::getNickName, query.getNickName())
                .like(StringUtils.isNotBlank(query.getWorkNum()), SysUser::getWorkNum, query.getWorkNum())
                .like(StringUtils.isNotBlank(query.getDept()), SysUser::getDept, query.getDept())
                .like(StringUtils.isNotBlank(query.getPhone()), SysUser::getPhone, query.getPhone())
                .eq(Objects.nonNull(query.getDataSource()), SysUser::getDataSource, query.getDataSource())
                .ge(Objects.nonNull(query.getStartTime()), SysUser::getCreateTime, query.getStartTime())
                .le(Objects.nonNull(query.getEndTime()), SysUser::getCreateTime, query.getEndTime())
                .orderByDesc(SysUser::getCreateTime)
        );
        Page<SysUserModel> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(userConverter.entitiesToResponses(entityPage.getRecords()));*/

        return dataPage;
    }

    @Override
    public List<ExportUserModel> exportData(PageQuerySysUser query) {
        List<SysUserModel> dataList = Lists.newArrayList();

        int pageNo = 1;
        while (pageNo > 0) {

            IPage<SysUser> page = new Page<>(pageNo, 1000);
            Page<SysUserModel> dataPage = sysUserMapper.queryData(page, query);

            List<SysUserModel> list = dataPage.getRecords();
            if (CollUtil.isEmpty(list)) {
                pageNo = -1;
                break;
            }

            dataList.addAll(list);

            pageNo ++;
        }

        BeanUtil.copyProperties(dataList, dataList, "id");

        List<ExportUserModel> resultList = Lists.newArrayList();
        for (SysUserModel entity : dataList) {
            ExportUserModel result = BeanUtil.toBean(entity, ExportUserModel.class);
            try {
                result.setDataSourceLabel(UserDataSourceConstant.valueOf(entity.getDataSource()).getName());
            } catch (Exception e) {
                log.error("{}数据来源转换失败：{}", entity.getId(), entity.getDataSource());
            }
            try {
                result.setCreateTimeStr(entity.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            } catch (Exception e) {
                log.error("{}创建时间转换失败：{}", entity.getId(), entity.getDataSource());
            }
            resultList.add(result);
        }

        return resultList;
    }

    @Override
    public SysUserModel getCurrentUser() {
        return userConverter.entityToResponse(
                getUserByIdThrowExceptionIfNotFound(AuthenticationContextHolder.getUserId())
        );
    }

    @Override
    public List<String> importData(MultipartFile file) throws IOException {
        List<String> errorList = Lists.newArrayList();
        ExcelKit.$Import(UserImportExcelDTO.class)
                .readXlsx(file.getInputStream(), new ExcelReadHandler<UserImportExcelDTO>() {

                    @Override
                    public void onSuccess(int sheetIndex, int rowIndex, UserImportExcelDTO entity) {
                        SaveSysUserModel user = new SaveSysUserModel();
                        user.setUsername(entity.getUsername());
                        user.setNickName(entity.getNickName());
                        user.setPassword("Grg12345");
                        user.setEmail("abc@example.com");
                        user.setDept(entity.getDept());
                        user.setPhone(entity.getPhone());
                        try {
                            saveSysUser(user);
                        }catch (Exception e) {
                            errorList.add( entity.getNickName() + "(" + entity.getUsername() + "):" +  e.getMessage());
                        }

                    }

                    @Override
                    public void onError(int i, int i1, List<ExcelErrorField> list) {

                    }


                });
        return errorList;
    }

    @Override
    public void templateDownload(HttpServletResponse response) {
        UserImportExcelDTO dto = new UserImportExcelDTO();
        dto.setDept("运营管理中心");
        dto.setNickName("郭  恺");
        dto.setPhone("15639280449");
        dto.setUsername("15639280449");
        List<UserImportExcelDTO> list = CollectionUtil.newArrayList(dto);
        ExcelKit.$Export(UserImportExcelDTO.class, response).downXlsx(list,true);
    }

    private SysUser getUserByIdThrowExceptionIfNotFound(@NonNull Long id) {
        SysUser user = this.baseMapper.selectById(id);
        Assert.notNull(user, "找不到用户");
        return user;
    }

    /**
     * 数据保存检查
     * @param id 主键
     * @param id
     * @param saveSysUserModel
     */
    public void saveValidate(Long id, SaveSysUserModel saveSysUserModel) {
        long sameNameCount = this.count(
                Wrappers.<SysUser>lambdaQuery()
                        .ne(Objects.nonNull(id), SysUser::getId, id)
                        .eq(SysUser::getUsername, saveSysUserModel.getUsername())
        );
        Assert.isTrue(sameNameCount == 0, "已存在相同账号");
    }
}
