package net.vansen.fastserverpings.cache;

import net.vansen.fastserverpings.pipeline.status.Status;

public class CacheEntry {
    private final Status status;
    private final long expiresAtMillis;

    public CacheEntry(Status status, long ttlMillis) {
        this.status = status;
        this.expiresAtMillis = System.currentTimeMillis() + ttlMillis;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAtMillis;
    }

    public Status getStatus() {
        return status;
    }
}
