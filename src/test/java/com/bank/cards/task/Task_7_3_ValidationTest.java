package com.bank.cards.task;

import com.bank.cards.support.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Задание 7.3. Bean Validation на выпуске карты.
 */
@Tag("task-7-3")
@DisplayName("Задание 7.3: валидация CreateCardRequest")
class Task_7_3_ValidationTest extends BaseIntegrationTest {

    @Test
    @Transactional
    @DisplayName("POST без clientId → 400 VALIDATION_ERROR, ошибка про clientId")
    void missingClientId() throws Exception {
        String body = """
                {"pan":"2200000000001234","cardHolderName":"IVAN IVANOV",
                 "cardType":"DEBIT","paymentSystem":"MIR",
                 "validFrom":"2026-01-01","validTo":"2031-01-01",
                 "productName":"Карта Классическая"}
                """;

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("clientId")))
                .andExpect(jsonPath("$.details", hasItem(containsString("clientId"))));
    }

    @Test
    @Transactional
    @DisplayName("POST с коротким pan → 400, ошибка про pan")
    void shortPan() throws Exception {
        String body = """
                {"clientId":1001,"pan":"123","cardHolderName":"IVAN IVANOV",
                 "cardType":"DEBIT","paymentSystem":"MIR",
                 "validFrom":"2026-01-01","validTo":"2031-01-01",
                 "productName":"Карта Классическая"}
                """;

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("pan")))
                .andExpect(jsonPath("$.details", hasItem(containsString("pan"))));
    }

    @Test
    @Transactional
    @DisplayName("POST с pan из букв → 400")
    void nonDigitPan() throws Exception {
        String body = """
                {"clientId":1001,"pan":"abcd1234abcd1234","cardHolderName":"IVAN IVANOV",
                 "cardType":"DEBIT","paymentSystem":"MIR",
                 "validFrom":"2026-01-01","validTo":"2031-01-01",
                 "productName":"Карта Классическая"}
                """;

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @Transactional
    @DisplayName("POST с validTo в прошлом → 400")
    void pastValidTo() throws Exception {
        String body = """
                {"clientId":1001,"pan":"2200000000001234","cardHolderName":"IVAN IVANOV",
                 "cardType":"DEBIT","paymentSystem":"MIR",
                 "validFrom":"2020-01-01","validTo":"2020-01-01",
                 "productName":"Карта Классическая"}
                """;

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("validTo")));
    }

    @Test
    @Transactional
    @DisplayName("POST с validFrom в будущем → 400")
    void futureValidFrom() throws Exception {
        String body = """
                {"clientId":1001,"pan":"2200000000001234","cardHolderName":"IVAN IVANOV",
                 "cardType":"DEBIT","paymentSystem":"MIR",
                 "validFrom":"2035-01-01","validTo":"2036-01-01",
                 "productName":"Карта Классическая"}
                """;

        mockMvc.perform(post("/api/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message", containsString("validFrom")));
    }
}
