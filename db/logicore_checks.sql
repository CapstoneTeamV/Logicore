-- Έλεγχοι κανόνων: κάθε εντολή πρέπει να ΑΠΟΡΡΙΦΘΕΙ από τη βάση.
USE logicore;
-- 1. ΑΦΜ με γράμματα
INSERT INTO customer (customer_code, name, vat_number) VALUES (1003, 'Λάθος', '12345678X');
-- 2. Παλέτα σε θέση που έχει ήδη παλέτα
INSERT INTO pallet VALUES (2, 'P00001', 'STANDARD', FALSE, FALSE, 1, 17);
-- 3. Παλέτα άλλου πελάτη σε παραγγελία του πελάτη 1
INSERT INTO pallet VALUES (2, 'P00009', 'STANDARD', FALSE, FALSE, 1, NULL);
INSERT INTO order_pallet VALUES (1, 2, 'P00009');
-- 4. Φορτωμένη παραγγελία χωρίς φορτηγό
INSERT INTO customer_order (order_code, customer_id, postal_code, address_text, on_demand_date, status, created_by)
VALUES ('ORD-0099', 1, '54625', 'Χ', '2026-12-10', 'LOADED', 2);
-- 5. Κίνηση εξόδου χωρίς παραγγελία
INSERT INTO pallet_movement (customer_id, pallet_code, kind, user_id) VALUES (1, 'P00003', 'OUT', 3);
-- 6. ΤΚ με 4 ψηφία
INSERT INTO customer_order (order_code, customer_id, postal_code, address_text, on_demand_date, created_by)
VALUES ('ORD-0098', 1, '5462', 'Χ', '2026-12-10', 2);
