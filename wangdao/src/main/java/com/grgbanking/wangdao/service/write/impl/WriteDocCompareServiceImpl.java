package com.grgbanking.wangdao.service.write.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.grgbanking.wangdao.domain.model.WriteDocCompare;
import com.grgbanking.wangdao.mapper.WriteDocCompareMapper;
import com.grgbanking.wangdao.service.write.IWriteDocCompareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WriteDocCompareServiceImpl extends ServiceImpl<WriteDocCompareMapper, WriteDocCompare>
        implements IWriteDocCompareService {

}




