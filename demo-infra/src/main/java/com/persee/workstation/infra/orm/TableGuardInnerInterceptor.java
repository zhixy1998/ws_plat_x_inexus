package com.persee.workstation.infra.orm;

import com.persee.workstation.infra.config.TableGuardProperties;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TableGuardInnerInterceptor implements com.baomidou.mybatisplus.extension.plugins.inner.InnerInterceptor {

    private static final Pattern TABLE_PATTERN = Pattern.compile(
            "(?i)\\b(?:from|join|update|into)\\s+([`\"\\[]?[\\w$.]+[`\"\\]]?)");

    private final TableGuardProperties properties;

    public TableGuardInnerInterceptor(TableGuardProperties properties) {
        this.properties = properties;
    }

    @Override
    @SuppressWarnings("rawtypes")
    public boolean willDoQuery(Executor executor, MappedStatement ms, Object parameter, RowBounds rowBounds,
                               ResultHandler resultHandler, BoundSql boundSql) {
        guard(boundSql.getSql());
        return true;
    }

    @Override
    public boolean willDoUpdate(Executor executor, MappedStatement ms, Object parameter) {
        guard(ms.getBoundSql(parameter).getSql());
        return true;
    }

    private void guard(String sql) {
        if (sql == null || sql.isBlank() || !properties.isEnabled() || TableGuardContext.isBypass()) {
            return;
        }
        Matcher matcher = TABLE_PATTERN.matcher(sql);
        while (matcher.find()) {
            String table = normalizeTableName(matcher.group(1));
            if (!table.isEmpty() && !isAllowed(table)) {
                throw new TableIsolationException("不允许访问表: " + table);
            }
        }
    }

    private boolean isAllowed(String table) {
        if (TableGuardContext.isAllowed(table)) {
            return true;
        }
        for (String prefix : properties.getAllowedPrefixes()) {
            if (prefix != null && table.startsWith(prefix.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        Set<String> allowedTables = Set.copyOf(properties.getAllowedTables().stream()
                .filter(t -> t != null && !t.isBlank())
                .map(t -> t.toLowerCase(Locale.ROOT))
                .toList());
        return allowedTables.contains(table);
    }

    private String normalizeTableName(String raw) {
        String name = raw.replace("`", "").replace("\"", "").replace("[", "").replace("]", "");
        int dot = name.lastIndexOf('.');
        if (dot >= 0) {
            name = name.substring(dot + 1);
        }
        return name.toLowerCase(Locale.ROOT);
    }
}
