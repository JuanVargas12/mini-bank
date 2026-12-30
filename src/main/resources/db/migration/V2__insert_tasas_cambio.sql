-- ============================================================
-- V2: Tasas de cambio iniciales (diciembre 2026)
-- COP/USD/EUR con tasas aproximadas de mercado
-- ============================================================

INSERT INTO tasa_cambio (id, divisa_origen, divisa_destino, tasa, fecha) VALUES
    (gen_random_uuid(), 'COP', 'USD', 0.00025000, NOW()),
    (gen_random_uuid(), 'COP', 'EUR', 0.00023000, NOW()),
    (gen_random_uuid(), 'USD', 'COP', 4000.00000000, NOW()),
    (gen_random_uuid(), 'USD', 'EUR', 0.92000000, NOW()),
    (gen_random_uuid(), 'EUR', 'COP', 4350.00000000, NOW()),
    (gen_random_uuid(), 'EUR', 'USD', 1.08000000, NOW());
