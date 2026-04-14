

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_customer;
USE pttkpm_microservices_customer;

CREATE TABLE IF NOT EXISTS customer_service_customer (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(200) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_customer_phone (phone)
);

TRUNCATE TABLE customer_service_customer;

INSERT INTO customer_service_customer (id, full_name, phone) VALUES
  (1,  'Nguyễn Văn A', '0900000001'),
  (2,  'Trần Thị B',   '0900000002'),
  (3,  'Lê Văn C',     '0900000003'),
  (4,  'Phạm Thị D',   '0900000004'),
  (5,  'Hoàng Văn E',  '0900000005'),
  (6,  'Võ Thị F',     '0900000006'),
  (7,  'Đặng Văn G',   '0900000007'),
  (8,  'Bùi Thị H',    '0900000008'),
  (9,  'Đỗ Văn I',     '0900000009'),
  (10, 'Ngô Thị K',    '0900000010'),

  (11, 'Khách L1',     '0900000011'),
  (12, 'Khách L2',     '0900000012'),
  (13, 'Khách L3',     '0900000013'),
  (14, 'Khách L4',     '0900000014'),
  (15, 'Khách L5',     '0900000015'),
  (16, 'Khách L6',     '0900000016'),
  (17, 'Khách L7',     '0900000017'),
  (18, 'Khách L8',     '0900000018'),
  (19, 'Khách L9',     '0900000019'),
  (20, 'Khách L10',    '0900000020'),

  (21, 'Khách B1',     '0900000021'),
  (22, 'Khách B2',     '0900000022'),
  (23, 'Khách B3',     '0900000023'),
  (24, 'Khách B4',     '0900000024'),
  (25, 'Khách B5',     '0900000025'),
  (26, 'Khách B6',     '0900000026'),
  (27, 'Khách B7',     '0900000027'),
  (28, 'Khách B8',     '0900000028'),
  (29, 'Khách B9',     '0900000029'),
  (30, 'Khách B10',    '0900000030');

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

INSERT INTO room_service_room (id, room_number, status, current_customer_id, contract_id) VALUES
  (1,  '101', 'OCCUPIED', 1, 1),
  (2,  '102', 'OCCUPIED', 2, 2),
  (3,  '103', 'OCCUPIED', 3, 3),
  (4,  '104', 'OCCUPIED', 4, 4),
  (5,  '105', 'OCCUPIED', 5, 5),
  (6,  '106', 'OCCUPIED', 6, 6),
  (7,  '107', 'OCCUPIED', 7, 7),
  (8,  '108', 'AVAILABLE', NULL, NULL),
  (9,  '109', 'AVAILABLE', NULL, NULL),
  (10, '110', 'AVAILABLE', NULL, NULL),

  (11, '111', 'AVAILABLE', NULL, NULL),
  (12, '112', 'AVAILABLE', NULL, NULL),
  (13, '113', 'AVAILABLE', NULL, NULL),
  (14, '114', 'AVAILABLE', NULL, NULL),
  (15, '115', 'AVAILABLE', NULL, NULL),
  (16, '116', 'AVAILABLE', NULL, NULL),
  (17, '117', 'AVAILABLE', NULL, NULL),
  (18, '118', 'AVAILABLE', NULL, NULL),
  (19, '119', 'AVAILABLE', NULL, NULL),
  (20, '120', 'AVAILABLE', NULL, NULL);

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
  (1,  1,  1,  '2026-04-25', 1000000, 5000000, 'CHECKED_IN', 1, 1),
  (2,  2,  2,  '2026-04-26', 1200000, 5200000, 'CHECKED_IN', 2, 2),
  (3,  3,  3,  '2026-04-27', 900000,  4800000, 'CHECKED_IN', 3, 3),
  (4,  4,  4,  '2026-04-28', 1500000, 5600000, 'CHECKED_IN', 4, 4),
  (5,  5,  5,  '2026-04-29', 800000,  4500000, 'CHECKED_IN', 5, 5),
  (6,  6,  6,  '2026-04-30', 1100000, 5100000, 'CHECKED_IN', 6, 6),
  (7,  7,  7,  '2026-05-01', 700000,  4200000, 'CHECKED_IN', 7, 7),
  (8,  8,  8,  '2026-05-05', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (9,  9,  9,  '2026-05-06', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (10, 10, 10, '2026-05-07', 1000000, 5000000, 'CONFIRMED', NULL, NULL),

  (11, 21, 11, '2026-05-10', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (12, 22, 12, '2026-05-11', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (13, 23, 13, '2026-05-12', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (14, 24, 14, '2026-05-13', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (15, 25, 15, '2026-05-14', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (16, 26, 16, '2026-05-15', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (17, 27, 17, '2026-05-16', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (18, 28, 18, '2026-05-17', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (19, 29, 19, '2026-05-18', 1000000, 5000000, 'CONFIRMED', NULL, NULL),
  (20, 30, 20, '2026-05-19', 1000000, 5000000, 'CONFIRMED', NULL, NULL);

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
  (1, 1, 1, 1, '2026-03-25', '2026-04-25', 1000000, 5000000),
  (2, 2, 2, 2, '2026-03-26', '2026-04-26', 1200000, 5200000),
  (3, 3, 3, 3, '2026-03-27', '2026-04-27', 900000,  4800000),
  (4, 4, 4, 4, '2026-03-28', '2026-04-28', 1500000, 5600000),
  (5, 5, 5, 5, '2026-03-29', '2026-04-29', 800000,  4500000),
  (6, 6, 6, 6, '2026-03-30', '2026-04-30', 1100000, 5100000),
  (7, 7, 7, 7, '2026-03-31', '2026-05-01', 700000,  4200000);

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_deposit;
USE pttkpm_microservices_deposit;

CREATE TABLE IF NOT EXISTS deposit_service_deposit (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    payment_method VARCHAR(20)
);

TRUNCATE TABLE deposit_service_deposit;

INSERT INTO deposit_service_deposit (id, contract_id, amount, status, payment_method) VALUES
  (1, 1, 1000000, 'PAID',    'OFFLINE'),
  (2, 2, 1200000, 'PAID',    'ONLINE'),
  (3, 3, 900000,  'PENDING', NULL),
  (4, 4, 1500000, 'PENDING', NULL),
  (5, 5, 800000,  'PAID',    'OFFLINE'),
  (6, 6, 1100000, 'PENDING', NULL),
  (7, 7, 700000,  'PAID',    'ONLINE'),
  (8, 7, 0,        'RELEASED', 'OFFLINE');

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_payment;
USE pttkpm_microservices_payment;

CREATE TABLE IF NOT EXISTS payment_service_invoice (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL
);

TRUNCATE TABLE payment_service_invoice;

INSERT INTO payment_service_invoice (id, contract_id, amount, status) VALUES
  (1, 1, 5000000, 'PAID'),
  (2, 2, 5200000, 'PAID'),
  (3, 3, 4800000, 'UNPAID'),
  (4, 4, 5600000, 'PAID'),
  (5, 5, 4500000, 'UNPAID'),
  (6, 6, 5100000, 'PAID'),
  (7, 7, 4200000, 'PAID'),
  (8, 7,   0,     'PAID');

CREATE DATABASE IF NOT EXISTS pttkpm_microservices_room_asset;
USE pttkpm_microservices_room_asset;

CREATE TABLE IF NOT EXISTS room_asset_service_asset (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_id INT NOT NULL,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(30) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    asset_condition VARCHAR(30) NOT NULL,
    notes VARCHAR(500)
);

TRUNCATE TABLE room_asset_service_asset;

INSERT INTO room_asset_service_asset (id, room_id, name, category, quantity, asset_condition, notes) VALUES
  (1,  1, 'Giường đôi',    'FURNITURE',   1, 'GOOD',         NULL),
  (2,  1, 'Điều hòa',      'ELECTRONICS', 1, 'GOOD',         NULL),
  (3,  2, 'Tủ quần áo',    'FURNITURE',   1, 'GOOD',         NULL),
  (4,  2, 'TV',            'ELECTRONICS', 1, 'NEEDS_REPAIR', 'Loa rè'),
  (5,  3, 'Bàn làm việc',  'FURNITURE',   1, 'GOOD',         NULL),
  (6,  3, 'Tủ lạnh nhỏ',   'ELECTRONICS', 1, 'DAMAGED',      'Không lạnh'),
  (7,  4, 'Ghế',           'FURNITURE',   2, 'GOOD',         NULL),
  (8,  4, 'Đèn ngủ',       'ELECTRONICS', 2, 'GOOD',         NULL),
  (9,  5, 'Két sắt',       'OTHER',       1, 'GOOD',         NULL),
  (10, 5, 'Máy sấy tóc',   'ELECTRONICS', 1, 'GOOD',         NULL);


