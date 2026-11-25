package com.grgbanking.wangdao.utils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Random;

/**
 * @Description TODO
 * @Author ranyao
 * @Date 2025-06-16 10:21
 */
public class CaptchaImageUtils {

    public static String generateBase64BackgroundImage() {
        try {
            BufferedImage image = new BufferedImage(300, 150, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();

            // 绘制背景
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 300, 150);

            // 添加干扰线、噪点等
            addNoise(g, 300, 150);

            // 转换为base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("生成验证码图片失败", e);
        }
    }

    public static String generateBase64CutoutImage(int x) {
        try {
            BufferedImage image = new BufferedImage(50, 50, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();

            // 绘制缺口形状
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(0, 0, 50, 50);

            g.setColor(Color.BLUE);
            g.fillRoundRect(10, 10, 30, 30, 10, 10);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("生成缺口图片失败", e);
        }
    }

    private static void addNoise(Graphics2D g, int width, int height) {
        // 实现干扰线和噪点
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.drawLine(random.nextInt(width), random.nextInt(height),
                    random.nextInt(width), random.nextInt(height));
        }

        for (int i = 0; i < 50; i++) {
            g.setColor(new Color(random.nextInt(255), random.nextInt(255), random.nextInt(255)));
            g.fillRect(random.nextInt(width), random.nextInt(height), 1, 1);
        }
    }

    public static String encryptPosition(int position, String key) {
        try {
            // 组合位置和token作为原始数据
            String data = position + ":" + key;

            return AESUtils.encrypt(data, key);
        } catch (Exception e) {
            throw new RuntimeException("加密失败", e);
        }
    }

    public static int decryptPosition(String encrypted, String key) {
        try {
            String decrypted = AESUtils.decrypt(encrypted, key);

            String[] parts = decrypted.split(":");
            if (parts.length != 2 || !parts[1].equals(key)) {
                throw new IllegalArgumentException("无效的加密数据");
            }

            return Integer.parseInt(parts[0]);
        } catch (Exception e) {
            throw new RuntimeException("解密失败", e);
        }
    }

}
