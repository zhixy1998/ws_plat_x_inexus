package com.persee.workstation.common.dto;

import lombok.Data;

@Data
public class PageParam {
    private Integer page;
    private Integer size;

    // 提供默认值的兜底方法
    public int getDefaultPage() {
        return page != null && page > 0 ? page : 1;
    }
    public int getDefaultSize() {
        return size != null && size > 0 ? size : 10;
    }
}
