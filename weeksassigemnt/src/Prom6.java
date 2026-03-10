import java.util.HashMap;
import java.util.Map;

class TokenBucket {

    int maxTokens;
    double refillRate; // tokens per second
    double tokens;
    long lastRefillTime;

    public TokenBucket(int maxTokens, double refillRate) {
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    // refill tokens
    private void refill() {

        long currentTime = System.currentTimeMillis();

        double seconds =
                (currentTime - lastRefillTime) / 1000.0;

        double refill = seconds * refillRate;

        tokens = Math.min(maxTokens, tokens + refill);

        lastRefillTime = currentTime;
    }

    // try to consume token
    public synchronized boolean allowRequest() {

        refill();

        if (tokens >= 1) {
            tokens -= 1;
            return true;
        }

        return false;
    }

    public int remainingTokens() {
        return (int) tokens;
    }
}

public class Prom6 {

    private Map<String, TokenBucket> clients = new HashMap<>();

    private static final int LIMIT = 1000;
    private static final double REFILL_RATE = LIMIT / 3600.0;

    public String checkRateLimit(String clientId) {

        clients.putIfAbsent(clientId,
                new TokenBucket(LIMIT, REFILL_RATE));

        TokenBucket bucket = clients.get(clientId);

        if (bucket.allowRequest()) {

            return "Allowed (" +
                    bucket.remainingTokens() +
                    " requests remaining)";
        }

        return "Denied (Rate limit exceeded)";
    }

    public void getRateLimitStatus(String clientId) {

        TokenBucket bucket = clients.get(clientId);

        if (bucket == null) {
            System.out.println("Client not found");
            return;
        }

        int used = LIMIT - bucket.remainingTokens();

        System.out.println("{used: " + used +
                ", limit: " + LIMIT + "}");
    }

    public static void main(String[] args) {

        Prom6 limiter = new Prom6();

        System.out.println(limiter.checkRateLimit("abc123"));
        System.out.println(limiter.checkRateLimit("abc123"));
        System.out.println(limiter.checkRateLimit("abc123"));

        limiter.getRateLimitStatus("abc123");
    }
}