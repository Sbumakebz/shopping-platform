CREATE TABLE orders (
  id UUID PRIMARY KEY,
  user_id TEXT,
  status VARCHAR(30)
);

CREATE TABLE order_items (
  id BIGSERIAL PRIMARY KEY,
  order_id UUID REFERENCES orders(id),
  product_id TEXT,
  name TEXT,
  quantity INT,
  price NUMERIC(12,2)
);