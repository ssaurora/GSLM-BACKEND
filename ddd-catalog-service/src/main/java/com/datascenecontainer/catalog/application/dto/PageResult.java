package com.datascenecontainer.catalog.application.dto;

import java.io.Serializable;
import java.util.List;

public class PageResult<T> implements Serializable {
    private List<T> body;
    private long count;
    private int pageNum;

    public List<T> getBody() {
        return body;
    }

    public PageResult<T> setBody(List<T> body) {
        this.body = body;
        return this;
    }

    public long getCount() {
        return count;
    }

    public PageResult<T> setCount(long count) {
        this.count = count;
        return this;
    }

    public int getPageNum() {
        return pageNum;
    }

    public PageResult<T> setPageNum(int pageNum) {
        this.pageNum = pageNum;
        return this;
    }
}
