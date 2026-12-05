-- Тестовые данные: просроченная активная карта для проверки batch-операции.

INSERT INTO cards (id, client_id, pan, card_holder_name, card_type, payment_system, status,
                   valid_from, valid_to, product_name, card_design, currency_code, created_at)
VALUES (2099, 1001, '2200000000209999', 'IVAN IVANOV', 'DEBIT', 'MIR', 'ACTIVE',
        CURRENT_DATE - 400, CURRENT_DATE - 1, 'Карта Просрочка', 'Синяя классика', 'RUB', CURRENT_DATE - 400);
