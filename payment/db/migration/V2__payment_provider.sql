-- Payment service: bổ sung cột phục vụ VNPAY/MoMo + hoàn tiền.
-- Hibernate ddl-auto=update đã tự thêm cột ở môi trường dev.
-- File này dùng cho môi trường có quản lý migration thủ công.

ALTER TABLE transactions
    ADD COLUMN IF NOT EXISTS idempotency_key VARCHAR(255) UNIQUE,
    ADD COLUMN IF NOT EXISTS provider VARCHAR(20),
    ADD COLUMN IF NOT EXISTS provider_transaction_id VARCHAR(100),
    ADD COLUMN IF NOT EXISTS refund_reason TEXT,
    ADD COLUMN IF NOT EXISTS refunded_amount NUMERIC(38, 2),
    ADD COLUMN IF NOT EXISTS refunded_at TIMESTAMP;

CREATE INDEX IF NOT EXISTS idx_txn_provider_ref
    ON transactions (provider, provider_transaction_id);

CREATE INDEX IF NOT EXISTS idx_txn_idempotency_key
    ON transactions (idempotency_key);

CREATE TABLE IF NOT EXISTS payment_webhooks (
    id BIGSERIAL PRIMARY KEY,
    provider VARCHAR(20),
    payload TEXT,
    reference_code VARCHAR(255),
    signature_valid BOOLEAN,
    processed BOOLEAN,
    created_at TIMESTAMP
);
