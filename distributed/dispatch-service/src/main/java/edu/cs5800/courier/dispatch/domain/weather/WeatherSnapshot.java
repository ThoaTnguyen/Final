package edu.cs5800.courier.dispatch.domain.weather;

import java.util.Locale;

public record WeatherSnapshot(
        double temperatureC,
        double precipitationMm,
        double windKph,
        int weatherCode,
        boolean consulted,
        boolean available
) {
    public boolean severe() {
        if (!available) {
            return consulted;
        }
        boolean storm = weatherCode >= 95;
        boolean snow = weatherCode >= 71 && weatherCode <= 77;
        return precipitationMm >= 0.5 || windKph >= 40.0 || storm || snow;
    }

    public String summary() {
        if (!consulted) {
            return "not consulted";
        }
        if (!available) {
            return "unavailable";
        }
        return String.format(Locale.US, "%.1fC precip %.1fmm wind %.0fkm/h code %d",
                temperatureC, precipitationMm, windKph, weatherCode);
    }

    public static WeatherSnapshot live(double temperatureC, double precipitationMm, double windKph, int weatherCode) {
        return new WeatherSnapshot(temperatureC, precipitationMm, windKph, weatherCode, true, true);
    }

    public static WeatherSnapshot unavailable() {
        return new WeatherSnapshot(0, 0, 0, 0, true, false);
    }

    public static WeatherSnapshot notConsulted() {
        return new WeatherSnapshot(0, 0, 0, 0, false, false);
    }
}
