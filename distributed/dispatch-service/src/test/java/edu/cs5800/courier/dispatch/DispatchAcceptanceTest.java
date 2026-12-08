package edu.cs5800.courier.dispatch;

import edu.cs5800.courier.dispatch.application.DispatchFacade;
import edu.cs5800.courier.dispatch.domain.Assignment;
import edu.cs5800.courier.dispatch.domain.weather.WeatherPort;
import edu.cs5800.courier.dispatch.domain.weather.WeatherSnapshot;
import edu.cs5800.courier.messaging.OrderPlacedMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DispatchAcceptanceTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DispatchFacade facade;

    @TestConfiguration
    static class FakeWeather {
        @Bean
        @Primary
        WeatherPort fakeWeatherPort() {
            return (lat, lon) -> WeatherSnapshot.live(8, 2, 10, 61);
        }
    }

    @Test
    void aPlacedOrderIsAssignedFromFakeWeather() throws Exception {
        Assignment assignment = facade.handle(new OrderPlacedMessage(
                "ord-accept", "Grace", "Pho Bac", 47.61, -122.33, 2, "WEATHER", Instant.parse("2026-12-04T18:00:00Z")));

        assertThat(assignment.courierId()).isEqualTo("car-cy");
        assertThat(assignment.vehicle()).isEqualTo("CAR");
        assertThat(assignment.strategy()).isEqualTo("WEATHER_AWARE");

        mvc.perform(get("/api/assignments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].orderId").value("ord-accept"))
                .andExpect(jsonPath("$[0].courierId").value("car-cy"))
                .andExpect(jsonPath("$[0].vehicle").value("CAR"));
    }
}
