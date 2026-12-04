package com.persee.workstation.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * demo-system 独立服务启动类。
 * 显式扫描 common 包，以复用 demo-common 中的全局异常处理等公共组件。
 */
@SpringBootApplication(scanBasePackages = {
        "com.persee.workstation.system",
        "com.persee.workstation.common"
})
public class DemoSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoSystemApplication.class, args);
    }
}
