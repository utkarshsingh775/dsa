import java.util.*;

// 1. RateLimiter interface: one method, many algorithms
interface RateLimiter {
    boolean allow(String userId, long nowMs);
}

// 2. Token bucket: bucket of tokens, refilled at a fixed rate, each request takes 1
class TokenBucketLimiter implements RateLimiter {
    int capacity;
    double refillPerMs;
    Map<String, double[]> buckets = new HashMap<>(); // user -> [tokens, lastRefillMs]

    TokenBucketLimiter(int capacity, int refillPerSecond) {
        this.capacity = capacity;
        this.refillPerMs = refillPerSecond / 1000.0;
    }

    public synchronized boolean allow(String userId, long nowMs) {
        double[] b = buckets.get(userId);
        if (b == null) {
            b = new double[]{capacity, nowMs}; // new user starts full
            buckets.put(userId, b);
        }
        double refill = (nowMs - b[1]) * refillPerMs;
        b[0] = Math.min(capacity, b[0] + refill);
        b[1] = nowMs;
        if (b[0] >= 1) {
            b[0] -= 1;
            return true;
        }
        return false;
    }

    double tokens(String userId) {
        return buckets.get(userId)[0];
    }
}

// 3. Sliding window log: keep timestamps of the last window, allow if count < limit
class SlidingWindowLimiter implements RateLimiter {
    int maxRequests;
    long windowMs;
    Map<String, Deque<Long>> logs = new HashMap<>();

    SlidingWindowLimiter(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }

    public synchronized boolean allow(String userId, long nowMs) {
        Deque<Long> q = logs.computeIfAbsent(userId, k -> new ArrayDeque<>());
        while (!q.isEmpty() && nowMs - q.peekFirst() >= windowMs) {
            q.pollFirst(); // drop requests older than the window
        }
        if (q.size() < maxRequests) {
            q.addLast(nowMs);
            return true;
        }
        return false;
    }

    int count(String userId) {
        return logs.get(userId).size();
    }
}

// 4. ApiGateway: picks the limiter per API, rejects with 429
class ApiGateway {
    Map<String, RateLimiter> limiterPerApi = new HashMap<>();

    void register(String api, RateLimiter limiter) {
        limiterPerApi.put(api, limiter);
    }

    String handle(String api, String userId, long nowMs) {
        RateLimiter limiter = limiterPerApi.get(api);
        if (limiter != null && !limiter.allow(userId, nowMs)) {
            return "429 Too Many Requests";
        }
        return "200 OK";
    }
}

// Demo: input + output
public class RateLimiterDemo {
    public static void main(String[] args) {
        System.out.println("Token bucket: capacity 3, refill 1 token/sec");
        TokenBucketLimiter tb = new TokenBucketLimiter(3, 1);
        long[] times = {0, 100, 200, 300, 1300, 1400, 4500};
        for (long t : times) {
            String result = "BLOCKED";
            if (tb.allow("u1", t)) {
                result = "ALLOWED";
            }
            System.out.printf("  t=%4dms  %-8s tokens left %.1f%n", t, result, tb.tokens("u1"));
        }

        System.out.println("Sliding window: max 2 requests per 1000ms");
        SlidingWindowLimiter sw = new SlidingWindowLimiter(2, 1000);
        long[] times2 = {0, 400, 800, 1000, 1300, 1450};
        for (long t : times2) {
            String result = "BLOCKED";
            if (sw.allow("u1", t)) {
                result = "ALLOWED";
            }
            System.out.printf("  t=%4dms  %-8s in window %d%n", t, result, sw.count("u1"));
        }

        System.out.println("Gateway: /login uses sliding window (2/sec), each user separate");
        ApiGateway gw = new ApiGateway();
        gw.register("/login", new SlidingWindowLimiter(2, 1000));
        System.out.println("  u1 " + gw.handle("/login", "u1", 0));
        System.out.println("  u1 " + gw.handle("/login", "u1", 10));
        System.out.println("  u1 " + gw.handle("/login", "u1", 20));
        System.out.println("  u2 " + gw.handle("/login", "u2", 20));
        System.out.println("  /search (no limit) " + gw.handle("/search", "u1", 30));
    }
}
