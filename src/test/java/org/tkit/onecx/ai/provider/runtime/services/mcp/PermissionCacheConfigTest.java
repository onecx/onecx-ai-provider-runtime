package org.tkit.onecx.ai.provider.runtime.services.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.junit.jupiter.api.Test;

import io.quarkus.cache.Cache;
import io.quarkus.cache.CacheName;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class PermissionCacheConfigTest {

    @ConfigProperty(name = "quarkus.cache.caffeine.\"onecx-tool-permissions\".expire-after-write")
    Duration cacheExpireAfterWrite;

    @ConfigProperty(name = "quarkus.cache.caffeine.\"onecx-tool-permissions\".maximum-size")
    Long cacheMaximumSize;

    @Inject
    @CacheName(PermissionLookupService.CACHE_NAME)
    Cache cache;

    @Test
    void cacheConfigIsResolvedFromProperties() {
        assertThat(cacheExpireAfterWrite).isEqualTo(Duration.ofMinutes(5));
        assertThat(cacheMaximumSize).isEqualTo(1000L);
    }

    @Test
    void invalidatedEntryIsLoadedAgain() {
        var key = new PermissionLookupService.CacheKey("product-eviction-test", "app", "token");
        cache.get(key, k -> "first").await().indefinitely();
        cache.invalidate(key).await().indefinitely();

        assertThat(cache.get(key, k -> "second").await().indefinitely()).isEqualTo("second");
    }
}
