-- Run once after schema.sql, while the four application tables are empty.
-- These are local demo application accounts, not database accounts.

USE barbershop_demo;

START TRANSACTION;

INSERT INTO roles (id, name) VALUES
    (1, 'ADMIN'),
    (2, 'GUEST');

-- Passwords were encoded using Spring Security's BCryptPasswordEncoder.
INSERT INTO users (id, username, password, role_id) VALUES
    (1, 'demo-admin', '$2a$10$W6P6zYrStL9OfEANRnEohenLDNeyXLNE7wnkUzjY8DrY9zqBrBVHe', 1),
    (2, 'demo-guest1', '$2a$10$bzmj5WuxqVtbR7gmtzWB4e0mYPsuMlZP67CxAIKZ4ybmA5dAkhYh2', 2),
    (3, 'demo-guest2', '$2a$10$T0LsNOrrsKIme20Rphy2zeRYgUqBbcbjDls/K4uM9eDy3gfrKVOUy', 2);

-- Prices are in euros. Each appointment reserves one hour for one barber.
INSERT INTO services (id, name, description, price, active) VALUES
    (1, 'Haircut', 'A haircut and tidy finish.', 15.00, TRUE),
    (2, 'Beard trim', 'Trim and shape the beard.', 10.00, TRUE),
    (3, 'Shave', 'A clean shave.', 12.00, TRUE),
    (4, 'Haircut and beard trim', 'A haircut with a beard trim.', 25.00, TRUE),
    (5, 'Hair styling', 'Style the hair for an occasion.', 18.00, TRUE);

-- Keep initial bookings in the future when importing on another machine later.
-- These dates become ordinary saved values; restarting MariaDB does not move them.
SET @seed_day = DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY);

INSERT INTO appointments (id, service_id, user_id, appointment_date_time, notes) VALUES
    (1, 1, 2, TIMESTAMP(@seed_day, '10:00:00'), 'Short on the sides.'),
    (2, 2, 3, TIMESTAMP(@seed_day, '11:00:00'), 'Keep the beard medium length.'),
    (3, 3, 2, TIMESTAMP(@seed_day, '12:00:00'), NULL),
    (4, 4, 3, TIMESTAMP(DATE_ADD(@seed_day, INTERVAL 1 DAY), '10:00:00'), 'A tidy haircut and beard.'),
    (5, 5, 2, TIMESTAMP(DATE_ADD(@seed_day, INTERVAL 1 DAY), '11:00:00'), 'Styling for an event.');

COMMIT;
