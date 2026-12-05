package edu.cs5800.courier.dispatch;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DispatchAcceptanceTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void dispatchServiceExposesAssignmentsAndWeatherStats() throws Exception {
        mvc.perform(get("/api/assignments")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/weather/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logCalls").value(0))
                .andExpect(jsonPath("$.cacheMisses").value(0));
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(jsonPath("$.publicApi").exists());
    }
}
