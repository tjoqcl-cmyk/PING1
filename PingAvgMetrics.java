package net.vansen.fastserverpings.metrics;

import java.util.ArrayDeque;
import java.util.Deque;

public class PingAvgMetrics {
    private final int maxSamples;
    private final Deque<Long> samples = new ArrayDeque<>();
    private long totalPings = 0;

    public PingAvgMetrics(int maxSamples) {
        this.maxSamples = Math.max(1, maxSamples);
    }

    public synchronized void record(long pingMs) {
        if (pingMs < 0) {
            return;
        }
        totalPings++;
        if (samples.size() >= maxSamples) {
            samples.removeFirst();
        }
        samples.addLast(pingMs);
    }

    public synchronized double getAverageMs() {
        if (samples.isEmpty()) {
            return -1.0;
        }
        long sum = 0;
        for (long v : samples) {
            sum += v;
        }
        return (double) sum / samples.size();
    }

    public synchronized long getTotalPings() {
        return totalPings;
    }

    public synchronized void reset() {
        samples.clear();
        totalPings = 0;
    }
}
