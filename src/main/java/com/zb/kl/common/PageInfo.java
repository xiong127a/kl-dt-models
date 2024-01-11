package com.zb.kl.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/1/10 17:33
 * @description: response page info
 */
@Data
public class PageInfo<T> {

    private List<T> totalList = Collections.emptyList();

    private Long total;

    private Long totalPage;

    private Long currentPage = 1L;

    private Long pageSize = 10L;

    public PageInfo() {}

    public PageInfo(List<T> totalList, Long total, Long totalPage, Long currentPage, Long pageSize) {
        this.totalList = totalList;
        this.total = total;
        this.totalPage = totalPage;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
    }

    public static <T> PageInfo<T> page() {
        return new PageInfo<>();
    }

    public static <T> PageInfo<T> page(IPage<T> page) {
        return page(page.getRecords(), page.getTotal(), page.getPages(), page.getCurrent(), page.getSize());
    }

    public static <T> PageInfo<T> page(List<T> totalList, Long totalPage, Long currentPage, Long pageSize) {
        return page(totalList, (long) totalList.size(), totalPage, currentPage, pageSize);
    }

    public static <T> PageInfo<T> page(List<T> totalList, Long total, Long totalPage, Long currentPage, Long pageSize) {
        return new PageInfo<>(totalList, total, totalPage, currentPage, pageSize);
    }

}
