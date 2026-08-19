package com.trae.crm.common;

import com.github.pagehelper.PageInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统一分页响应，避免把 PageHelper 的实现类型暴露给前端。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private int pageNum;
    private int pageSize;
    private long total;
    private int pages;
    private List<T> list;

    public static <T> PageResult<T> from(PageInfo<T> pageInfo) {
        return new PageResult<>(
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getTotal(),
                pageInfo.getPages(),
                pageInfo.getList()
        );
    }
}
