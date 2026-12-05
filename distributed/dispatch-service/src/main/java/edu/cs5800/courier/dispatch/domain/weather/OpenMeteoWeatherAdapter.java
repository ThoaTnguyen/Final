package edu.cs5800.courier.dispatch.domain.weather;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Adapter: Open-Meteo's JSON becomes a {@link WeatherSnapshot}. Callers never see HTTP.
 * Public API, no key: https://api.open-meteo.com/v1/forecast
 */
public final class OpenMeteoWeatherAdapter implements WeatherPort {

    private final RestClient client;

    public OpenMeteoWeatherAdapter(RestClient client) {
        this.client = client;
    }

    @Override
    public WeatherSnapshot current(double latitude, double longitude) {
        try {
            JsonNode body = client.get()
                    .uri(uriBuilder -> uriBuilder.path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", "temperature_2m,precipitation,wind_speed_10m,weather_code")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);
            JsonNode current = body == null ? null : body.get("current");
            if (current == null || current.get("temperature_2m") == null) {
                throw new WeatherException("Open-Meteo response did not include current weather");
            }
            return WeatherSnapshot.live(
                    current.get("temperature_2m").asDouble(),
                    current.path("precipitation").asDouble(),
                    current.path("wind_speed_10m").asDouble(),
                    current.path("weather_code").asInt());
        } catch (WeatherException ex) {
            throw ex;
        } catch (RestClientException ex) {
            throw new WeatherException("Open-Meteo call failed: " + ex.getMessage());
        }
    }
}
