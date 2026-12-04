package com.persee.workstation.common.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.persee.workstation.common.dto.PageParam;

public class PageUtils {

    /**
     * 统一构建 MyBatis-Plus 的 Page 对象
     */
    public static <T> Page<T> buildPage(PageParam param) {
        // 内部已经做过判空和默认值处理 (1 和 10)
        return new Page<>(param.getDefaultPage(), param.getDefaultSize());
    }
}
