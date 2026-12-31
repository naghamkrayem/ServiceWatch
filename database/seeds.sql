INSERT INTO applications (service_id, name, host, health_port)
VALUES ('sales', 'Sales Demo', 'localhost', 9001),
       ('stock', 'Stock Demo', 'localhost', 9002);

INSERT INTO logs (service_id, event_timestamp, severity, message) VALUES
('sales', '2026-11-01 10:00:00', 'INFO',  'Sale completed'),
('sales', '2026-11-01 10:05:00', 'WARN',  'Payment slow'),
('stock', '2026-11-01 10:06:00', 'ERROR', 'Stock update failed'),
('stock', '2026-11-01 10:07:00', 'INFO',  'Stock refreshed');