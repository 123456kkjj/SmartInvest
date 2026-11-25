package com.grgbanking.wangdao.domain.param.login;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-06-16 10:51
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SlideData {
    private String backgroundImage;
    private String cutoutImage;
    private String token;
    private String encryptedPosition;
}
