package com.bank.cards.task;

import com.bank.cards.support.BaseIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Задание 7.1. Блокировка и разблокировка карты.
 */
@Tag("task-7-1")
@DisplayName("Задание 7.1: POST /api/cards/{id}/block и /unblock")
class Task_7_1_BlockUnblockTest extends BaseIntegrationTest {

    @Test
    @Transactional
    @DisplayName("Блокировка активной карты 2001 → BLOCKED")
    void blockActiveCard() throws Exception {
        mockMvc.perform(post("/api/cards/2001/block"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2001))
                .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    @Transactional
    @DisplayName("Разблокировка заблокированной карты 2002 → ACTIVE")
    void unblockBlockedCard() throws Exception {
        mockMvc.perform(post("/api/cards/2002/unblock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @Transactional
    @DisplayName("Блокировка уже заблокированной карты 2002 → 409")
    void blockBlockedCardIs409() throws Exception {
        mockMvc.perform(post("/api/cards/2002/block"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CARD_OPERATION_CONFLICT"));
    }

    @Test
    @Transactional
    @DisplayName("Блокировка закрытой карты 2003 → 409")
    void blockClosedCardIs409() throws Exception {
        mockMvc.perform(post("/api/cards/2003/block"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CARD_OPERATION_CONFLICT"))
                .andExpect(jsonPath("$.message", containsString("ACTIVE")));
    }

    @Test
    @Transactional
    @DisplayName("Разблокировка активной карты 2001 → 409")
    void unblockActiveCardIs409() throws Exception {
        mockMvc.perform(post("/api/cards/2001/unblock"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CARD_OPERATION_CONFLICT"))
                .andExpect(jsonPath("$.message", containsString("BLOCKED")));
    }

    @Test
    @Transactional
    @DisplayName("Блокировка несуществующей карты → 404")
    void blockUnknownCardIs404() throws Exception {
        mockMvc.perform(post("/api/cards/999999/block"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CARD_NOT_FOUND"));
    }
}
