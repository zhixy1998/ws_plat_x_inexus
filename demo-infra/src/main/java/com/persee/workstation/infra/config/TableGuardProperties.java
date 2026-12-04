package com.persee.workstation.infra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "infra.table-guard")
public class TableGuardProperties {

    /** 是否启用表隔离守卫 */
    private boolean enabled = true;

    /** 允许访问的表前缀 */
    private List<String> allowedPrefixes = new ArrayList<>(List.of("sys_", "infra_", "device_", "instrument_"));

    /** 额外放行的完整表名（精确匹配，忽略大小写） */
    private List<String> allowedTables = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getAllowedPrefixes() {
        return allowedPrefixes;
    }

    public void setAllowedPrefixes(List<String> allowedPrefixes) {
        this.allowedPrefixes = allowedPrefixes;
    }

    public List<String> getAllowedTables() {
        return allowedTables;
    }

    public void setAllowedTables(List<String> allowedTables) {
        this.allowedTables = allowedTables;
    }
}
