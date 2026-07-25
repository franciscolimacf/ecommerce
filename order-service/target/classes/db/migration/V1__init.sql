CREATE TABLE tb_order (
                          id                     UUID PRIMARY KEY,
                          tenant_id              VARCHAR(255) NOT NULL,
                          customer_id            VARCHAR(255) NOT NULL,
                          items_json             TEXT NOT NULL,
                          delivery_address_json  TEXT NOT NULL,
                          total_amount           NUMERIC(19, 2) NOT NULL,
                          status                 VARCHAR(50) NOT NULL,
                          created_at             TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_tb_order_tenant_id ON tb_order (tenant_id);

CREATE TABLE tb_outbox (
                           event_id     UUID PRIMARY KEY,
                           event_type   VARCHAR(100) NOT NULL,
                           topic        VARCHAR(255) NOT NULL,
                           payload      TEXT NOT NULL,
                           created_at   TIMESTAMPTZ NOT NULL,
                           processed    BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_tb_outbox_unprocessed ON tb_outbox (processed, created_at) WHERE NOT processed;