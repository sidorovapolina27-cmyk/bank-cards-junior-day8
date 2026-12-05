package com.bank.cards.task;

import com.bank.cards.support.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Задание 7.2. Перевыпуск карты.
 */
@Tag("task-7-2")
@DisplayName("Задание 7.2: POST /api/cards/{id}/reissue")
class Task_7_2_ReissueTest extends BaseIntegrationTest {

    @Test
    @Transactional
    @DisplayName("Перевыпуск активной карты: новая карта с новым PAN и ссылкой на старую")
    void reissueActiveCard() throws Exception {
        String response = mockMvc.perform(post("/api/cards/2001/reissue"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.clientId").value(1001))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.pan", matchesPattern("2204\\d{12}")))
                .andExpect(jsonPath("$.pan").value(org.hamcrest.Matchers.not("2200000000001001")))
                .andExpect(jsonPath("$.cardHolderName").value("IVAN IVANOV"))
                .andExpect(jsonPath("$.paymentSystem").value("MIR"))
                .andExpect(jsonPath("$.productName").value("Карта Классическая"))
                .andExpect(jsonPath("$.currencyCode").value("RUB"))
                .andExpect(jsonPath("$.reissuedFromId").value(2001))
                .andExpect(jsonPath("$.validFrom").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.validTo").value(LocalDate.now().plusYears(4).toString()))
                .andReturn().getResponse().getContentAsString();

        String newId = com.jayway.jsonpath.JsonPath.read(response, "$.id").toString();

        mockMvc.perform(get("/api/cards/" + newId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"));
    }

    @Test
    @Transactional
    @DisplayName("Старая карта после перевыпуска — CLOSED")
    void oldCardIsClosed() throws Exception {
        mockMvc.perform(post("/api/cards/2001/reissue"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/cards/2001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    @Transactional
    @DisplayName("Перевыпуск закрытой карты 2003 → 409")
    void reissueClosedCardIs409() throws Exception {
        mockMvc.perform(post("/api/cards/2003/reissue"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CARD_OPERATION_CONFLICT"));
    }

    @Test
    @Transactional
    @DisplayName("Перевыпуск истёкшей карты 2007 разрешён")
    void reissueExpiredCardAllowed() throws Exception {
        mockMvc.perform(post("/api/cards/2007/reissue"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pan", matchesPattern("2204\\d{12}")))
                .andExpect(jsonPath("$.reissuedFromId").value(2007));
    }
}
