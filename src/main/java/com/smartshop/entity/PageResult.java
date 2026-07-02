package com.smartshop.entity;

import java.util.List;

/**
 * 通用分页结果 — 替代 PageHelper 的 PageInfo
 */
public class PageResult<T> {
    private int pageNum;      // 当前页码
    private int pageSize;     // 每页条数
    private long total;       // 总记录数
    private int pages;        // 总页数
    private List<T> list;     // 当前页数据

    public PageResult() {}

    public PageResult(List<T> list, int pageNum, int pageSize, long total) {
        this.list = list;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        this.total = total;
        this.pages = (int) Math.ceil((double) total / pageSize);
    }

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }
    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }

    /** 是否有上一页 */
    public boolean isHasPreviousPage() { return pageNum > 1; }
    /** 是否有下一页 */
    public boolean isHasNextPage() { return pageNum < pages; }

    // 兼容模板中可能用到的 PageInfo 属性名
    public boolean isHasPrevious() { return isHasPreviousPage(); }
    public boolean isHasNext() { return isHasNextPage(); }
    public int getPrePage() { return Math.max(1, pageNum - 1); }
    public int getNextPage() { return Math.min(pages, pageNum + 1); }
}
