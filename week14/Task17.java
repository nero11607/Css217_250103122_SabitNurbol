import java.util.HashMap;
import java.util.Map;

public class Task17 {
    interface ForecastService {
        String getForecast(String cityCode);
    }

    static class RemoteWeatherApi implements ForecastService {
        private int fetchCount = 0;

        @Override
        public String getForecast(String cityCode) {
            fetchCount++;
            System.out.println("RemoteWeatherApi: fetching live forecast #" + fetchCount + " for " + cityCode);
            return cityCode + ": Clear 21C (rev " + fetchCount + ")";
        }
    }

    static class CachingForecastProxy implements ForecastService {
        static class CacheEntry {
            final String value;
            final long expiresAtMs;

            CacheEntry(String value, long expiresAtMs) {
                this.value = value;
                this.expiresAtMs = expiresAtMs;
            }
        }

        private final RemoteWeatherApi api = new RemoteWeatherApi();
        private final Map<String, CacheEntry> cache = new HashMap<>();
        private final long ttlMs;

        public CachingForecastProxy(long ttlMs) {
            this.ttlMs = ttlMs;
        }

        @Override
        public String getForecast(String cityCode) {
            long now = System.currentTimeMillis();
            CacheEntry entry = cache.get(cityCode);
            if (entry != null && now < entry.expiresAtMs) {
                System.out.println("CachingForecastProxy: cache hit for " + cityCode);
                return entry.value;
            }
            String fresh = api.getForecast(cityCode);
            cache.put(cityCode, new CacheEntry(fresh, now + ttlMs));
            return fresh;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        ForecastService weather = new CachingForecastProxy(50);
        System.out.println(weather.getForecast("ALA"));
        System.out.println(weather.getForecast("ALA"));
        Thread.sleep(60);
        System.out.println(weather.getForecast("ALA"));
    }
}
