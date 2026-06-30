package com.cycads.common.base.orm;

import java.util.Collections;
import java.util.List;

/**
 * 分页记录
 */
public class PagerRecords<T> {
    private List<T> records;

    private long total;

    private Pager pager;

    public PagerRecords() {
    }

    public PagerRecords(List<T> records, long total) {
        this.records = records;
        this.total = total;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records;
    }

    public Pager getPager() {
        return pager;
    }

    public void setPager(Pager pager) {
        this.pager = pager;
    }

    /**
     *
     * @return
     */
    public static PagerRecords empty() {
        return new PagerRecords(Collections.emptyList(), 0);
    }
}
