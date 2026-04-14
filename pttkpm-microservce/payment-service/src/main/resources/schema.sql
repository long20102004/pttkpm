CREATE TABLE IF NOT EXISTS payment_service_invoice (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL
);

