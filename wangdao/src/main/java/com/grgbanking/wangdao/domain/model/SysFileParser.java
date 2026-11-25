package com.grgbanking.wangdao.domain.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.grgbanking.wangdao.base.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 文件信息
 *
 * @author zhuokunteng
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("sys_file_parser")
@EqualsAndHashCode(callSuper = true)
public class SysFileParser extends BaseEntity implements Serializable {

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 文件ID
     */
    private Long fileId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 解析任务ID
     */
    private String taskId;
    /**
     * 解析任务类型 0-通用 1-素材
     */
    private Integer taskType;

    /**
     * 解析状态
     */
    private Integer parserStatus;

    /**
     * 解析备注
     */
    private String parserMsg;

    /**
     * 解析进度
     */
    private Double parserProgress;

    /**
     * markdown内容
     */
    private String mdContent;

    /**
     * html内容
     */
    private String htmlContent;

    /**
     * 内容详情
     */
    private String detailInfo;

    /**
     * 总页数
     */
    private Integer totalPage;

    /**
     * 算法接口响应状态
     */
    private Integer respStatus;
    private String respMsg;

    /**
     * 算法回调码
     */
    private Integer callbackCode;
    private String callbackMsg;

    /**
     * 备注
     */
    private String remark;

}
