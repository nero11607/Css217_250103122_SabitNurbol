import java.util.HashMap;
import java.util.Map;

public class Task06 {
    static class HttpRequest {
        final String url;
        final Map<String, String> headers = new HashMap<>();

        public HttpRequest(String url) {
            this.url = url;
        }
    }

    interface HttpClient {
        String execute(HttpRequest request);
    }

    static class CoreHttpClient implements HttpClient {
        private int callCount = 0;

        @Override
        public String execute(HttpRequest request) {
            callCount++;
            if (!request.headers.containsKey("Authorization")) {
                throw new RuntimeException("401 Unauthorized");
            }
            if (callCount < 3) {
                throw new RuntimeException("503 Transient Error on attempt " + callCount);
            }
            return "200 OK (" + request.url + ")";
        }
    }

    static class BearerAuthDecorator implements HttpClient {
        private final HttpClient wrapped;
        private final String token;

        public BearerAuthDecorator(HttpClient wrapped, String token) {
            this.wrapped = wrapped;
            this.token = token;
        }

        @Override
        public String execute(HttpRequest request) {
            request.headers.put("Authorization", "Bearer " + token);
            return wrapped.execute(request);
        }
    }

    static class RequestMetricsDecorator implements HttpClient {
        private final HttpClient wrapped;

        public RequestMetricsDecorator(HttpClient wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public String execute(HttpRequest request) {
            long start = System.nanoTime();
            try {
                String response = wrapped.execute(request);
                long elapsedUs = (System.nanoTime() - start) / 1000;
                System.out.println("Metrics: success in " + elapsedUs + "us");
                return response;
            } catch (RuntimeException ex) {
                long elapsedUs = (System.nanoTime() - start) / 1000;
                System.out.println("Metrics: failure in " + elapsedUs + "us (" + ex.getMessage() + ")");
                throw ex;
            }
        }
    }

    static class RetryBackoffDecorator implements HttpClient {
        private final HttpClient wrapped;
        private final int maxAttempts;

        public RetryBackoffDecorator(HttpClient wrapped, int maxAttempts) {
            this.wrapped = wrapped;
            this.maxAttempts = maxAttempts;
        }

        @Override
        public String execute(HttpRequest request) {
            RuntimeException lastError = null;
            for (int attempt = 1; attempt <= maxAttempts; attempt++) {
                try {
                    return wrapped.execute(request);
                } catch (RuntimeException ex) {
                    lastError = ex;
                    int backoffMs = 10 * (1 << (attempt - 1));
                    System.out.println("RetryBackoff: attempt " + attempt + " failed, backoff " + backoffMs + "ms");
                }
            }
            throw lastError;
        }
    }

    public static void main(String[] args) {
        HttpClient client = new RetryBackoffDecorator(
                new RequestMetricsDecorator(
                        new BearerAuthDecorator(new CoreHttpClient(), "sec_token_42")),
                4);
        String result = client.execute(new HttpRequest("https://api.example.com/orders"));
        System.out.println("Final Response: " + result);
    }
}
