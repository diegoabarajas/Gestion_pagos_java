-- =============================================================================
-- Schema para el microservicio Gestion de Pagos (PostgreSQL)
-- =============================================================================

-- Tabla de pagos. Los nombres de columna en snake_case para consistencia con SQL.
-- Restriccion UNIQUE: evita duplicados (idempotencia). Crea indice unico implicito para busqueda rapida.
CREATE TABLE IF NOT EXISTS payments (
    id                BIGSERIAL PRIMARY KEY,
    numero_credito    VARCHAR(100) NOT NULL,
    valor             NUMERIC(19, 2) NOT NULL CHECK (valor > 0),
    fecha             DATE NOT NULL,
    CONSTRAINT uq_payment_idempotencia UNIQUE (numero_credito, fecha, valor)
);

-- Indice para listar pagos por credito ordenados por fecha (GET /payments/{numeroCredito}).
-- Justificacion: las consultas filtran por numero_credito y ordenan por fecha; el indice evita full scan.
CREATE INDEX IF NOT EXISTS idx_payments_numero_credito_fecha
    ON payments (numero_credito, fecha);

-- Indice para comprobar existencia en idempotencia (numero_credito + fecha + valor).
-- Justificacion: el constraint UNIQUE ya crea un indice implicito; este indice explicito es opcional
-- si se desea soportar consultas por rango de fechas. Se puede omitir y usar solo el UNIQUE.
-- Mantenemos el UNIQUE como garantia de no duplicados.

-- =============================================================================
-- Consulta 1: Total pagado por numero_credito
-- =============================================================================
SELECT numero_credito, SUM(valor) AS total_pagado
FROM payments
GROUP BY numero_credito;

-- =============================================================================
-- Consulta 2: Top 5 creditos con mayor pago en un rango de fechas
-- Sustituir '2026-01-01' y '2026-12-31' por las fechas deseadas.
-- =============================================================================
SELECT numero_credito, SUM(valor) AS total_pagado
FROM payments
WHERE fecha BETWEEN '2026-01-01' AND '2026-12-31'
GROUP BY numero_credito
ORDER BY total_pagado DESC
LIMIT 5;
