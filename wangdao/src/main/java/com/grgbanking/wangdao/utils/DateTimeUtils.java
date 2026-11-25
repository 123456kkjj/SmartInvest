/**
 * @Copyright (c) 2019, Denali System Co., Ltd. All Rights Reserved.
 * Website: www.denalisystem.com | Email: marketing@denalisystem.com
 */
package com.grgbanking.wangdao.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoField;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;

/**
 * @author hesheng
 * @description 日期时间工具类
 * @date 2020/9/7 18:41
 * @since
 */
public final class DateTimeUtils {

    private DateTimeUtils() {
    }

    /**
     * 日期格式：yyyy-MM-dd
     */
    public final static String YYYY_MM_DD = "yyyy-MM-dd";

    /**
     * 日期格式：yyyyMMdd
     */
    public final static String YYYYMMDD = "yyyyMMdd";

    /**
     * 日期时间格式(24小时制)：yyyy-MM-dd HH:mm:ss
     */
    public final static String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    /**
     * 时间格式(24小时制)：HH:mm:ss
     */
    public final static String HH_MM_SS = "HH:mm:ss";

    /**
     * 获取年份
     */
    public static int getYear() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.YEAR);
    }

    /**
     * 获取月份
     */
    public static int getMonth() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.MONTH_OF_YEAR);
    }

    /**
     * 获取某月的第几天
     */
    public static int getMonthOfDay() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.DAY_OF_MONTH);
    }

    /**
     * 获取当天小时
     */
    public static int getHourOfDay() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.HOUR_OF_DAY);
    }

    /**
     * 获取小时当中的分钟数 from 0 to 59
     */
    public static int getMinuteOfHour() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.MINUTE_OF_HOUR);
    }

    /**
     * 获取一周中的第几天
     */
    public static int getDayOfWeek() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.DAY_OF_WEEK);
    }

    /**
     * 获取一年中的第几天
     */
    public static int getDayOfYear() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.DAY_OF_YEAR);
    }

    /**
     * 获取一天中的秒数
     */
    public static int getSecondOfDay() {
        LocalDateTime localTime = LocalDateTime.now();
        return localTime.get(ChronoField.SECOND_OF_DAY);
    }

    /**
     * 格式化日期为字符串
     *
     * @param date    需要格式化的日期
     * @param pattern 格式，如：yyyy-MM-dd
     * @return 日期字符串
     */
    public static String format(Date date, String pattern) {
        Instant instant = date.toInstant();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        return localDateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 解析字符串日期为Date
     *
     * @param date    期字符串
     * @param pattern 如：yyyy-MM-dd
     * @return
     */
    public static Date dateParse(String date, String pattern) {
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        try {
            return format.parse(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 解析字符串日期为Date
     *
     * @param date    日期字符串
     * @param pattern 格式，如：yyyy-MM-dd
     * @return Date
     */
    public static Date parse(String date, String pattern) {
        LocalDateTime localDateTime = LocalDateTime.parse(date, DateTimeFormatter.ofPattern(pattern));
        Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
        return Date.from(instant);
    }

    /**
     * 为Date增减秒数(减传负数)
     *
     * @param date    日期
     * @param seconds 要增减的秒数
     * @return 新的日期
     */
    public static Date plusSeconds(Date date, long seconds) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime newDateTime = dateTime.plusSeconds(seconds);
        return Date.from(newDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 为Date增减分钟(减传负数)
     *
     * @param date    日期
     * @param minutes 要增减的分钟数
     * @return 新的日期
     */
    public static Date plusMinutes(Date date, long minutes) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime newDateTime = dateTime.plusMinutes(minutes);
        return Date.from(newDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 增加时间
     *
     * @param date  date
     * @param hours 要增加的小时数
     * @return 新的日期
     */
    public static Date plusHours(Date date, long hours) {
        LocalDateTime dateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        LocalDateTime localDateTime = dateTime.plusHours(hours);
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 减月份
     *
     * @param months 月份
     * @return Date
     */
    public static Date minusMonths(long months) {
        LocalDate localDate = LocalDate.now().minusMonths(months);
        return localDate2Date(localDate);
    }

    /**
     * 减天数
     *
     * @param days
     * @return
     */
    public static Date minusDays(long days) {
        LocalDate localDate = LocalDate.now().minusDays(days);
        return localDate2Date(localDate);
    }

    /**
     * 当天的起始时间
     *
     * @return 如：Tue Jun 11 00:00:00 CST 2019
     */
    public static Date getStartTime() {
        LocalDateTime now = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        return localDateTime2Date(now);
    }

    /**
     * 当天的结束时间
     *
     * @return 如：Tue Jun 11 23:59:59 CST 2019
     */
    public static Date getEndTime() {
        LocalDateTime now = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(999);
        return localDateTime2Date(now);
    }

    /**
     * LocalDate类型转为Date
     *
     * @param localDate
     * @return
     */
    private static Date localDate2Date(LocalDate localDate) {
        ZonedDateTime zonedDateTime = localDate.atStartOfDay(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * LocalDateTime类型转为Date
     *
     * @param localDateTime
     * @return Date
     */
    private static Date localDateTime2Date(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 获取某月最后一天的23:59:59
     *
     * @param dateTime LocalDateTime对象
     * @return
     */
    public static String getLastDayOfMonth(LocalDateTime dateTime, String pattern) {
        return formatDateTime(dateTime.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX), pattern);
    }

    /**
     * 获取某月最后一天的23:59:59
     *
     * @param dateTime
     * @param pattern
     * @return
     */
    public static String getLastDayOfMonth(String dateTime, String pattern) {
        LocalDateTime localDateTime = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern(pattern));
        return getLastDayOfMonth(localDateTime, pattern);
    }

    /**
     * 格式化时间-默认yyyy-MM-dd HH:mm:ss格式
     *
     * @param dateTime LocalDateTime对象
     * @param pattern  要格式化的字符串
     * @return
     */
    public static String formatDateTime(LocalDateTime dateTime, String pattern) {
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 日期date1与日期date2比较
     *
     * @param date1
     * @param date2
     * @return date1>date2=true
     */
    public static boolean isAfter(Date date1, Date date2) {
        LocalDateTime localDateTime1 = LocalDateTime.ofInstant(date1.toInstant(), ZoneId.systemDefault());
        LocalDateTime localDateTime2 = LocalDateTime.ofInstant(date2.toInstant(), ZoneId.systemDefault());
        return localDateTime1.isAfter(localDateTime2);
    }
}
