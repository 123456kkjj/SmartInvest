package com.grgbanking.wangdao.base.entity;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * @author lijiheng
 */
public class RPage<T> implements Serializable {
    private static final long serialVersionUID = 8545996863226528798L;

    /**
     * 查询数据列表
     */
    private List<T> records = Collections.emptyList();
    /**
     * 总数
     */
    private long total = 0;
    /**
     * 每页显示条数，默认 10
     */
    private long size = 10;
    /**
     * 当前页
     */
    private long current = 1;
    /**
     * 消息提示
     */
    private String msg = "";

    public RPage() {
    }

    /**
     * 分页构造函数
     *
     * @param current 当前页
     * @param size    每页显示条数
     */
    public RPage(long current, long size) {
        this(current, size, 0);
    }

    public RPage(long current, long size, long total) {
        if (current > 1) {
            this.current = current;
        }
        this.size = size;
        this.total = total;
    }

    public RPage(long current, long size, long total, List<T> records) {
        if (current > 1) {
            this.current = current;
        }
        this.size = size;
        this.total = total;
        this.records = records;
    }

    public RPage(IPage<T> pageResult) {
        this.current =  pageResult.getCurrent();
        this.size = pageResult.getSize();
        this.total = pageResult.getTotal();
        this.records = pageResult.getRecords();
    }

    public static <T> RPage<T> build(long current, long size){
        return new RPage<>(current, size);
    }
    public static <T> RPage<T> build(long current, long size, long total){
        return new RPage<>(current, size, total);
    }
    public static <T> RPage<T> build(long current, long size, long total, List<T> records){
        return new RPage<>(current, size, total, records);
    }
    public static <T> RPage<T> build(IPage<T> pageResult){
        return new RPage<>(pageResult);
    }

    private long getPages() {
        if (this.getSize() == 0L) {
            return 0L;
        } else {
            long pages = this.getTotal() / this.getSize();
            if (this.getTotal() % this.getSize() != 0L) {
                ++pages;
            }

            return pages;
        }
    }

    /**
     * 是否存在上一页
     *
     * @return true / false
     */
    public boolean hasPrevious() {
        return this.current > 1;
    }

    /**
     * 是否存在下一页
     *
     * @return true / false
     */
    public boolean hasNext() {
        return this.current < this.getPages();
    }

    public List<T> getRecords() {
        return this.records;
    }


    public RPage<T> setRecords(List<T> records) {
        this.records = records;
        return this;
    }

    public long getTotal() {
        return this.total;
    }


    public RPage<T> setTotal(long total) {
        this.total = total;
        return this;
    }

    public long getSize() {
        return this.size;
    }

    public RPage<T> setSize(long size) {
        this.size = size;
        return this;
    }

    public long getCurrent() {
        return this.current;
    }

    public RPage<T> setCurrent(long current) {
        this.current = current;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public RPage<T> setMsg(String msg) {
        this.msg = msg;
        return this;
    }
}
