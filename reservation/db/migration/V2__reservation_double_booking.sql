-- Reservation service: chống double-booking + cột phục vụ huỷ lịch.
-- Hibernate ddl-auto=update tự thêm cột ở môi trường dev.

ALTER TABLE reservations
    ADD COLUMN IF NOT EXISTS cancelled_at TIMESTAMP,
    ADD COLUMN IF NOT EXISTS cancelled_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS cancel_reason VARCHAR(255);

-- Ràng buộc DB-level: mỗi bàn chỉ có 1 reservation đang hiệu lực tại mỗi mốc checkin.
-- (Application-level dùng SERIALIZABLE + SELECT FOR UPDATE để chặn cả khung ±3h.)
CREATE UNIQUE INDEX IF NOT EXISTS ux_table_checkin_active
    ON reservations (table_id, checkin)
    WHERE status IN ('CONFIRMED', 'CHECKED_IN');
