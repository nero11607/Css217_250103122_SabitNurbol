public class Task08 {
    interface WeatherDisplay {
        double getTemperatureCelsius();
        double getWindSpeedKmh();
    }

    static class FahrenheitWeatherStation {
        public double readTempFahrenheit() {
            return 77.0;
        }

        public double readWindMph() {
            return 10.0;
        }
    }

    static class LegacySensorAdapter implements WeatherDisplay {
        private final FahrenheitWeatherStation station;

        public LegacySensorAdapter(FahrenheitWeatherStation station) {
            this.station = station;
        }

        @Override
        public double getTemperatureCelsius() {
            return (station.readTempFahrenheit() - 32.0) * 5.0 / 9.0;
        }

        @Override
        public double getWindSpeedKmh() {
            return station.readWindMph() * 1.60934;
        }
    }

    public static void main(String[] args) {
        WeatherDisplay display = new LegacySensorAdapter(new FahrenheitWeatherStation());
        System.out.printf("Temp: %.1f C, Wind: %.1f km/h%n",
                display.getTemperatureCelsius(), display.getWindSpeedKmh());
    }
}
