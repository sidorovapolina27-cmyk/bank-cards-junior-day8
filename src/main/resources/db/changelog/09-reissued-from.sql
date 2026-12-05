-- 7.2: связь перевыпущенной карты с исходной.

ALTER TABLE cards ADD COLUMN reissued_from_id BIGINT REFERENCES cards (id);
