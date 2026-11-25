package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.base.constant.FileParserStatusEnum;
import com.grgbanking.wangdao.base.constant.FileParserTaskTypeEnum;
import com.grgbanking.wangdao.domain.model.SysFileParser;
import com.grgbanking.wangdao.domain.param.write.parser.FileParserResultDTO;

import java.util.Objects;

/**
 * @author ryan
 */
public interface SysFileParserMapper extends BaseMapper<SysFileParser> {

    default SysFileParser getByFileId(Long fileId){
        return selectOne(Wrappers.<SysFileParser>lambdaQuery().eq(SysFileParser::getFileId, fileId));
    }

    default SysFileParser getByTaskId(String taskId, Integer taskType){
        return selectOne(Wrappers.<SysFileParser>lambdaQuery().eq(SysFileParser::getTaskId, taskId).eq(SysFileParser::getTaskType, taskType));
    }

    default int updateRunningStatus(String taskId, FileParserTaskTypeEnum taskType, FileParserStatusEnum status, String message){
        return update(null, Wrappers.<SysFileParser>lambdaUpdate()
                .set(SysFileParser::getParserStatus, status.getValue())
                .set(SysFileParser::getParserMsg, message)
                .eq(SysFileParser::getTaskId, taskId)
                .eq(SysFileParser::getTaskType, taskType.getValue())
                .eq(SysFileParser::getParserStatus, FileParserStatusEnum.RUNNING.getValue())
        );
    }

    default void saveByRequest(Long id, FileParserStatusEnum parserStatus, Integer respStatus, String respMsg) {
        this.update(null, Wrappers.<SysFileParser>lambdaUpdate()
                .set(SysFileParser::getParserStatus, parserStatus.getValue())
                .set(SysFileParser::getRespStatus, respStatus)
                .set(SysFileParser::getRespMsg, respMsg)
                .eq(SysFileParser::getId, id)
        );
    }

    default void saveByCallback(String taskId, FileParserTaskTypeEnum taskType, Integer callbackCode, String callbackMsg) {
        this.update(null, Wrappers.<SysFileParser>lambdaUpdate()
                .set(SysFileParser::getCallbackCode, callbackCode)
                .set(SysFileParser::getCallbackMsg, callbackMsg)
                .eq(SysFileParser::getTaskId, taskId)
                .eq(SysFileParser::getTaskType, taskType.getValue())
        );
    }

    default void completeByCallback(Long id, FileParserResultDTO result, Double progress, Integer totalPage) {

        String detailInfo = null;
        if (Objects.nonNull(result.getDetail_info()) && ! result.getDetail_info().isEmpty()) {
            detailInfo = result.getDetail_info().toString();
        }

        this.update(null, Wrappers.<SysFileParser>lambdaUpdate()
                .set(SysFileParser::getParserStatus, FileParserStatusEnum.SUCCESS.getValue())
                .set(Objects.nonNull(progress), SysFileParser::getParserProgress, progress)
                .set(StringUtils.isNotBlank(result.getMd_content()), SysFileParser::getMdContent, result.getMd_content())
                .set(StringUtils.isNotBlank(result.getHtml_content()), SysFileParser::getHtmlContent, result.getHtml_content())
                .set(Objects.nonNull(totalPage), SysFileParser::getTotalPage, totalPage)
                .set(StringUtils.isNotBlank(detailInfo), SysFileParser::getDetailInfo, detailInfo)
                .eq(SysFileParser::getId, id)
        );
    }
}
