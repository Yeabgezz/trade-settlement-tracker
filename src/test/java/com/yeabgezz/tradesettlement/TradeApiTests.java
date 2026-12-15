package com.yeabgezz.tradesettlement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
}
