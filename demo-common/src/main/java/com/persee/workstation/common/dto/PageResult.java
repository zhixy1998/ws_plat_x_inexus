package com.persee.workstation.common.dto;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class PageResult<T> {

    private long current;
    private long size;
    private long total;
    private long pages;
    private List<T> records;

    // 快速将 MyBatis-Plus 的 IPage 转为 PageResult (只复制分页信息)
    public static <T> PageResult<T> of(IPage<?> page) {
        PageResult<T> result = new PageResult<>();
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        return result;
    }
}
