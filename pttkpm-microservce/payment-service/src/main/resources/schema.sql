CREATE TABLE IF NOT EXISTS payment_service_invoice (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS payment_service_monthly_invoice (
    id INT AUTO_INCREMENT PRIMARY KEY,
    contract_id INT NOT NULL,
    year_month VARCHAR(7) NOT NULL,
    amount BIGINT NOT NULL,
    paid_amount BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_monthly_invoice_contract_month (contract_id, year_month),
    KEY idx_monthly_invoice_contract (contract_id)
);

CREATE TABLE IF NOT EXISTS payment_service_payment (
    id INT AUTO_INCREMENT PRIMARY KEY,
    monthly_invoice_id INT NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    provider VARCHAR(50) NOT NULL,
    provider_transaction_code VARCHAR(100),
    redirect_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_payment_invoice (monthly_invoice_id)
);

CREATE TABLE IF NOT EXISTS payment_service_payment_transaction (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payment_id INT NOT NULL,
    provider VARCHAR(50) NOT NULL,
    request_data TEXT,
    response_data TEXT,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_payment_tx_payment (payment_id)
);

