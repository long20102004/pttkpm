

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_booking;
USE pttkpm_microservices_booking;
CREATE TABLE IF NOT EXISTS booking_service_booking (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    room_id INT NOT NULL,
    check_out_date DATE NOT NULL,
    deposit_amount BIGINT NOT NULL,
    rent_price BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    contract_id INT,
    invoice_id INT
);
TRUNCATE TABLE booking_service_booking;
INSERT INTO booking_service_booking
    (id, customer_id, room_id, check_out_date, deposit_amount, rent_price, status, contract_id, invoice_id)
VALUES
    (1, 1, 1, '2026-04-01', 1000000, 5000000, 'CHECKED_IN', 1, 1);

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_room;
USE pttkpm_microservices_room;
CREATE TABLE IF NOT EXISTS room_service_room (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    current_customer_id INT,
    contract_id INT
);
TRUNCATE TABLE room_service_room;
INSERT INTO room_service_room
    (id, room_number, status, current_customer_id, contract_id)
VALUES
    (1, '101', 'OCCUPIED', 1, 1);

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_contract;
USE pttkpm_microservices_contract;
CREATE TABLE IF NOT EXISTS contract_service_contract (
    id INT AUTO_INCREMENT PRIMARY KEY,
    booking_id INT NOT NULL,
    customer_id INT NOT NULL,
    room_id INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    deposit_amount BIGINT NOT NULL,
    total_amount BIGINT NOT NULL
);
TRUNCATE TABLE contract_service_contract;
INSERT INTO contract_service_contract
    (id, booking_id, customer_id, room_id, start_date, end_date, deposit_amount, total_amount)
VALUES
    (1, 1, 1, 1, '2026-03-25', '2026-04-01', 1000000, 5000000);

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_deposit;
USE pttkpm_microservices_deposit;
CREATE TABLE IF NOT EXISTS deposit_service_deposit (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL
);
TRUNCATE TABLE deposit_service_deposit;
INSERT INTO deposit_service_deposit
    (id, contract_id, amount, status)
VALUES
    (1, 1, 1000000, 'PAID');

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_payment;
USE pttkpm_microservices_payment;
CREATE TABLE IF NOT EXISTS payment_service_invoice (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL
);
TRUNCATE TABLE payment_service_invoice;
INSERT INTO payment_service_invoice
    (id, contract_id, amount, status)
VALUES
    (1, 1, 5000000, 'PAID');


