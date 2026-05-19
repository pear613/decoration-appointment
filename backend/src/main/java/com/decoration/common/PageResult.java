package com.decoration.common;

import java.util.List;

public class PageResult<T> {
    private Long total;
    private List<T> records;
    private Long current;
    private Long size;

    public PageResult() {}

    public PageResult(Long total, List<T> records, Long current, Long size) {
        this.total = total;
        this.records = records;
        this.current = current;
        this.size = size;
    }

    public Long getTotal() { return total; }
    public void setTotal(Long total) { this.total = total; }
    public List<T> getRecords() { return records; }
    public void setRecords(List<T> records) { this.records = records; }
    public Long getCurrent() { return current; }
    public void setCurrent(Long current) { this.current = current; }
    public Long getSize() { return size; }
    public void setSize(Long size) { this.size = size; }
}
