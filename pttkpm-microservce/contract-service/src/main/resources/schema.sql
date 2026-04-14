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

