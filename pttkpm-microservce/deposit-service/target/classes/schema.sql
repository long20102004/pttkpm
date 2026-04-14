CREATE TABLE IF NOT EXISTS deposit_service_deposit (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    payment_method VARCHAR(20)
);

