SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema logicore
-- -----------------------------------------------------
DROP SCHEMA IF EXISTS `logicore`;
CREATE SCHEMA IF NOT EXISTS `logicore` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci ;
USE `logicore` ;

-- -----------------------------------------------------
-- 1. Table `logicore`.`l_employees` (STATIC Master Data)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_employees` (
  `emp_id` INT NOT NULL AUTO_INCREMENT,
  `emp_code` VARCHAR(20) NOT NULL,
  `emp_name` VARCHAR(60) NULL DEFAULT NULL,
  PRIMARY KEY (`emp_id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 2. Table `logicore`.`l_depositors` (STATIC Master Data)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_depositors` (
  `dpt_id` INT NOT NULL AUTO_INCREMENT,
  `dpt_code` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`dpt_id`),
  UNIQUE INDEX `dpt_code_UNIQUE` (`dpt_code` DESC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 3. Table `logicore`.`l_location` (STATIC Master Data)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_location` (
  `loc_id` INT NOT NULL AUTO_INCREMENT,
  `loc_code` VARCHAR(45) NOT NULL,
  `loc_unit_type` VARCHAR(3) NOT NULL,
  `loc_type` VARCHAR(4) NULL DEFAULT NULL,
  `L_Led` INT NULL DEFAULT NULL,
  PRIMARY KEY (`loc_id`),
  UNIQUE INDEX `loc_code_UNIQUE` (`loc_code` DESC) VISIBLE,
  CONSTRAINT `chk_loc_packtype` CHECK (`loc_unit_type` IN ('EUR', 'QU')),
  CONSTRAINT `chk_loc_type` CHECK (`loc_type` IN ('ADR', 'SENS') OR `loc_type` IS NULL))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 4. Table `logicore`.`l_orderstatus` (STATIC Flags)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_orderstatus` (
  `O_Status_ID` INT NOT NULL AUTO_INCREMENT,
  `O_Status_Code` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`O_Status_ID`),
  UNIQUE INDEX `O_Status_Code_UNIQUE` (`O_Status_Code` DESC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 5. Table `logicore`.`l_receiptstatus` (STATIC Flags)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_receiptstatus` (
  `R_Status_ID` INT NOT NULL AUTO_INCREMENT,
  `R_Status_Code` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`R_Status_ID`),
  UNIQUE INDEX `R_Status_Code_UNIQUE` (`R_Status_Code` DESC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 6. Table `logicore`.`l_truck` (STATIC Master Data)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_truck` (
  `trk_Id` INT NOT NULL AUTO_INCREMENT,
  `trk_code` VARCHAR(45) NOT NULL,
  `trk_area` VARCHAR(45) NOT NULL,
  PRIMARY KEY (`trk_Id`),
  UNIQUE INDEX `trk_code_UNIQUE` (`trk_code` DESC) VISIBLE,
  UNIQUE INDEX `trk_area_UNIQUE` (`trk_area` DESC) VISIBLE)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 7. Table `logicore`.`l_items` (DYNAMIC - 1 SSCC = 1 Παλέτα + Αποθέτης)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_items` (
  `item_id` INT NOT NULL AUTO_INCREMENT,
  `item_SSCC` VARCHAR(25) NOT NULL,
  `item_PackType_Code` VARCHAR(3) NOT NULL,
  `item_loc_id` INT NOT NULL,
  `item_dpt_id` INT NOT NULL,
  PRIMARY KEY (`item_id`),
  UNIQUE INDEX `item_SSCC_UNIQUE` (`item_SSCC` DESC) VISIBLE,
  INDEX `item_PackType_Code_idx` (`item_PackType_Code` DESC) VISIBLE,
  INDEX `item_loc_id_idx` (`item_loc_id` DESC) VISIBLE,
  INDEX `item_dpt_id_idx` (`item_dpt_id` DESC) VISIBLE,
  CONSTRAINT `chk_item_packtype` CHECK (`item_PackType_Code` IN ('EUR', 'QU')),
  CONSTRAINT `item_loc_id`
    FOREIGN KEY (`item_loc_id`)
    REFERENCES `logicore`.`l_location` (`loc_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `item_dpt_id`
    FOREIGN KEY (`item_dpt_id`)
    REFERENCES `logicore`.`l_depositors` (`dpt_id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION)
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 8. Table `logicore`.`l_receipts` (DYNAMIC - Inbound)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_receipts` (
  `rct_id` INT NOT NULL AUTO_INCREMENT,
  `rct_code` VARCHAR(20) NOT NULL,
  `rct_input_date` DATE NOT NULL,
  `rct_quantity` INT NOT NULL DEFAULT 1,
  `rct_status_Id` INT NOT NULL,
  `rct_Item_id` INT NOT NULL,
  `rct_truck_id` INT NOT NULL,
  `rct_loc_id` INT NOT NULL,
  `rct_emp_id` INT NOT NULL,
  PRIMARY KEY (`rct_id`),
  UNIQUE INDEX `Receipt_Code_UNIQUE` (`rct_code` DESC) VISIBLE,
  UNIQUE INDEX `Receipt_Item_UNIQUE` (`rct_Item_id` DESC) VISIBLE,
  INDEX `Receipt_Status_Id_idx` (`rct_status_Id` DESC) VISIBLE,
  INDEX `Receipt_Truck_Id_idx` (`rct_truck_id` DESC) VISIBLE,
  INDEX `rct_loc_id_idx` (`rct_loc_id` DESC) VISIBLE,
  INDEX `rct_emp_id_idx` (`rct_emp_id` DESC) VISIBLE,
  CONSTRAINT `chk_rct_qty` CHECK (`rct_quantity` > 0),
  CONSTRAINT `rct_emp_id`
    FOREIGN KEY (`rct_emp_id`)
    REFERENCES `logicore`.`l_employees` (`emp_id`),
  CONSTRAINT `rct_loc_id`
    FOREIGN KEY (`rct_loc_id`)
    REFERENCES `logicore`.`l_location` (`loc_id`),
  CONSTRAINT `Receipt_Item_Id`
    FOREIGN KEY (`rct_Item_id`)
    REFERENCES `logicore`.`l_items` (`item_id`),
  CONSTRAINT `Receipt_Status_Id`
    FOREIGN KEY (`rct_status_Id`)
    REFERENCES `logicore`.`l_receiptstatus` (`R_Status_ID`),
  CONSTRAINT `Receipt_Truck_Id`
    FOREIGN KEY (`rct_truck_id`)
    REFERENCES `logicore`.`l_truck` (`trk_Id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

-- -----------------------------------------------------
-- 9. Table `logicore`.`l_orders` (DYNAMIC - Outbound)
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `logicore`.`l_orders` (
  `ord_id` INT NOT NULL AUTO_INCREMENT,
  `ord_code` VARCHAR(20) NOT NULL,
  `ord_output_date` DATE NOT NULL,
  `ord_quantity` INT NOT NULL DEFAULT 1,
  `ord_status_id` INT NOT NULL,
  `ord_Item_id` INT NOT NULL,
  `ord_truck_id` INT NOT NULL,
  `ord_loc_id` INT NOT NULL,
  `ord_emp_id` INT NOT NULL,
  PRIMARY KEY (`ord_id`),
  UNIQUE INDEX `Order_Code_UNIQUE` (`ord_code` DESC) VISIBLE,
  UNIQUE INDEX `Order_Item_UNIQUE` (`ord_Item_id` DESC) VISIBLE,
  INDEX `Order_Status_Id_idx` (`ord_status_id` DESC) VISIBLE,
  INDEX `Orders_Truck_Id_idx` (`ord_truck_id` DESC) VISIBLE,
  INDEX `ord_loc_id_idx` (`ord_loc_id` DESC) VISIBLE,
  INDEX `ord_emp_id_idx` (`ord_emp_id` DESC) VISIBLE,
  CONSTRAINT `chk_ord_qty` CHECK (`ord_quantity` > 0),
  CONSTRAINT `ord_emp_id`
    FOREIGN KEY (`ord_emp_id`)
    REFERENCES `logicore`.`l_employees` (`emp_id`),
  CONSTRAINT `ord_loc_id`
    FOREIGN KEY (`ord_loc_id`)
    REFERENCES `logicore`.`l_location` (`loc_id`),
  CONSTRAINT `Order_Status_Id`
    FOREIGN KEY (`ord_status_id`)
    REFERENCES `logicore`.`l_orderstatus` (`O_Status_ID`),
  CONSTRAINT `Orders_Item_Id`
    FOREIGN KEY (`ord_Item_id`)
    REFERENCES `logicore`.`l_items` (`item_id`),
  CONSTRAINT `Orders_Truck_Id`
    FOREIGN KEY (`ord_truck_id`)
    REFERENCES `logicore`.`l_truck` (`trk_Id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;

SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;

-- =====================================================
-- ΑΡΧΙΚΑ STATIC ΔΕΔΟΜΕΝΑ (Χωρίς χειροκίνητα IDs)
-- =====================================================

INSERT INTO `l_orderstatus` (`O_Status_Code`) VALUES
('Σε διεκπεραίωση'),
('Ελέγχθηκε'),
('Προς φόρτωση'),
('Ολοκληρώθηκε'),
('Ακυρώθηκε');

INSERT INTO `l_receiptstatus` (`R_Status_Code`) VALUES
('Σε αναμονή'),
('Παραλήφθηκε'),
('Ακυρώθηκε');

INSERT INTO `l_employees` (`emp_code`, `emp_name`) VALUES
('Admin', 'Κώστας Σπυρόπουλος'),
('Υπάλληλος', 'Αλέξης Χατζηγεωργίου'),
('Αποθηκάριος', 'Abdul Mosad'),
('Διευθυντής', 'Γιώργος Παπατζής');

INSERT INTO `l_depositors` (`dpt_code`) VALUES
('HomeMarkt'),
('SpeChem'),
('Interplast Α.Ε.');

INSERT INTO `l_truck` (`trk_code`, `trk_area`) VALUES
('NKB1234', '54622'),
('IKM5678', '10431'),
('ZAE9012', '41222');

INSERT INTO `logicore`.`l_location` (`loc_code`, `loc_unit_type`, `loc_type`, `L_Led`)
SELECT 
    CONCAT(z.n, '-', LPAD(p.n, 2, '0'), '-', LPAD(f.n, 2, '0')) AS loc_code,
    'EUR' AS loc_unit_type,
    CASE 
        WHEN z.n = 5 THEN 'ADR'
        WHEN z.n = 4 AND p.n <= 5 THEN 'SENS'
        ELSE NULL 
    END AS loc_type,
    NULL AS L_Led
FROM 
    (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) z
CROSS JOIN 
    (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 
     UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) p
CROSS JOIN 
    (SELECT 1 AS n UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 
     UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION SELECT 10) f
ORDER BY z.n, p.n, f.n;

-- =====================================================
-- STORED PROCEDURE: ElegxosStock
-- Ενημερώνει το L_Led (NULL = άδεια, 1 = έχει 1 QU, 0 = γεμάτη)
-- =====================================================

DELIMITER //

DROP PROCEDURE IF EXISTS `logicore`.`ElegxosStock` //

CREATE PROCEDURE `logicore`.`ElegxosStock`(
    IN p_loc_id INT,
    IN p_pack_type VARCHAR(3)
)
BEGIN
    UPDATE `logicore`.`l_location`
    SET `L_Led` = CASE 
        WHEN p_pack_type = 'EUR' THEN 0
        WHEN p_pack_type = 'QU'  THEN IF(`L_Led` = 1, 0, 1)
        ELSE `L_Led`
    END
    WHERE `loc_id` = p_loc_id;
END //

DELIMITER ;

-- =====================================================
-- VIEWS
-- =====================================================

CREATE OR REPLACE VIEW `logicore`.`stoixeia_paraggelias` AS
SELECT 
    o.`ord_id`,
    o.`ord_code`,
    o.`ord_output_date`,
    o.`ord_quantity`,
    os.`O_Status_Code` AS `katastasi_paraggelias`,
    i.`item_SSCC`,
    i.`item_PackType_Code` AS `tipos_paletas`,
    d.`dpt_code` AS `apothetis`,
    loc.`loc_code` AS `thesi_apothikis`,
    t.`trk_code` AS `fortigo`,
    t.`trk_area` AS `perioxi_paradosis`,
    e.`emp_name` AS `ergazomenos`
FROM `logicore`.`l_orders` o
JOIN `logicore`.`l_orderstatus` os ON o.`ord_status_id` = os.`O_Status_ID`
JOIN `logicore`.`l_items` i        ON o.`ord_Item_id`   = i.`item_id`
JOIN `logicore`.`l_depositors` d   ON i.`item_dpt_id`   = d.`dpt_id`
JOIN `logicore`.`l_location` loc   ON o.`ord_loc_id`    = loc.`loc_id`
JOIN `logicore`.`l_truck` t        ON o.`ord_truck_id`  = t.`trk_Id`
JOIN `logicore`.`l_employees` e    ON o.`ord_emp_id`    = e.`emp_id`;

CREATE OR REPLACE VIEW `logicore`.`order_shipment` AS
SELECT 
    o.`ord_id`,
    o.`ord_code`,
    o.`ord_output_date` AS `imerominia_apostolis`,
    os.`O_Status_Code` AS `katastasi`,
    t.`trk_code` AS `pinakida_fortigou`,
    t.`trk_area` AS `tk_proorismou`,
    i.`item_SSCC`,
    i.`item_PackType_Code`,
    o.`ord_quantity`,
    loc.`loc_code` AS `thesi_paralavis_apo_apothiki`
FROM `logicore`.`l_orders` o
JOIN `logicore`.`l_orderstatus` os ON o.`ord_status_id` = os.`O_Status_ID`
JOIN `logicore`.`l_truck` t        ON o.`ord_truck_id`  = t.`trk_Id`
JOIN `logicore`.`l_items` i        ON o.`ord_Item_id`   = i.`item_id`
JOIN `logicore`.`l_location` loc   ON o.`ord_loc_id`    = loc.`loc_id`;

CREATE OR REPLACE VIEW `logicore`.`Adeies_theseis` AS
SELECT * 
FROM `logicore`.`l_location` 
WHERE `L_Led` IS NULL;

