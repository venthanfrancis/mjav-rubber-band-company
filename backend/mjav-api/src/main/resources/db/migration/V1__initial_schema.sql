CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  full_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  password VARCHAR(255) NOT NULL,
  role VARCHAR(255) NOT NULL,
  active BOOLEAN NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE customers (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  company_name VARCHAR(255) NOT NULL,
  company_type VARCHAR(255) NOT NULL,
  phone VARCHAR(255),
  address_line1 VARCHAR(255),
  address_line2 VARCHAR(255),
  city VARCHAR(255),
  province VARCHAR(255),
  postal_code VARCHAR(255),
  country VARCHAR(255),
  active BOOLEAN NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_customers_user_id UNIQUE (user_id),
  CONSTRAINT fk_customers_user_id FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE products (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_name VARCHAR(255) NOT NULL,
  slug VARCHAR(255) NOT NULL,
  description VARCHAR(1000) NOT NULL,
  available_colors VARCHAR(255),
  available_sizes VARCHAR(255),
  best_for VARCHAR(255),
  image_url VARCHAR(255),
  active BOOLEAN NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_products_slug UNIQUE (slug)
);

CREATE TABLE enquiries (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT,
  full_name VARCHAR(255) NOT NULL,
  company_name VARCHAR(255) NOT NULL,
  email_address VARCHAR(255) NOT NULL,
  phone_number VARCHAR(255) NOT NULL,
  company_type VARCHAR(255) NOT NULL,
  products_required VARCHAR(2000) NOT NULL,
  message VARCHAR(2000),
  status VARCHAR(255) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE enquiry_product_items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  enquiry_id BIGINT NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  color VARCHAR(255) NOT NULL,
  size VARCHAR(255) NOT NULL,
  quantity VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_enquiry_product_items_enquiry_id FOREIGN KEY (enquiry_id) REFERENCES enquiries (id)
);

CREATE TABLE quotations (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT,
  enquiry_id BIGINT,
  quotation_number VARCHAR(255) NOT NULL,
  products_quoted VARCHAR(2000) NOT NULL,
  total_amount DECIMAL(38,2) NOT NULL,
  currency VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  notes VARCHAR(2000),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE quotation_line_items (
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

CREATE TABLE customer_orders (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT,
  quotation_id BIGINT,
  order_number VARCHAR(255) NOT NULL,
  products_ordered VARCHAR(2000) NOT NULL,
  total_amount DECIMAL(38,2) NOT NULL,
  currency VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  delivery_notes VARCHAR(2000),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE order_line_items (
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

CREATE TABLE order_status_history (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  status VARCHAR(255) NOT NULL,
  note VARCHAR(500) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_order_status_history_order_id FOREIGN KEY (order_id) REFERENCES customer_orders (id)
);

CREATE TABLE invoices (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT,
  order_id BIGINT,
  invoice_number VARCHAR(255) NOT NULL,
  total_amount DECIMAL(38,2) NOT NULL,
  currency VARCHAR(255) NOT NULL,
  status VARCHAR(255) NOT NULL,
  invoice_date DATE NOT NULL,
  due_date DATE NOT NULL,
  notes VARCHAR(2000),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id)
);

CREATE TABLE invoice_line_items (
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

CREATE TABLE support_messages (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT,
  subject VARCHAR(255) NOT NULL,
  message VARCHAR(3000) NOT NULL,
  status VARCHAR(255) NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id)
);
