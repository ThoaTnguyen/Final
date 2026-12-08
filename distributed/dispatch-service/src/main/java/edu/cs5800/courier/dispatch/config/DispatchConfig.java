package edu.cs5800.courier.dispatch.config;

import edu.cs5800.courier.dispatch.domain.strategy.CourierSelectionStrategy;
import edu.cs5800.courier.dispatch.domain.strategy.FastestAvailableSelection;
import edu.cs5800.courier.dispatch.domain.strategy.WeatherAwareSelection;
import edu.cs5800.courier.dispatch.domain.weather.CachingWeatherProxy;
import edu.cs5800.courier.dispatch.domain.weather.LoggingWeatherDecorator;
import edu.cs5800.courier.dispatch.domain.weather.OpenMeteoWeatherAdapter;
import edu.cs5800.courier.dispatch.domain.weather.TimeSource;
import edu.cs5800.courier.dispatch.domain.weather.WeatherPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class DispatchConfig {

    @Bean
    RestClient openMeteoClient(
            @Value("${nimbus.weather.base-url:https://api.open-meteo.com}") String baseUrl,
            @Value("${nimbus.weather.connect-timeout-seconds:3}") long connectTimeoutSeconds,
            @Value("${nimbus.weather.read-timeout-seconds:5}") long readTimeoutSeconds
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(connectTimeoutSeconds));
        factory.setReadTimeout(Duration.ofSeconds(readTimeoutSeconds));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    /**
     * The call chain the video should point at: decorator, then proxy, then the Open-Meteo adapter.
     */
    @Bean
    WeatherPort weatherPort(RestClient openMeteoClient, TimeSource clock, @Value("${nimbus.weather.cache-seconds:300}") long cacheSeconds) {
        WeatherPort adapter = new OpenMeteoWeatherAdapter(openMeteoClient);
        WeatherPort caching = new CachingWeatherProxy(adapter, clock, cacheSeconds);
        return new LoggingWeatherDecorator(caching);
    }

    @Bean
    CourierSelectionStrategy weatherAware() {
        return new WeatherAwareSelection();
    }

    @Bean
    CourierSelectionStrategy fastest() {
        return new FastestAvailableSelection();
    }
}
