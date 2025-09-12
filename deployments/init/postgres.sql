-- Create the database for the order service
CREATE DATABASE saga_order_db;
GRANT ALL PRIVILEGES ON DATABASE saga_order_db TO postgres;

-- Create the database for the payment service
CREATE DATABASE saga_payment_db;
GRANT ALL PRIVILEGES ON DATABASE saga_payment_db TO postgres;

-- Create the database for the inventory service
CREATE DATABASE saga_inventory_db;
GRANT ALL PRIVILEGES ON DATABASE saga_inventory_db TO postgres;