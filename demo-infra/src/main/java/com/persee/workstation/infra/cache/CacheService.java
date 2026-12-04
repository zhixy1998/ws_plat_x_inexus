package com.persee.workstation.infra.cache;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.function.Supplier;

/**
 * 统一缓存访问入口。屏蔽具体缓存实现（默认 Caffeine，可替换为 Redis）。
 */
public class CacheService {

    private final CacheManager cacheManager;

    public CacheService(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String cacheName, String key, Class<T> type) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache == null) {
            return null;
        }
        Cache.ValueWrapper wrapper = cache.get(key);
        if (wrapper == null || wrapper.get() == null) {
            return null;
        }
        Object value = wrapper.get();
        return type.isInstance(value) ? (T) value : null;
    }

    public void put(String cacheName, String key, Object value) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null && value != null) {
            cache.put(key, value);
        }
    }

    public void evict(String cacheName, String key) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.evict(key);
        }
    }

    public <T> T getOrLoad(String cacheName, String key, Class<T> type, Supplier<T> loader) {
        T cached = get(cacheName, key, type);
        if (cached != null) {
            return cached;
        }
        T loaded = loader.get();
        if (loaded != null) {
            put(cacheName, key, loaded);
        }
        return loaded;
    }
}
