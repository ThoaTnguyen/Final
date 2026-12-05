package edu.cs5800.courier.dispatch.domain.weather;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenMeteoWeatherAdapterTest {

    @Test
    void adapterMapsThePublicForecastPayload() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.open-meteo.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(containsString("/v1/forecast")))
                .andRespond(withSuccess("""
                        {"current":{"temperature_2m":8.5,"precipitation":2.0,"wind_speed_10m":12.0,"weather_code":61}}
                        """, MediaType.APPLICATION_JSON));

        WeatherSnapshot snapshot = new OpenMeteoWeatherAdapter(builder.build()).current(47.61, -122.33);

        assertThat(snapshot.temperatureC()).isEqualTo(8.5);
        assertThat(snapshot.precipitationMm()).isEqualTo(2.0);
        assertThat(snapshot.severe()).isTrue();
        server.verify();
    }

    @Test
    void httpFailureBecomesAWeatherException() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://api.open-meteo.com");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(containsString("/v1/forecast"))).andRespond(withServerError());

        assertThatThrownBy(() -> new OpenMeteoWeatherAdapter(builder.build()).current(47.61, -122.33))
                .isInstanceOf(WeatherException.class);
    }
}
