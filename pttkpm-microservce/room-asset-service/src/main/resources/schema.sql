CREATE TABLE IF NOT EXISTS room_asset_service_asset (
    id INT AUTO_INCREMENT PRIMARY KEY,
    room_id INT NOT NULL,
    name VARCHAR(200) NOT NULL,
    category VARCHAR(30) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    asset_condition VARCHAR(30) NOT NULL,
    notes VARCHAR(500)
);
