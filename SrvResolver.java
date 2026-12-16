package net.vansen.fastserverpings.pipeline.srv;

import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;
import java.util.Hashtable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SrvResolver {
    private static final Map<String, Resolved> CACHE = new ConcurrentHashMap<>();

    public Resolved resolve(String host, int defaultPort) {
        String cacheKey = host.toLowerCase() + ":" + defaultPort;
        Resolved cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        Resolved result = new Resolved(host, defaultPort);
        try {
            Hashtable<String, String> env = new Hashtable<>();
            env.put("java.naming.factory.initial", "com.sun.jndi.dns.DnsContextFactory");
            env.put("com.sun.jndi.dns.timeout.initial", "1500");
            env.put("com.sun.jndi.dns.timeout.retries", "1");

            DirContext ctx = new InitialDirContext(env);
            Attributes attrs = ctx.getAttributes("_minecraft._tcp." + host, new String[]{"SRV"});
            Attribute srvAttr = attrs.get("SRV");
            if (srvAttr != null && srvAttr.size() > 0) {
                String record = String.valueOf(srvAttr.get(0));
                String[] parts = record.trim().split("\\s+");
                if (parts.length >= 4) {
                    int srvPort = Integer.parseInt(parts[2]);
                    String target = parts[3];
                    if (target.endsWith(".")) {
                        target = target.substring(0, target.length() - 1);
                    }
                    result = new Resolved(target, srvPort);
                }
            }
            ctx.close();
        } catch (Exception ignored) {
        }

        CACHE.put(cacheKey, result);
        return result;
    }
}
