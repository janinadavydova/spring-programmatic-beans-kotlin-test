package com.mytests.spring.kotlinDSL.inspections

import org.springframework.cache.CacheManager
import org.springframework.cache.annotation.Cacheable
import org.springframework.cache.concurrent.ConcurrentMapCacheManager
import org.springframework.cache.interceptor.CacheResolver
import org.springframework.cache.interceptor.SimpleCacheResolver
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Service

// IDEA-388931: cacheResolver must name a CacheResolver bean, not a CacheManager bean.
@Configuration
class CacheSampleConfiguration {
    @Bean
    fun sampleCacheManager(): CacheManager = ConcurrentMapCacheManager("samples")

    @Bean
    fun sampleCacheResolver(sampleCacheManager: CacheManager): CacheResolver = SimpleCacheResolver(sampleCacheManager)
}

@Service
class CacheResolverSamples {
    @Cacheable(value = ["samples"], cacheResolver = "sampleCacheManager")
    fun wrongResolver(): String = "wrong"

    // The control: sampleCacheResolver is a CacheResolver.
    @Cacheable(value = ["samples"], cacheResolver = "sampleCacheResolver")
    fun rightResolver(): String = "right"
}
