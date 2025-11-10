package com.rbd.advancedsecurity.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import java.util.concurrent.TimeUnit;

@Slf4j
public class CacheStore<K, V> {

    private final Cache<K, V> cache;

    public CacheStore(int expiryDuration, TimeUnit timeUnit) {
        this.cache = CacheBuilder.newBuilder()
                .expireAfterWrite(expiryDuration, timeUnit)
                .build();
    }

    public void put(K key, V value) {
        cache.put(key, value);
    }

    public V getIfPresent(@NotNull K key) {
        Marker marker = MarkerFactory.getMarker("Caching");
        log.info(marker,"retrieving the key{} if prestent ",key.toString());
        return cache.getIfPresent(key);
    }

    public void invalidate(K key) {
        cache.invalidate(key);
    }
}
