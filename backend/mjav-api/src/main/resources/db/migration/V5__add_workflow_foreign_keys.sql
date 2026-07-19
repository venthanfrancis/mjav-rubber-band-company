ALTER TABLE enquiries
  ADD CONSTRAINT fk_enquiries_customer_id
  FOREIGN KEY (customer_id) REFERENCES customers (id);

ALTER TABLE quotations
  ADD CONSTRAINT fk_quotations_customer_id
  FOREIGN KEY (customer_id) REFERENCES customers (id),
  ADD CONSTRAINT fk_quotations_enquiry_id
  FOREIGN KEY (enquiry_id) REFERENCES enquiries (id);

ALTER TABLE customer_orders
  ADD CONSTRAINT fk_customer_orders_customer_id
  FOREIGN KEY (customer_id) REFERENCES customers (id),
  ADD CONSTRAINT fk_customer_orders_quotation_id
  FOREIGN KEY (quotation_id) REFERENCES quotations (id);

ALTER TABLE invoices
  ADD CONSTRAINT fk_invoices_customer_id
  FOREIGN KEY (customer_id) REFERENCES customers (id),
  ADD CONSTRAINT fk_invoices_order_id
  FOREIGN KEY (order_id) REFERENCES customer_orders (id);

ALTER TABLE support_messages
  ADD CONSTRAINT fk_support_messages_customer_id
  FOREIGN KEY (customer_id) REFERENCES customers (id);
