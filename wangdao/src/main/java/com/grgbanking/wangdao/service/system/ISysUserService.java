package com.grgbanking.wangdao.service.system;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.user.ExportUserModel;
import com.grgbanking.wangdao.domain.param.user.PageQuerySysUser;
import com.grgbanking.wangdao.domain.param.user.SaveSysUserModel;
import com.grgbanking.wangdao.domain.param.user.SysUserModel;
import lombok.NonNull;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;

/**
 * 系统用户
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 保存新建的系统用户
     * @param saveSysUserModel 新增系统用户入参
     */
    SysUser saveSysUser(SaveSysUserModel saveSysUserModel);

    /**
     * 通过用户名查询用户
     *
     * @param username 用户名
     * @return 用户对象信息
     */
    SysUser selectUserByUserName(String username);

    /**
     * 通过用户名查询用户
     *
     * @param openid 微信用户
     * @return 用户对象信息
     */
    SysUser selectUserByOpenid(String openid);

    /**
     * 通过手机号查询用户
     * @param phoneNumber
     * @return
     */
    SysUser selectUserByPhone(String phoneNumber);

    /**
     * 根据id软删除系统用户
     * @param id  删除系统用户id
     */
    void deleteSysUser(Long id);

    /**
     * 修改系统用户信息
     * @param id 用户id
     * @param saveSysUserModel 修改系统用户入参
     */
    void updateSysUser(@NotNull Long id, SaveSysUserModel saveSysUserModel);

    /**
     * 当前用户修改密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 影响行数
     */
    int updatePassword(@NonNull String oldPassword, @NonNull String newPassword);

    /**
     * 更新用户密码
     *
     * @param id 用户主键
     * @param newPassword 用户密码
     * @return 影响行数
     */
    int resetUserPassword(@NonNull Long id, @NonNull String newPassword);

    String viewUserPassword(@NonNull Long id);

    /**
     * 查询所有系统用户
     * @return
     */
    List<SysUserModel> listAll();

    /**
     * 根据id查询单个系统用户
     * @param id
     * @return
     */
    SysUserModel queryById(Long id);

    /**
     * 分页查询系统用户
     * @param pageQuerySysUser
     * @return
     */
    IPage<SysUserModel> pageQuery(PageQuerySysUser pageQuerySysUser);

    /**
     * 获取导出数据
     */
    List<ExportUserModel> exportData(PageQuerySysUser pageQuerySysUser);

    /**
     * 查询当前用户信息
     *
     * @return 当前用户信息
     */
    SysUserModel getCurrentUser();


    List<String> importData(MultipartFile file) throws IOException;

    void templateDownload(HttpServletResponse response);
}
