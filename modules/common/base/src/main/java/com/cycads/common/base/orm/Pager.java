package com.cycads.common.base.orm;

import java.io.Serializable;

public class Pager implements Serializable {
    private static final long serialVersionUID = 8676370649225208176L;
    public static final int DEFALUT_PAGESIZE = 20;
    private static final int DEFALUT_PAGEINDEX = 1;
    public static final int QUERY_TYPE_ALL = 0;
    public static final int QUERY_TYPE_LIST = 1;
    public static final int QUERY_TYPE_COUNT = 2;
    public static final String EXPORT_TYPE_XLS = "xls";
    public static final String EXPORT_TYPE_PDF = "pdf";
    public static final String EXPORT_TYPE_PRINT = "print";
    private int pageSize;
    private int pageIndex;
    private int pageType;
    private int startIndex;
    private long counts;
    private String[] pagerProperties;
    private String export;
    private String[] exportHeaders;
    private String[] exportProperties;
    private String[] exportConverts;

    public Pager(String pageIndex, String pageSize, String pageType) {
        try {
            this.pageSize = Integer.parseInt(pageSize);
        } catch (NumberFormatException var7) {
            this.pageSize = 20;
        }

        try {
            this.pageIndex = Integer.parseInt(pageIndex);
        } catch (NumberFormatException var6) {
            this.pageIndex = 1;
        }

        try {
            this.pageType = Integer.parseInt(pageType);
        } catch (NumberFormatException var5) {
            this.pageType = 0;
        }

        this.initPager();
    }

    public Pager() {
    }

    public Pager(int pageIndex, int pageSize) {
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
        this.pageType = 0;
        this.initPager();
    }

    public Pager(int pageIndex, int pageSize, int pageType) {
        this.pageIndex = pageIndex;
        this.pageSize = pageSize;
        this.pageType = pageType;
        this.initPager();
    }

    private void initPager() {
        this.pageIndex = Math.max(this.pageIndex, 1);
        this.startIndex = (this.pageIndex - 1) * this.pageSize;
    }

    public long getCounts() {
        return this.counts;
    }

    public void setCounts(long counts) {
        this.counts = counts;
        int maxPage = this.getMaxPage();
        if (maxPage > 0 && this.pageIndex > maxPage) {
            this.pageIndex = maxPage;
        }

        this.initPager();
    }

    public int getPageIndex() {
        return this.pageIndex;
    }

    public int getMaxPage() {
        return (int) Math.ceil(counts / (double) pageSize);
    }

    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    public int getPageSize() {
        return this.pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getStartIndex() {
        return this.startIndex;
    }

    public void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    public int getPageType() {
        return this.pageType;
    }

    public void setPageType(int pageType) {
        this.pageType = pageType;
    }

    public String getExport() {
        return this.export;
    }

    public void setExport(String export) {
        this.export = export;
    }

    public String[] getExportHeaders() {
        return this.exportHeaders;
    }

    public void setExportHeaders(String[] exportHeaders) {
        this.exportHeaders = exportHeaders;
    }

    public String[] getExportProperties() {
        return this.exportProperties;
    }

    public void setExportProperties(String[] exportProperties) {
        this.exportProperties = exportProperties;
    }

    public String[] getPagerProperties() {
        return this.pagerProperties;
    }

    public void setPagerProperties(String[] pagerProperties) {
        this.pagerProperties = pagerProperties;
    }

    public String[] getExportConverts() {
        return this.exportConverts;
    }

    public void setExportConverts(String[] exportConverts) {
        this.exportConverts = exportConverts;
    }
}