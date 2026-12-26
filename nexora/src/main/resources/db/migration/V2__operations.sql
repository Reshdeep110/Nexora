CREATE INDEX ix_history ON customer_orders(customer_id, id DESC);
CREATE INDEX ix_items ON order_items(order_id);
CREATE INDEX ix_stock_log ON stock_movements(product_id, created_at DESC);
CREATE INDEX ix_catalog ON products(category_id, active);
CREATE UNIQUE INDEX ux_category_label ON categories(lower(trim(name)));
