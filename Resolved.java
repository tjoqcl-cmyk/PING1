package net.vansen.fastserverpings.pipeline.srv;

public class Resolved {
    private final String host;
    private final int port;

    public Resolved(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
