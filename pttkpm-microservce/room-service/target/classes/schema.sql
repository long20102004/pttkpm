CREATE TABLE IF NOT EXISTS room_service_room (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    current_customer_id INT,
    contract_id INT
);

