package com.wjd.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageResponse<T> {

    private List<T> records;
    private Long total;
    private Integer pageNum;
    private Integer pageSize;
    private Integer totalPages;

    public static <T> PageResponse<T> of(List<T> records, Long total, Integer pageNum, Integer pageSize) {
        PageResponse<T> page = new PageResponse<>();
        page.setRecords(records);
        page.setTotal(total);
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        page.setTotalPages((int) Math.ceil((double) total / pageSize));
        return page;
    }
}
