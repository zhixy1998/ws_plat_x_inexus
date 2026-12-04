package com.persee.workstation.infra.config;

import com.persee.workstation.infra.cache.CacheService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
@ConditionalOnProperty(prefix = "infra.cache", name = "enabled", havingValue = "true", matchIfMissing = true)
public class CacheConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CacheService cacheService(CacheManager cacheManager) {
        return new CacheService(cacheManager);
    }
}
