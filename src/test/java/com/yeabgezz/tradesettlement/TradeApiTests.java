package com.yeabgezz.tradesettlement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TradeApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createAndListExampleTrade() throws Exception {
        mockMvc.perform(post("/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"EXMPL\",\"side\":\"BUY\","
                                + "\"quantity\":10,\"price\":25.50}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("EXMPL"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        mockMvc.perform(get("/trades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].symbol").value("EXMPL"));

        mockMvc.perform(post("/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"\",\"quantity\":10}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void settleAndFailWithReason() throws Exception {
        String body = mockMvc.perform(post("/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"EXMPL\",\"quantity\":5,\"price\":10}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = new tools.jackson.databind.ObjectMapper()
                .readTree(body).get("id").asText();

        // Failing without a reason is rejected.
        mockMvc.perform(put("/trades/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"FAILED\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(put("/trades/" + id + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"FAILED\","
                                + "\"failReason\":\"Example: shares not delivered\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FAILED"))
                .andExpect(jsonPath("$.failReason")
                        .value("Example: shares not delivered"));
    }

    @Test
    void validationAndFiltering() throws Exception {
        mockMvc.perform(post("/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"EXMPL\",\"side\":\"HOLD\","
                                + "\"quantity\":1,\"price\":10}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"EXMPL\",\"quantity\":1,\"price\":0}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/trades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"symbol\":\"DEMO\",\"quantity\":2,\"price\":5}"))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/trades?symbol=demo&status=pending"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].symbol").value("DEMO"));
        mockMvc.perform(get("/trades?status=FAILED&symbol=DEMO"))
                .andExpect(jsonPath("$.length()").value(0));
    }
}
