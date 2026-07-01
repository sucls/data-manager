package com.cycads.common.core.orm;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * 分页记录
 */
@Data
@NoArgsConstructor
public class PagerRecords<T> {

    public static final PagerRecords EMPTY = PagerRecords.empty();

    private List<T> records;

    private long total;

    private Pager pager;

    public PagerRecords(List<T> records, long total) {
        this.records = records;
        this.total = total;
    }

    /**
     *
     * @return
     */
    public static PagerRecords empty() {
        return new PagerRecords(Collections.emptyList(), 0);
    }
}
