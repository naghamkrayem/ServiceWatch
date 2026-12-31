-- Unregistered app: foreign key should reject it
INSERT INTO logs (service_id, event_timestamp, severity, message)
VALUES ('unknown', '2026-11-01 10:00:00', 'INFO', 'test');

-- Invalid severity: ENUM should reject it
INSERT INTO logs (service_id, event_timestamp, severity, message)
VALUES ('sales', '2026-11-01 10:00:00', 'CRITICAL', 'test');

-- Port out of range: CHECK should reject it
INSERT INTO applications (service_id, name, host, health_port)
VALUES ('bad', 'Bad', 'localhost', 99999);

-- Combined filter: app + severity + text
SELECT * FROM logs
WHERE service_id = 'sales' AND severity = 'INFO' AND message LIKE '%sale%';

-- Summary counts for the same app
SELECT severity, COUNT(*) AS total
FROM logs
WHERE service_id = 'sales'
GROUP BY severity;

SELECT * FROM logs WHERE service_id = 'sales' AND severity = 'INFO' AND message LIKE '%sale%';

SELECT @@sql_mode;
SELECT VERSION();


USE servicewatch;
/*Tested persistence by restarting Workbench and confirming the data was still there.*/
SELECT COUNT(*) FROM logs;