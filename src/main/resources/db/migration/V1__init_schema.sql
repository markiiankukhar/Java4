CREATE TABLE clients (
                         id VARCHAR(255) PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         phone VARCHAR(255) NOT NULL
);

CREATE TABLE mechanics (
                           id VARCHAR(255) PRIMARY KEY,
                           name VARCHAR(255) NOT NULL,
                           specialization VARCHAR(255) NOT NULL,
                           busy BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE cars (
                      vin VARCHAR(255) PRIMARY KEY,
                      brand VARCHAR(255) NOT NULL,
                      model VARCHAR(255) NOT NULL,
                      production_year INT NOT NULL,
                      client_id VARCHAR(255) NOT NULL,
                      CONSTRAINT fk_car_client FOREIGN KEY (client_id) REFERENCES clients(id)
);

CREATE TABLE repair_orders (
                               id VARCHAR(255) PRIMARY KEY,
                               status VARCHAR(50) NOT NULL,
                               car_vin VARCHAR(255) NOT NULL,
                               mechanic_id VARCHAR(255),
                               commercial_price DECIMAL(10, 2),
                               completed_at TIMESTAMP,
                               CONSTRAINT fk_order_car FOREIGN KEY (car_vin) REFERENCES cars(vin),
                               CONSTRAINT fk_order_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics(id)
);

CREATE TABLE work_items (
                            id BIGSERIAL PRIMARY KEY,
                            description VARCHAR(255) NOT NULL,
                            parts_cost DECIMAL(10, 2) NOT NULL,
                            labor_cost DECIMAL(10, 2) NOT NULL,
                            completed BOOLEAN NOT NULL DEFAULT FALSE,
                            repair_order_id VARCHAR(255),
                            CONSTRAINT fk_work_order FOREIGN KEY (repair_order_id) REFERENCES repair_orders(id)
);