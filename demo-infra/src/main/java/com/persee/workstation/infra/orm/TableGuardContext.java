package com.persee.workstation.infra.orm;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

public final class TableGuardContext {

    private static final ThreadLocal<State> STATE = new ThreadLocal<>();

    private TableGuardContext() {
    }

    public static void enter(String[] allowedTables, boolean bypass) {
        Set<String> tables = new LinkedHashSet<>();
        Arrays.stream(allowedTables)
                .filter(t -> t != null && !t.isBlank())
                .map(t -> t.toLowerCase(Locale.ROOT))
                .forEach(tables::add);
        STATE.set(new State(Collections.unmodifiableSet(tables), bypass));
    }

    public static void clear() {
        STATE.remove();
    }

    public static boolean isBypass() {
        State state = STATE.get();
        return state != null && state.bypass();
    }

    public static boolean isAllowed(String tableName) {
        State state = STATE.get();
        return state != null && state.tables().contains(tableName);
    }

    private record State(Set<String> tables, boolean bypass) {
    }
}
