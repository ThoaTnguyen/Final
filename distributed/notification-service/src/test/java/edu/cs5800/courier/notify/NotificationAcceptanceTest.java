package edu.cs5800.courier.notify;

import edu.cs5800.courier.notify.domain.Notification;
import edu.cs5800.courier.notify.domain.NotificationBoard;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationAcceptanceTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private NotificationBoard board;

    @Test
    void aPostedNoticeIsReturnedByTheApi() throws Exception {
        board.post(new Notification(
                "ORDER_PLACED",
                "ord-1",
                "Grace ordered from Pho Bac",
                Instant.parse("2026-12-04T18:00:00Z")));

        mvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("ORDER_PLACED"))
                .andExpect(jsonPath("$[0].orderId").value("ord-1"))
                .andExpect(jsonPath("$[0].message").value("Grace ordered from Pho Bac"));
    }
}
