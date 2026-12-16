package net.vansen.fastserverpings.cache;

import net.vansen.fastserverpings.pipeline.status.Status;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class FastPingCache {
    private final long defaultTtlMillis;
    private final Map<String, CacheEntry> entries = new ConcurrentHashMap<>();

    public FastPingCache(long defaultTtlMillis) {
        this.defaultTtlMillis = defaultTtlMillis;
    }

    public Status get(String key) {
        CacheEntry entry = entries.get(key.toLowerCase());
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            entries.remove(key.toLowerCase());
            return null;
        }
        return entry.getStatus();
    }

    public void put(String key, Status status) {
        entries.put(key.toLowerCase(), new CacheEntry(status, defaultTtlMillis));
    }

    public void clear() {
        entries.clear();
    }
}
