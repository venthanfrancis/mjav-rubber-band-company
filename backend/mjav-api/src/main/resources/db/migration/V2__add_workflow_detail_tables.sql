CREATE TABLE IF NOT EXISTS enquiry_product_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  enquiry_id BIGINT NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  color VARCHAR(255) NOT NULL,
  size VARCHAR(255) NOT NULL,
  quantity VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_enquiry_product_items_enquiry_id FOREIGN KEY (enquiry_id) REFERENCES enquiries (id)
);

CREATE TABLE IF NOT EXISTS quotation_line_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  quotation_id BIGINT NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  color VARCHAR(255) NOT NULL,
  size VARCHAR(255) NOT NULL,
  quantity VARCHAR(255) NOT NULL,
  unit_price DECIMAL(38,2) NOT NULL,
  line_total DECIMAL(38,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_quotation_line_items_quotation_id FOREIGN KEY (quotation_id) REFERENCES quotations (id)
);

CREATE TABLE IF NOT EXISTS order_line_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  color VARCHAR(255) NOT NULL,
  size VARCHAR(255) NOT NULL,
  quantity VARCHAR(255) NOT NULL,
  unit_price DECIMAL(38,2) NOT NULL,
  line_total DECIMAL(38,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_order_line_items_order_id FOREIGN KEY (order_id) REFERENCES customer_orders (id)
);

CREATE TABLE IF NOT EXISTS order_status_history (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  status VARCHAR(255) NOT NULL,
  note VARCHAR(500) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_order_status_history_order_id FOREIGN KEY (order_id) REFERENCES customer_orders (id)
);

CREATE TABLE IF NOT EXISTS invoice_line_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  invoice_id BIGINT NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  color VARCHAR(255) NOT NULL,
  size VARCHAR(255) NOT NULL,
  quantity VARCHAR(255) NOT NULL,
  unit_price DECIMAL(38,2) NOT NULL,
  line_total DECIMAL(38,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_invoice_line_items_invoice_id FOREIGN KEY (invoice_id) REFERENCES invoices (id)
);
