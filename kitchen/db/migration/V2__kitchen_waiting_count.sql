-- Kitchen service: thêm cột waiting_count để kiểm tra hoàn thành đơn O(1).
-- Hibernate ddl-auto=update đã tự thêm cột ở môi trường dev.

ALTER TABLE food_orders
    ADD COLUMN IF NOT EXISTS waiting_count INTEGER NOT NULL DEFAULT 0;

UPDATE food_orders o
SET waiting_count = (
    SELECT COUNT(*)
    FROM food_order_details d
    WHERE d.food_order_id = o.id
      AND d.status = 'WAITING'
);
