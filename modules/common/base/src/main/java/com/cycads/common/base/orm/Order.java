package com.cycads.common.base.orm;

/**
 * 排序
 */
public class Order {

    private String property;
    private boolean ascending;

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }

    public boolean isAscending() {
        return ascending;
    }

    public void setAscending(boolean ascending) {
        this.ascending = ascending;
    }

    public Order() {
    }

    public Order(String property) {
        this(property, false);
    }

    public Order(String property, boolean ascending) {
        this.property = property;
        this.ascending = ascending;
    }

}
