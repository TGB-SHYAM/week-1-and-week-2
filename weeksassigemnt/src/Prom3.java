import java.util.*;

class DNSEntry {
    String domain;
    String ipAddress;
    long expiryTime;

    public DNSEntry(String domain, String ipAddress, int ttlSeconds) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000);
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

public class Prom3 {

    private static final int MAX_CACHE_SIZE = 5;

    // LRU Cache
    private LinkedHashMap<String, DNSEntry> cache =
            new LinkedHashMap<String, DNSEntry>(16, 0.75f, true) {
                protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                    return size() > MAX_CACHE_SIZE;
                }
            };

    private int cacheHits = 0;
    private int cacheMiss = 0;

    // Simulate upstream DNS lookup
    private String queryUpstreamDNS(String domain) {
        Random rand = new Random();
        return "172.217.14." + rand.nextInt(255);
    }

    // Resolve domain
    public String resolve(String domain) {

        if (cache.containsKey(domain)) {

            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                cacheHits++;
                return "Cache HIT → " + entry.ipAddress;
            } else {
                cache.remove(domain);
                System.out.println("Cache EXPIRED → Querying upstream");
            }
        }

        cacheMiss++;

        String ip = queryUpstreamDNS(domain);

        DNSEntry newEntry = new DNSEntry(domain, ip, 10); // TTL 10 seconds

        cache.put(domain, newEntry);

        return "Cache MISS → Upstream IP: " + ip;
    }

    // Show statistics
    public void getCacheStats() {

        int total = cacheHits + cacheMiss;
        double hitRate = total == 0 ? 0 : ((double) cacheHits / total) * 100;

        System.out.println("Cache Hits: " + cacheHits);
        System.out.println("Cache Misses: " + cacheMiss);
        System.out.println("Hit Rate: " + hitRate + "%");
    }

    public static void main(String[] args) throws InterruptedException {

        Prom3 dns = new Prom3();

        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));

        // wait for TTL expiry
        Thread.sleep(11000);

        System.out.println(dns.resolve("google.com"));

        dns.getCacheStats();
    }
}