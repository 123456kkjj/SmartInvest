package com.grgbanking.wangdao.service.system.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.grgbanking.wangdao.base.constant.AuditStatusConstant;
import com.grgbanking.wangdao.base.constant.UserDataSourceConstant;
import com.grgbanking.wangdao.base.constant.UserStatus;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.converter.ApplyUserConverter;
import com.grgbanking.wangdao.domain.model.ApplyUser;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.apply.*;
import com.grgbanking.wangdao.domain.param.user.SaveSysUserModel;
import com.grgbanking.wangdao.mapper.ApplyUserMapper;
import com.grgbanking.wangdao.service.system.IApplyUserService;
import com.grgbanking.wangdao.service.chat.IChatAuthService;
import com.grgbanking.wangdao.service.system.ISysUserService;
import com.grgbanking.wangdao.service.system.IWXService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zting5
 * @description
 * @date 2023/8/29 11:42
 * @since
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplyUserServiceImpl extends ServiceImpl<ApplyUserMapper, ApplyUser> implements IApplyUserService {

    @Resource
    private ISysUserService userService;
    @Resource
    private ApplyUserConverter baseConverter;
    @Resource
    private IWXService wxService;
    @Resource
    private IChatAuthService chatAuthService;

    @Override
    public IPage<GetApplyUserDetailResponse> getApplyUserList(GetApplyUserListRequest request) {
        //构建分页参数
        Page<ApplyUser> page = new Page<>(request.getPageNo(), request.getPageSize());

        //构建查询条件
        IPage<ApplyUser> entityPage = this.baseMapper.selectPage(page, Wrappers.<ApplyUser>lambdaQuery()
                .like(Objects.nonNull(request.getAccount()), ApplyUser::getAccount, request.getAccount())
                .like(Objects.nonNull(request.getUsername()), ApplyUser::getUsername, request.getUsername())
                .eq(Objects.nonNull(request.getAuditStatus()), ApplyUser::getAuditStatus, request.getAuditStatus())
                .orderByAsc(ApplyUser::getAuditStatus).orderByDesc(ApplyUser::getUpdateTime));

        //构建返回结果
        Page<GetApplyUserDetailResponse> result = new Page<>(entityPage.getCurrent(), entityPage.getSize(), entityPage.getTotal());
        result.setRecords(baseConverter.entitiesToDetailResponses(entityPage.getRecords()));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer createApplyUser(@NonNull CreateApplyUserRequest request) {

        // 待审核用户 不让修改新增
        Assert.isFalse(this.validAuditPendingApplyUser(request.getOpenId()), "待审核中,审核完成才能重新申请");
        // 首先把之前的设置为 无效
        this.updateApplyUser(request.getOpenId());
        // 账号不能重复
        this.validUserAccount(null, request.getAccount());
        // open_id不能重复
        this.validUserOpenId(null, request.getOpenId());

        ApplyUser applyUser = baseConverter.createRequestToEntity(request);

        return this.baseMapper.insert(applyUser);

    }

    @Override
    public GetApplyUserDetailResponse getUserInfoById(Long id) {
        ApplyUser applyUser = this.baseMapper.selectById(id);
        return baseConverter.entityToDetailResponse(applyUser);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer auditApplyUser(@NonNull AuditApplyUserRequest request) {

        ApplyUser applyUser = getNotNullById(request.getId());
        applyUser.setAuditStatus(request.getAuditStatus());
        applyUser.setEnabled(Integer.valueOf(UserStatus.OK.getCode()));
        applyUser.setRemark(Optional.ofNullable(request.getRemark()).orElse(""));

        int data = this.baseMapper.updateById(applyUser);

        // 审核通过 需要在sys_user表插入一条记录
        if (AuditStatusConstant.AUDIT_PASS.equalsCode(applyUser.getAuditStatus())) {

            // 账号唯一 用户名可以重复
            SysUser sysUser = this.userService.getOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getDataIdentify, applyUser.getOpenId()).last(" limit 1 "));
            if (Objects.nonNull(sysUser)) {
                // 校验sys_user username是否重复
                validUserName(sysUser.getId(), applyUser.getAccount());
                // 修改
                baseConverter.entityToSystemUser(applyUser, sysUser);

                this.userService.updateById(sysUser);
            } else {
                // 校验sys_user username是否重复
                validUserName(null, applyUser.getAccount());

                // 生成随机字符串 作为密码
                String passwdPlaintext = RandomUtil.randomString(10);

                SaveSysUserModel userModel = new SaveSysUserModel();
                BeanUtil.copyProperties(applyUser, userModel);
                userModel.setPassword(passwdPlaintext);
                // 数据来源 1-电脑 2-微信 3-门户
                userModel.setDataSource(UserDataSourceConstant.WECHAT.getValue());
                // 微信id
                userModel.setDataIdentify(applyUser.getOpenId());

                userService.saveSysUser(userModel);

                // 审核通过 用户绑定角色
                this.userBindingRole(sysUser.getId(), applyUser.getApplyAssistant());
            }

        }

        // 发送微信通知
        wxService.subscribeSend(applyUser);

        return data;

    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Integer batchAudit(@NonNull BatchAuditRequest request) {

        List<Long> idList = request.getIdList();
        Integer auditStatus = request.getAuditStatus();
        String remark = request.getRemark();

        int num = 0;
        for (Long id : idList) {
            AuditApplyUserRequest audit = new AuditApplyUserRequest(id, auditStatus, remark);
            this.auditApplyUser(audit);
            num ++;
        }

        return num;
    }

    private ApplyUser getNotNullById(@NonNull Long id) {

        ApplyUser entity = this.baseMapper.selectById(id);
        Assert.notNull(entity, "找不到申请用户");
        return entity;

    }

    private void validUserAccount(Long id, String account) {

        List<ApplyUser> applyUsers = this.baseMapper.selectList(Wrappers.<ApplyUser>lambdaQuery()
                .ne(Objects.nonNull(id), ApplyUser::getId, id)
                .eq(ApplyUser::getEnabled, UserStatus.OK.getCode())
                .eq(ApplyUser::getAccount, account));
        Assert.isFalse(CollectionUtils.isNotEmpty(applyUsers), "账号已存在");

    }

    private void validUserOpenId(Long id, String openId) {

        List<ApplyUser> applyUsers = this.baseMapper.selectList(Wrappers.<ApplyUser>lambdaQuery()
                .ne(Objects.nonNull(id), ApplyUser::getId, id)
                .eq(ApplyUser::getEnabled, UserStatus.OK.getCode())
                .eq(ApplyUser::getOpenId, openId));
        Assert.isFalse(CollectionUtils.isNotEmpty(applyUsers), "微信标识已存在");

    }

    private void validUserName(Long id, String username) {

        List<SysUser> users = this.userService.list(Wrappers.<SysUser>lambdaQuery()
                .ne(Objects.nonNull(id), SysUser::getId, id)
                .eq(SysUser::getUsername, username));
        Assert.isFalse(CollectionUtils.isNotEmpty(users), "用户名已存在");

    }

    private void updateApplyUser(String openId) {
        this.baseMapper.update(null, Wrappers.<ApplyUser>lambdaUpdate()
                .set(ApplyUser::getEnabled, UserStatus.DISABLE.getCode())
                .eq(ApplyUser::getOpenId, openId));
    }

    private boolean validAuditPendingApplyUser(String openId) {
        List<ApplyUser> applyUsers = this.baseMapper.selectList(Wrappers.<ApplyUser>lambdaQuery()
                .eq(ApplyUser::getAuditStatus, AuditStatusConstant.AUDIT_PENDING.getCode())
                .eq(ApplyUser::getOpenId, openId));
        return CollectionUtils.isNotEmpty(applyUsers) ? true : false;
    }

    /**
     * 新增或者编辑用户、角色绑定
     *
     * @param userId
     * @param applyAssistant
     */
    private void userBindingRole(Long userId, String applyAssistant) {
        List<Long> modelIdList = Arrays.stream(applyAssistant.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        chatAuthService.save(modelIdList, userId);
    }

    public GetApplyUserDetailResponse getCurrentApply(){
        String username = AuthenticationContextHolder.getUsername();
        Assert.notBlank(username, "系统未登录");

        ApplyUser apply = this.getOne(Wrappers.<ApplyUser>lambdaQuery()
                .eq(ApplyUser::getAccount, username)
                .eq(ApplyUser::getEnabled, UserStatus.OK.getCode())
                .ne(ApplyUser::getAuditStatus, AuditStatusConstant.AUDIT_PASS.getCode())
                .last(" LIMIT 1")
        );

        if (Objects.isNull(apply)) {
            return null;
        }

        return baseConverter.entityToDetailResponse(apply);
    }
}