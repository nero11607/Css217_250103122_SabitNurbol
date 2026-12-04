import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class Task19 {
    interface SmsGateway {
        boolean sendMessage(String recipient, String text);
    }

    static class CarrierSmsGateway implements SmsGateway {
        @Override
        public boolean sendMessage(String recipient, String text) {
            System.out.println("CarrierSmsGateway: sent to " + recipient + " -> " + text);
            return true;
        }
    }

    static class RateLimitProxy implements SmsGateway {
        private final SmsGateway realGateway;
        private final String clientKey;
        private final int maxRequests;
        private final long windowMs;
        private final Map<String, Deque<Long>> requestLogs = new HashMap<>();

        public RateLimitProxy(SmsGateway realGateway, String clientKey, int maxRequests, long windowMs) {
            this.realGateway = realGateway;
            this.clientKey = clientKey;
            this.maxRequests = maxRequests;
            this.windowMs = windowMs;
        }

        @Override
        public boolean sendMessage(String recipient, String text) {
            long now = System.currentTimeMillis();
            Deque<Long> timestamps = requestLogs.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
            while (!timestamps.isEmpty() && now - timestamps.peekFirst() >= windowMs) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxRequests) {
                System.out.println("RateLimitProxy: rejected request for client " + clientKey + " (quota exceeded)");
                return false;
            }
            timestamps.addLast(now);
            return realGateway.sendMessage(recipient, text);
        }
    }

    public static void main(String[] args) {
        SmsGateway gateway = new RateLimitProxy(new CarrierSmsGateway(), "client-A", 2, 1000);
        System.out.println("SMS 1: " + gateway.sendMessage("+77010000001", "Code 1111"));
        System.out.println("SMS 2: " + gateway.sendMessage("+77010000001", "Code 2222"));
        System.out.println("SMS 3: " + gateway.sendMessage("+77010000001", "Code 3333"));
    }
}
