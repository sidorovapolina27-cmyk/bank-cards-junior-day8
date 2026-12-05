package com.bank.cards.task;

import com.bank.cards.support.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Задание 7.4. Массовое истечение просроченных карт.
 */
@Tag("task-7-4")
@DisplayName("Задание 7.4: POST /api/cards/maintenance/expire-cards")
class Task_7_4_ExpireCardsTest extends BaseIntegrationTest {

    @Test
    @Sql("/sql/insert-expired-card.sql")
    @Transactional
    @DisplayName("Просроченная активная карта 2099 становится EXPIRED, повторный запуск — 0")
    void expireOverdueCards() throws Exception {
        mockMvc.perform(post("/api/cards/maintenance/expire-cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired").value(1));

        mockMvc.perform(get("/api/cards/2099"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EXPIRED"));

        mockMvc.perform(post("/api/cards/maintenance/expire-cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired").value(0));
    }

    @Test
    @Transactional
    @DisplayName("Без просроченных карт операция отвечает 0 и ничего не трогает")
    void nothingToExpire() throws Exception {
        mockMvc.perform(post("/api/cards/maintenance/expire-cards"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expired").value(0));

        mockMvc.perform(get("/api/cards/2001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }
}
