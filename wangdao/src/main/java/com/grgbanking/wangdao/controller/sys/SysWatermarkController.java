package com.grgbanking.wangdao.controller.sys;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.grgbanking.wangdao.base.constant.WatermarkTypeEnum;
import com.grgbanking.wangdao.base.entity.R;
import com.grgbanking.wangdao.base.security.AuthenticationContextHolder;
import com.grgbanking.wangdao.base.security.pojo.LoginUser;
import com.grgbanking.wangdao.domain.model.SysUser;
import com.grgbanking.wangdao.domain.param.watermark.WatermarkDTO;
import com.grgbanking.wangdao.utils.RedisCache;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 水印功能接口
 *
 * @author ryan
 * @date 2023-07-31 14:51
 */
@Slf4j
@RestController
@Api(tags = "管理 - 水印")
@RequestMapping("/manage/sys/watermark")
public class SysWatermarkController {

    @Resource
    private RedisCache redisCache;

    private final static String WATERMARK_KEY = "SYSTEM:WATERMARK";

    @ApiOperation("设置水印")
    @RequestMapping(value = "/setting", method = RequestMethod.POST)
    public R<String> setting(@RequestBody WatermarkDTO param) {
        redisCache.setCacheObject(WATERMARK_KEY, JSON.toJSONString(param));
        return R.ok();
    }

    @ApiOperation("获取水印配置")
    @RequestMapping(value = "/getSetting", method = RequestMethod.GET)
    public R<WatermarkDTO> getSetting(){
        String param = redisCache.getCacheObject(WATERMARK_KEY);
        WatermarkDTO watermarkDTO = new WatermarkDTO();
        //默认不使用水印
        watermarkDTO.setType(0);
        if (StringUtils.isNotEmpty(param)) {
            watermarkDTO = JSON.parseObject(param, WatermarkDTO.class);
            //系统默认用户名为水印内容
            if (WatermarkTypeEnum.DEFAULT.getCode().equals(watermarkDTO.getType())
            ) {
                // 用户名称-账号
                LoginUser loginUser = AuthenticationContextHolder.getLoginUser();
                SysUser user = loginUser.getUser();
                String text = user.getNickName() + (StringUtils.isBlank(user.getWorkNum()) ? "":"-" + user.getWorkNum());
                watermarkDTO.setText(text);
            }
        }
        return R.ok(watermarkDTO);
    }
}
