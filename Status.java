package net.vansen.fastserverpings.pipeline.status;

public class Status {
    private final StatusType type;
    private final String address;
    private final long pingMs;
    private final String detail;

    public Status(StatusType type, String address, long pingMs, String detail) {
        this.type = type;
        this.address = address;
        this.pingMs = pingMs;
        this.detail = detail;
    }

    public StatusType getType() {
        return type;
    }

    public String getAddress() {
        return address;
    }

    public long getPingMs() {
        return pingMs;
    }

    public String getDetail() {
        return detail;
    }
}
