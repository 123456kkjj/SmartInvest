package com.grgbanking.wangdao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.grgbanking.wangdao.domain.model.WriteChat;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WriteChatMapper extends BaseMapper<WriteChat> {

    default List<WriteChat> selectByChatNo(String chatNo) {
        return selectList(Wrappers.<WriteChat>lambdaQuery().eq(WriteChat::getChatNo, chatNo).orderByAsc(WriteChat::getId));
    }

    default int updateAnswer(Long id, String answer) {
        return update(null, Wrappers.<WriteChat>lambdaUpdate()
                .set(WriteChat::getAnswer, answer)
                .eq(WriteChat::getId, id)
        );
    }
}
