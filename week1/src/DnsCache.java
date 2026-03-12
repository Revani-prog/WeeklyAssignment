import java.util.*;

class DNSEntry {

    String domain;
    String ipAddress;
    long expiryTime;

    DNSEntry(String domain, String ipAddress, long ttlSeconds) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.expiryTime = System.currentTimeMillis() + (ttlSeconds * 1000);
    }

    boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

class DnsCache {


    LinkedHashMap<String, DNSEntry> cache;

    int capacity;

    int hits = 0;
    int misses = 0;

    public DnsCache(int capacity) {

        this.capacity = capacity;

        cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DnsCache.this.capacity;
            }
        };
    }


    private String queryUpstream(String domain) {

        Random rand = new Random();
        return "172.217.14." + rand.nextInt(255);
    }

    public String resolve(String domain) {

        if (cache.containsKey(domain)) {

            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                hits++;
                return "Cache HIT → " + entry.ipAddress;
            }
            else {
                cache.remove(domain);
            }
        }


        misses++;

        String ip = queryUpstream(domain);

        DNSEntry newEntry = new DNSEntry(domain, ip, 5); // TTL 5 seconds for demo
        cache.put(domain, newEntry);

        return "Cache MISS → Query upstream → " + ip;
    }


    public void cleanExpired() {

        Iterator<Map.Entry<String, DNSEntry>> it = cache.entrySet().iterator();

        while (it.hasNext()) {
            Map.Entry<String, DNSEntry> entry = it.next();

            if (entry.getValue().isExpired()) {
                it.remove();
            }
        }
    }

    public void getCacheStats() {

        int total = hits + misses;

        double hitRate = total == 0 ? 0 : (hits * 100.0) / total;

        System.out.println("Cache Hits: " + hits);
        System.out.println("Cache Misses: " + misses);
        System.out.println("Hit Rate: " + hitRate + "%");
    }

    public static void main(String[] args) throws InterruptedException {

        DnsCache dns = new DnsCache(3);

        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));

        Thread.sleep(6000); // wait for TTL to expire

        System.out.println(dns.resolve("google.com"));

        dns.getCacheStats();
    }
}