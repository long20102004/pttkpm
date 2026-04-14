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

