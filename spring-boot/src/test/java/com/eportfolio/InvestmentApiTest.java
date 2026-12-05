package com.eportfolio;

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
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InvestmentApiTest {
    @Autowired
    private MockMvc mvc;

    private static final String BUY = """
            {"symbol":"aaa","name":"Alpha Bank","type":"STOCK","quantity":100,"price":10}""";

    @Test
    void buySellAndSearch() throws Exception {
        mvc.perform(post("/api/investments").contentType(MediaType.APPLICATION_JSON).content(BUY))
                .andExpect(status().isOk()).andExpect(jsonPath("$.symbol").value("AAA"));
        mvc.perform(post("/api/investments/AAA/sell").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":25,\"price\":20}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.gain").value(237.51));
        mvc.perform(get("/api/investments").param("keywords", "BANK"))
                .andExpect(jsonPath("$[0].quantity").value(75));
    }

    @Test
    void rejectsBadInputAndUnknownSymbol() throws Exception {
        mvc.perform(post("/api/investments").contentType(MediaType.APPLICATION_JSON)
                        .content(BUY.replace("100", "-1")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/investments/NOPE/sell").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantity\":1,\"price\":1}"))
                .andExpect(status().isNotFound());
    }
}
