import java.util.*;

class TokenBucket {
    int tokens;
    int maxTokens;
    long lastRefillTime;
    int refillRate;

    TokenBucket(int maxTokens, int refillRate) {
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    synchronized boolean allowRequest() {
        refill();
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }

    void refill() {
        long now = System.currentTimeMillis();
        long elapsed = (now - lastRefillTime) / 1000;
        int tokensToAdd = (int) (elapsed * refillRate);
        if (tokensToAdd > 0) {
            tokens = Math.min(maxTokens, tokens + tokensToAdd);
            lastRefillTime = now;
        }
    }

    int remaining() {
        refill();
        return tokens;
    }

    int used() {
        return maxTokens - remaining();
    }

    long resetTime() {
        return lastRefillTime + (3600 * 1000);
    }
}

class ApiGateway {

    HashMap<String, TokenBucket> clients = new HashMap<>();
    int LIMIT = 1000;
    int REFILL_RATE = LIMIT / 3600;

    synchronized String checkRateLimit(String clientId) {
        clients.putIfAbsent(clientId, new TokenBucket(LIMIT, REFILL_RATE));
        TokenBucket bucket = clients.get(clientId);

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.remaining() + " requests remaining)";
        } else {
            long retry = (bucket.resetTime() - System.currentTimeMillis()) / 1000;
            return "Denied (0 requests remaining, retry after " + retry + "s)";
        }
    }

    Map<String, Object> getRateLimitStatus(String clientId) {
        clients.putIfAbsent(clientId, new TokenBucket(LIMIT, REFILL_RATE));
        TokenBucket bucket = clients.get(clientId);

        Map<String, Object> status = new HashMap<>();
        status.put("used", bucket.used());
        status.put("limit", LIMIT);
        status.put("reset", bucket.resetTime());

        return status;
    }

    public static void main(String[] args) {

        ApiGateway api = new ApiGateway();

        System.out.println(api.checkRateLimit("abc123"));
        System.out.println(api.checkRateLimit("abc123"));

        for (int i = 0; i < 1000; i++) {
            api.checkRateLimit("abc123");
        }

        System.out.println(api.checkRateLimit("abc123"));

        System.out.println(api.getRateLimitStatus("abc123"));
    }
}
