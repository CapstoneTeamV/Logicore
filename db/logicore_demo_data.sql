-- =====================================================================
-- LogiCore 3PL – Δεδομένα επίδειξης (ίδια με την DemoData.java) και
-- ένα σενάριο: παραλαβή 3 παλετών, παραγγελία 2 παλετών, φόρτωση.
-- Τρέχει μετά το logicore_db.sql (ρίζα του repository).
-- Κωδικός όλων των χρηστών: 1234 (αποθηκευμένος ως "salt:hash", όπως τον γράφει η εφαρμογή).
-- =====================================================================
USE logicore;

INSERT INTO app_user (username, full_name, password_hash, role) VALUES
 ('admin',     'Γιώργος Αδάμου',     'w5ddEpp/FQnWzGCHp+N6Qw==:CIJkqGNeWtVPRr4sg0xRS3yW1kxkNBVHPtT6+MNcXrk=', 'ADMIN'),
 ('clerk',     'Μαρία Παπαδοπούλου', 'dkDd0uKtRVicAi0V1bVsSA==:6/nmc9UVWXKYjosO0JwRUv47GLGcL4/vwSCTBJuvSfI=', 'CLERK'),
 ('warehouse', 'Νίκος Αποθηκάρης',   'T4pl2nwUF69H95Ckgg+8QA==:HQdwUtgPlMxfT98BrKkW9BCfz3malplMBqpXu80vy0w=', 'WAREHOUSE'),
 ('manager',   'Ελένη Διευθύντρια',  'gvalDMPIV0CIs7tUGABLpA==:rynTeBhuvbiZUTMgFUuimgKdjNMvqzKRnZeWo3WuKFA=', 'MANAGER');

INSERT INTO customer (customer_code, name, vat_number) VALUES
 (1001, 'Home Markt ΑΕ',      '094000001'),
 (1002, 'Electro Βορείου ΑΕ', '094000002');

INSERT INTO storage_position (code, zone) VALUES
 ('ST-001','STANDARD'),('ST-002','STANDARD'),('ST-003','STANDARD'),('ST-004','STANDARD'),('ST-005','STANDARD'),
 ('ST-006','STANDARD'),('ST-007','STANDARD'),('ST-008','STANDARD'),('ST-009','STANDARD'),('ST-010','STANDARD'),
 ('HF-001','HALF'),('HF-002','HALF'),('HF-003','HALF'),('HF-004','HALF'),('HF-005','HALF'),('HF-006','HALF'),
 ('AD-001','ADR'),('AD-002','ADR'),('AD-003','ADR'),('AD-004','ADR');

INSERT INTO truck (plate, truck_type, capacity) VALUES
 ('ΙΚΥ-1234', 'LARGE', 33),
 ('ΝΗΒ-5678', 'SMALL', 8);

-- Σενάριο (ημερομηνίες σταθερές για να βγαίνουν ίδιες παλετοημέρες)
INSERT INTO receipt (receipt_code, customer_id, status, expected_pallets, announced_at, created_by, received_at, received_by)
VALUES ('RCT-0001', 1, 'RECEIVED', 3, '2026-12-01 09:00', 2, '2026-12-01 11:00', 3);

INSERT INTO pallet (customer_id, pallet_code, pallet_type, is_adr, is_fragile, receipt_id, position_id) VALUES
 (1, 'P00001', 'STANDARD', FALSE, FALSE, 1, NULL),   -- φορτώθηκε, εκτός αποθήκης
 (1, 'P00002', 'STANDARD', FALSE, TRUE,  1, NULL),   -- φορτώθηκε, εκτός αποθήκης
 (1, 'P00003', 'HALF',     TRUE,  FALSE, 1, 17);     -- AD-001

INSERT INTO pallet_movement (customer_id, pallet_code, kind, moved_at, receipt_id, user_id) VALUES
 (1,'P00001','IN','2026-12-01 11:00',1,3),
 (1,'P00002','IN','2026-12-01 11:00',1,3),
 (1,'P00003','IN','2026-12-01 11:00',1,3);

INSERT INTO customer_order (order_code, customer_id, postal_code, address_text, on_demand_date, status, truck_id, created_by, created_at)
VALUES ('ORD-0001', 1, '54625', 'Εγνατίας 100, Θεσσαλονίκη', '2026-12-05', 'LOADED', 2, 2, '2026-12-03 10:00');

INSERT INTO order_pallet (order_id, customer_id, pallet_code) VALUES (1,1,'P00001'), (1,1,'P00002');

INSERT INTO order_status_history (order_id, from_status, to_status, changed_by, changed_at) VALUES
 (1, NULL,         'REGISTERED', 2, '2026-12-03 10:00'),
 (1, 'REGISTERED', 'IN_PROCESS', 3, '2026-12-04 08:00'),
 (1, 'IN_PROCESS', 'CHECKED',    3, '2026-12-04 09:00'),
 (1, 'CHECKED',    'LOADED',     3, '2026-12-05 07:30');

INSERT INTO pallet_movement (customer_id, pallet_code, kind, moved_at, order_id, user_id) VALUES
 (1,'P00001','OUT','2026-12-05 07:30',1,3),
 (1,'P00002','OUT','2026-12-05 07:30',1,3);
