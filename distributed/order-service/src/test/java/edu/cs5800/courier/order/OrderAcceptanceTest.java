package edu.cs5800.courier.order;

import edu.cs5800.courier.order.messaging.InMemoryOrderPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderAcceptanceTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private InMemoryOrderPublisher publisher;

    @Test
    void placingAPartnerOrderReturnsCreatedAndPublishesAMessage() throws Exception {
        int before = publisher.messages().size();
        String body = """
                {"customerName":"Grace Hopper","restaurant":"Pho Bac","dropoffLatitude":47.6097,"dropoffLongitude":-122.3331,"itemCount":2,"priority":"WEATHER"}
                """;
        String response = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.restaurant").value("Pho Bac"))
                .andReturn().getResponse().getContentAsString();
        assertThat(publisher.messages()).hasSize(before + 1);
        String id = response.replaceAll("(?s).*\"id\"\\s*:\\s*\"(ord-\\d+)\".*", "$1");
        mvc.perform(get("/api/orders/" + id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
    }

    @Test
    void unknownRestaurantIsRejectedAndDoesNotPublish() throws Exception {
        int before = publisher.messages().size();
        String body = """
                {"customerName":"Grace","restaurant":"Unknown Cafe","dropoffLatitude":47.61,"dropoffLongitude":-122.33,"itemCount":1}
                """;
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("partner")));
        assertThat(publisher.messages()).hasSize(before);
    }

    @Test
    void dropoffOutsideSeattleIsRejected() throws Exception {
        String body = """
                {"customerName":"Grace","restaurant":"Tamarind Tree","dropoffLatitude":40.71,"dropoffLongitude":-74.0,"itemCount":1}
                """;
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("Seattle")));
    }
}
