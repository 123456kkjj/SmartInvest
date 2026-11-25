package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author ryan
 * @version 1.0
 * @time 2023/6/25
 */
@NoArgsConstructor
@Accessors(chain = true)
@Data
@TableName("sys_login_log")
public class SysLoginLog implements Serializable {

    public SysLoginLog(Integer way, String ip) {
        this(null, way, ip, null, null, null);
    }

    public SysLoginLog(Short status, Integer way, String ip) {
        this(status, way, ip, null, null, null);
    }

    public SysLoginLog(Short status, Integer way, String ip, String remark) {
        this(status, way, ip, remark, null, null);
    }

    public SysLoginLog(Short status, Integer way, String ip, String remark, String username) {
        this(status, way, ip, remark, username, null);
    }

    public SysLoginLog(Short status, Integer way, String ip, String remark, String username, Long createId) {
        this.status = status;
        this.ip = ip;
        this.username = username;
        this.createId = createId;
        this.way = way;
        this.remark = remark;
        this.loginTime = LocalDateTime.now();
    }

    @TableId
    private Long id;
    /** 状态 0：成功 1:失败 */
    private Short status;
    /** 登录方式 1-电脑 2-微信 */
    private Integer way;
    /** IP地址 */
    private String ip;
    /** 备注 */
    private String remark;
    /** 用户名 */
    private String username;
    /** 创建者 */
    private Long createId;
    /** 登录时间 */
    private LocalDateTime loginTime;

}
