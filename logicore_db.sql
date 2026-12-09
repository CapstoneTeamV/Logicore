-- =====================================================================
-- LogiCore 3PL – Σχεσιακό σχήμα (v2, 09/12/2026) – logicore_db.sql
-- Αντιστοιχεί 1 προς 1 στις κλάσεις του πακέτου com.logicore.model
-- (ενοποιημένη έκδοση, PR 10). MySQL 8.0.16+ (ο JDBC driver του pom.xml).
-- Βάση: Τελικές Αποφάσεις 22/11/2026 (Τ#, Ε#) και σχήμα v1 της 26/11/2026.
-- Αλλαγές από το v1: customer_code αριθμός από 1001, ενεργή/ανενεργή θέση,
-- receipt_id στις κινήσεις, νέος πίνακας order_status_history.
-- Τα enums της Java αποθηκεύονται με το όνομά τους (π.χ. 'STANDARD').
-- =====================================================================

CREATE DATABASE IF NOT EXISTS logicore DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE logicore;

-- Χρήστης – class User (enum User.Role), Τ23
CREATE TABLE app_user (
    user_id        INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)   NOT NULL UNIQUE,
    full_name      VARCHAR(100)  NOT NULL,
    password_hash  VARCHAR(255)  NOT NULL,                 -- "salt:hash" (SHA-256, Base64)
    role           VARCHAR(10)   NOT NULL,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_user_role CHECK (role IN ('CLERK','WAREHOUSE','ADMIN','MANAGER'))
) ENGINE=InnoDB;

-- Πελάτης – class Customer
CREATE TABLE customer (
    customer_id    INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    customer_code  INT           NOT NULL UNIQUE,          -- αριθμός, από 1001
    name           VARCHAR(150)  NOT NULL,
    vat_number     CHAR(9)       NOT NULL UNIQUE,          -- String στη Java για τα αρχικά 0
    contact_phone  VARCHAR(20),
    contact_email  VARCHAR(100),
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_customer_code CHECK (customer_code >= 1001),
    CONSTRAINT ck_customer_vat  CHECK (vat_number REGEXP '^[0-9]{9}$')
) ENGINE=InnoDB;

-- Θέση αποθήκευσης – class StoragePosition (enum Zone), Τ12, Τ13, Ε1
CREATE TABLE storage_position (
    position_id    INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(20)   NOT NULL UNIQUE,          -- π.χ. ST-001
    zone           VARCHAR(8)    NOT NULL,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_position_zone CHECK (zone IN ('STANDARD','HALF','ADR'))
) ENGINE=InnoDB;

-- Φορτηγό – class Truck (enum TruckType), Τ19
CREATE TABLE truck (
    truck_id       INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    plate          VARCHAR(15)   NOT NULL UNIQUE,
    truck_type     VARCHAR(5)    NOT NULL,
    capacity       DECIMAL(4,1)  NOT NULL,                 -- θέσεις σε ισοδύναμα standard
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT ck_truck_type     CHECK (truck_type IN ('SMALL','LARGE')),
    CONSTRAINT ck_truck_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;

-- Παραλαβή – class Receipt (enum ReceiptStatus), Τ18
CREATE TABLE receipt (
    receipt_id       INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    receipt_code     VARCHAR(20)  NOT NULL UNIQUE,         -- π.χ. RCT-0001
    customer_id      INT          NOT NULL,
    status           VARCHAR(10)  NOT NULL DEFAULT 'ANNOUNCED',
    expected_pallets INT          NOT NULL,
    announced_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by       INT          NOT NULL,
    received_at      DATETIME,
    received_by      INT,
    CONSTRAINT fk_receipt_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT fk_receipt_creator  FOREIGN KEY (created_by)  REFERENCES app_user(user_id),
    CONSTRAINT fk_receipt_receiver FOREIGN KEY (received_by) REFERENCES app_user(user_id),
    CONSTRAINT ck_receipt_status   CHECK (status IN ('ANNOUNCED','RECEIVED','CANCELLED')),
    CONSTRAINT ck_receipt_expected CHECK (expected_pallets > 0),
    CONSTRAINT ck_receipt_received CHECK ((status = 'RECEIVED') = (received_at IS NOT NULL AND received_by IS NOT NULL))
) ENGINE=InnoDB;

-- Παλέτα – class Pallet (enum PalletType), Τ7, Τ8, Τ10, Τ11, Τ14
CREATE TABLE pallet (
    customer_id    INT           NOT NULL,
    pallet_code    VARCHAR(30)   NOT NULL,                 -- εσωτερικός κωδικός, π.χ. P00001
    pallet_type    VARCHAR(8)    NOT NULL,
    is_adr         BOOLEAN       NOT NULL DEFAULT FALSE,
    is_fragile     BOOLEAN       NOT NULL DEFAULT FALSE,
    receipt_id     INT           NOT NULL,
    position_id    INT           UNIQUE,                   -- NULL = εκτός αποθήκης, μία παλέτα ανά θέση
    PRIMARY KEY (customer_id, pallet_code),                -- κλειδί πελάτης + κωδικός
    CONSTRAINT fk_pallet_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT fk_pallet_receipt  FOREIGN KEY (receipt_id)  REFERENCES receipt(receipt_id),
    CONSTRAINT fk_pallet_position FOREIGN KEY (position_id) REFERENCES storage_position(position_id),
    CONSTRAINT ck_pallet_type CHECK (pallet_type IN ('STANDARD','HALF'))
) ENGINE=InnoDB;

-- Παραγγελία – class CustomerOrder (enum OrderStatus), Τ15, Τ16, Τ20
CREATE TABLE customer_order (
    order_id       INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_code     VARCHAR(20)   NOT NULL UNIQUE,          -- π.χ. ORD-0001
    customer_id    INT           NOT NULL,
    postal_code    CHAR(5)       NOT NULL,
    address_text   VARCHAR(200)  NOT NULL,
    on_demand_date DATE          NOT NULL,
    status         VARCHAR(15)   NOT NULL DEFAULT 'REGISTERED',
    truck_id       INT,                                    -- NULL μέχρι την ανάθεση
    created_by     INT           NOT NULL,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_order_customer (order_id, customer_id),  -- για το σύνθετο FK της order_pallet
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT fk_order_truck    FOREIGN KEY (truck_id)    REFERENCES truck(truck_id),
    CONSTRAINT fk_order_creator  FOREIGN KEY (created_by)  REFERENCES app_user(user_id),
    CONSTRAINT ck_order_postal   CHECK (postal_code REGEXP '^[0-9]{5}$'),
    CONSTRAINT ck_order_status   CHECK (status IN ('REGISTERED','IN_PROCESS','CHECKED','LOADED',
                                                   'IN_TRANSIT','DELIVERED','NOT_DELIVERED','CANCELLED')),
    CONSTRAINT ck_order_truck    CHECK (status IN ('REGISTERED','IN_PROCESS','CHECKED','CANCELLED') OR truck_id IS NOT NULL)
) ENGINE=InnoDB;

-- Παλέτες παραγγελίας – λίστα CustomerOrder.pallets (M:N), Τ11, Τ17
-- Το σύνθετο FK εξασφαλίζει ότι η παλέτα ανήκει στον πελάτη της παραγγελίας.
CREATE TABLE order_pallet (
    order_id       INT           NOT NULL,
    customer_id    INT           NOT NULL,
    pallet_code    VARCHAR(30)   NOT NULL,
    PRIMARY KEY (order_id, customer_id, pallet_code),
    CONSTRAINT fk_op_order  FOREIGN KEY (order_id, customer_id)    REFERENCES customer_order(order_id, customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_op_pallet FOREIGN KEY (customer_id, pallet_code) REFERENCES pallet(customer_id, pallet_code)
) ENGINE=InnoDB;

-- Ιστορικό κατάστασης – class OrderStatusHistory (λίστα CustomerOrder.history)
CREATE TABLE order_status_history (
    history_id     INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    order_id       INT           NOT NULL,
    from_status    VARCHAR(15),                            -- NULL στην καταχώριση
    to_status      VARCHAR(15)   NOT NULL,
    changed_by     INT           NOT NULL,
    changed_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hist_order FOREIGN KEY (order_id)   REFERENCES customer_order(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_hist_user  FOREIGN KEY (changed_by) REFERENCES app_user(user_id)
) ENGINE=InnoDB;

-- Κίνηση παλέτας – class PalletMovement (enum MovementKind), Τ24
CREATE TABLE pallet_movement (
    movement_id    INT           NOT NULL AUTO_INCREMENT PRIMARY KEY,
    customer_id    INT           NOT NULL,
    pallet_code    VARCHAR(30)   NOT NULL,
    kind           VARCHAR(6)    NOT NULL,
    moved_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    receipt_id     INT,                                    -- για IN
    order_id       INT,                                    -- για OUT και RETURN
    user_id        INT           NOT NULL,
    CONSTRAINT fk_mov_pallet  FOREIGN KEY (customer_id, pallet_code) REFERENCES pallet(customer_id, pallet_code),
    CONSTRAINT fk_mov_receipt FOREIGN KEY (receipt_id) REFERENCES receipt(receipt_id),
    CONSTRAINT fk_mov_order   FOREIGN KEY (order_id)   REFERENCES customer_order(order_id),
    CONSTRAINT fk_mov_user    FOREIGN KEY (user_id)    REFERENCES app_user(user_id),
    CONSTRAINT ck_mov_kind    CHECK (kind IN ('IN','OUT','RETURN')),
    CONSTRAINT ck_mov_link    CHECK ((kind = 'IN' AND receipt_id IS NOT NULL AND order_id IS NULL)
                                  OR (kind <> 'IN' AND order_id IS NOT NULL AND receipt_id IS NULL)),
    INDEX ix_mov_pallet_time (customer_id, pallet_code, moved_at)
) ENGINE=InnoDB;

-- Παλετοημέρες ανά πελάτη, μήνα και τύπο (Τ25, Τ26, Τ27). Δεν αποθηκεύονται,
-- υπολογίζονται από τις κινήσεις όπως η PalletDayCalculator: κάθε ημέρα από
-- IN/RETURN ως OUT μετράει μία φορά, και ως σήμερα αν η παλέτα είναι ακόμη μέσα.
CREATE VIEW v_pallet_days AS
WITH RECURSIVE
ordered AS (
    SELECT customer_id, pallet_code, kind, moved_at,
           LEAD(kind)     OVER w AS next_kind,
           LEAD(moved_at) OVER w AS next_at
    FROM pallet_movement
    WINDOW w AS (PARTITION BY customer_id, pallet_code ORDER BY moved_at, movement_id)
),
intervals AS (
    SELECT customer_id, pallet_code, DATE(moved_at) AS d_from,
           CASE WHEN next_kind = 'OUT' THEN DATE(next_at) ELSE CURRENT_DATE END AS d_to
    FROM ordered
    WHERE kind IN ('IN','RETURN')
),
days AS (
    SELECT customer_id, pallet_code, d_from AS day, d_to FROM intervals
    UNION ALL
    SELECT customer_id, pallet_code, day + INTERVAL 1 DAY, d_to FROM days WHERE day < d_to
)
SELECT d.customer_id,
       DATE_FORMAT(d.day, '%Y-%m') AS month,
       p.pallet_type,
       COUNT(DISTINCT d.pallet_code, d.day) AS pallet_days
FROM days d
JOIN pallet p ON p.customer_id = d.customer_id AND p.pallet_code = d.pallet_code
GROUP BY d.customer_id, DATE_FORMAT(d.day, '%Y-%m'), p.pallet_type;
