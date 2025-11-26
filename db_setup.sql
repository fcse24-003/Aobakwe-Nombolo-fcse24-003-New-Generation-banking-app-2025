-- SQLite database setup for NextGen Bank
PRAGMA foreign_keys = ON;

-- Table structure for table `persons`
CREATE TABLE IF NOT EXISTS `persons` (
  `person_id` TEXT PRIMARY KEY NOT NULL,
  `firstname` TEXT NOT NULL,
  `surname` TEXT NOT NULL,
  `contact` TEXT,
  `email` TEXT NOT NULL UNIQUE,
  `password` TEXT NOT NULL DEFAULT 'password123',
  `type` TEXT DEFAULT 'CUSTOMER' CHECK(type IN ('CUSTOMER','BANK_STAFF')),
  `created_date` TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Table structure for table `customers`
CREATE TABLE IF NOT EXISTS `customers` (
  `customer_id` TEXT PRIMARY KEY NOT NULL,
  `person_id` TEXT NOT NULL UNIQUE,
  `contact` TEXT,
  `email` TEXT,
  `registration_date` TEXT DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`person_id`) REFERENCES `persons` (`person_id`)
);

-- Table structure for table `banks`
CREATE TABLE IF NOT EXISTS `banks` (
  `bank_id` TEXT PRIMARY KEY NOT NULL,
  `bank_name` TEXT,
  `username` TEXT,
  `password` TEXT,
  `branch` TEXT DEFAULT 'Main Branch',
  `branch_code` TEXT
);

-- Table structure for table `accounts`
CREATE TABLE IF NOT EXISTS `accounts` (
  `account_number` TEXT PRIMARY KEY NOT NULL,
  `balance` REAL DEFAULT 0.00,
  `branch` TEXT,
  `account_type` TEXT CHECK(account_type IN ('SAVINGS','INVESTMENT','CHEQUE')),
  `customer_id` TEXT,
  `min_opening_deposit` REAL,
  `employer_name` TEXT,
  `company_address` TEXT,
  `status` TEXT DEFAULT 'ACTIVE' CHECK(status IN ('ACTIVE','CLOSED')),
  `created_date` TEXT DEFAULT CURRENT_TIMESTAMP,
  `currency` TEXT DEFAULT 'BWP' CHECK(currency IN ('BWP','USD','ZAR')),
  FOREIGN KEY (`customer_id`) REFERENCES `customers` (`customer_id`)
);

-- Table structure for table `transactions`
CREATE TABLE IF NOT EXISTS `transactions` (
  `transaction_id` TEXT PRIMARY KEY NOT NULL,
  `type` TEXT,
  `description` TEXT,
  `amount` REAL,
  `account_number` TEXT,
  `resulting_balance` REAL,
  `date` TEXT DEFAULT CURRENT_TIMESTAMP,
  `currency` TEXT DEFAULT 'BWP' CHECK(currency IN ('BWP','USD','ZAR')),
  FOREIGN KEY (`account_number`) REFERENCES `accounts` (`account_number`)
);

-- Insert data into `persons`
INSERT INTO `persons` (`person_id`, `firstname`, `surname`, `contact`, `email`, `password`, `type`) VALUES
('345678901', 'Aobakwe', 'Nombolo', '+267-71-123-456', 'Fabianskii75@gmail.com', '7533@Fabi', 'CUSTOMER'),
('456789012', 'Mbiganyi', 'Nombolo', '+267-72-234-567', 'mbixx@email.com', 'password123', 'CUSTOMER'),
('524117390', 'Baps', 'Momo', '+267-75-678-980', 'baps76@gmail.com', 'password123', 'CUSTOMER'),
('566712345', 'Gloria', 'Nombolo', '+257-76-553-333', 'glo67@gmail.com', 'password123', 'CUSTOMER'),
('567890123', 'Bob', 'Johnson', '+267-73-345-678', 'bob.johnson@email.com', 'password123', 'CUSTOMER'),
('673415423', 'Adrian', 'Ditsiane', '+267-75-567-890', 'adrizzy2@gmail.com', 'password123', 'CUSTOMER'),
('762314567', 'Omogolo', 'Nombolo', '+267-75-664-444', 'omo76@gmail.com', 'password123', 'CUSTOMER'),
('789012345', 'Charlie', 'Wilson', '+267-75-567-890', 'charlie.wilson@email.com', 'password123', 'CUSTOMER'),
('890123456', 'Sarah', 'Moloi', '+267-76-678-901', 'sarah.moloi@email.com', 'password123', 'CUSTOMER'),
('901234567', 'David', 'Khumalo', '+267-77-789-012', 'david.khumalo@email.com', 'password123', 'CUSTOMER');

-- Insert data into `customers`
INSERT INTO `customers` (`customer_id`, `person_id`, `contact`, `email`) VALUES
('CUST001', '345678901', '+267-71-123-456', 'Fabianskii75@gmail.com'),
('CUST002', '456789012', '+267-72-234-567', 'mbixx@email.com'),
('CUST003', '567890123', '+267-73-345-678', 'bob.johnson@email.com'),
('CUST005', '789012345', '+267-75-567-890', 'charlie.wilson@email.com'),
('CUST006', '890123456', '+267-76-678-901', 'sarah.moloi@email.com'),
('CUST007', '901234567', '+267-77-789-012', 'david.khumalo@email.com'),
('CUST008', '673415423', NULL, NULL),
('CUST009', '566712345', NULL, NULL),
('CUST012', '762314567', NULL, NULL),
('CUST013', '524117390', NULL, NULL);

-- Insert data into `banks`
INSERT INTO `banks` (`bank_id`, `bank_name`, `username`, `password`, `branch`, `branch_code`) VALUES
('BANK001', 'NextGen Bank Botswana - Head Office', 'admin', 'admin123', 'Gaborone Head Office', 'GBR001');

-- Insert data into `accounts`
INSERT INTO `accounts` (`account_number`, `balance`, `branch`, `account_type`, `customer_id`, `min_opening_deposit`, `employer_name`, `company_address`, `status`, `currency`) VALUES
('ACC0010001', 1952.48, 'Gaborone Main Branch', 'SAVINGS', 'CUST001', NULL, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0010002', 4777.50, 'Gaborone', 'INVESTMENT', 'CUST001', 500.00, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0020001', 2503.75, 'Francistown Branch', 'SAVINGS', 'CUST002', NULL, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0030001', 5000.00, 'Gaborone Main Branch', 'CHEQUE', 'CUST003', NULL, 'BTC', 'Plot 123 Main Mall', 'ACTIVE', 'BWP'),
('ACC0050001', 3204.80, 'Kasane Branch', 'SAVINGS', 'CUST005', NULL, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0060001', 981.47, 'Gaborone Main Branch', 'SAVINGS', 'CUST006', NULL, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0070001', 14354.55, 'Francistown Branch', 'INVESTMENT', 'CUST007', 1000.00, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0090001', 57750.00, 'Gaborone', 'INVESTMENT', 'CUST009', 500.00, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC010001', 500.75, 'Kasane', 'SAVINGS', 'CUST012', NULL, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC0130001', 701.05, 'Kasane', 'SAVINGS', 'CUST013', NULL, NULL, NULL, 'ACTIVE', 'BWP'),
('ACC080001', 500.50, 'Kasane', 'SAVINGS', 'CUST008', NULL, NULL, NULL, 'ACTIVE', 'BWP');

-- Insert data into `transactions`
INSERT INTO `transactions` (`transaction_id`, `type`, `description`, `amount`, `account_number`, `resulting_balance`, `currency`) VALUES
('0be255c7-2f24-4599-99f4-4d88ca4487a2', 'WITHDRAWAL', 'Bank withdrawal', 100.00, 'ACC0130001', 700.00, 'BWP'),
('10fa3d0c-ec3a-40ca-93b2-3eeda34202f5', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.25, 'ACC080001', 500.25, 'BWP'),
('16d0c266-2f3a-478a-baa2-d5daf6b54af0', 'DEPOSIT', 'Monthly Interest (0.05%)', 1.25, 'ACC0020001', 2503.75, 'BWP'),
('19461a0a-23a7-4c2d-aee0-d9775a9ff1e1', 'DEPOSIT', 'Monthly Interest (0.05%)', 1.60, 'ACC0050001', 3203.20, 'BWP'),
('204c2c55-50aa-490a-a0f2-36e0d341de8e', 'DEPOSIT', 'Bank deposit', 300.00, 'ACC0130001', 800.00, 'BWP'),
('20af44d6-b2ff-4c4e-922e-3725d87ca1ed', 'DEPOSIT', 'Monthly Interest (5%)', 683.55, 'ACC0070001', 14354.55, 'BWP'),
('2b14ab78-a795-4f3b-8ba9-e8a555b6f003', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.25, 'ACC010001', 500.50, 'BWP'),
('30fcebac-1ea6-4205-9095-3b56e4c7c2d7', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.75, 'ACC0010001', 1500.75, 'BWP'),
('3499f6ec-f184-46ef-91c5-84e85bc400b7', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.25, 'ACC010001', 500.25, 'BWP'),
('429b2a45-ea83-45ba-89d6-7d7472308062', 'DEPOSIT', 'Monthly Interest (5%)', 620.00, 'ACC0070001', 13020.00, 'BWP'),
('46a830a1-2607-4be2-835a-47450562601d', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.25, 'ACC010001', 500.75, 'BWP'),
('518cdfb4-547e-4f4e-88dc-373a32306b86', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.49, 'ACC0060001', 981.47, 'BWP'),
('51b9432a-cf87-4c4b-8f9b-3943eb9f16e3', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.35, 'ACC0130001', 700.70, 'BWP'),
('5b55afda-8521-43d9-be8a-0b850f2a45b5', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.98, 'ACC0010001', 1952.48, 'BWP'),
('650165a9-6530-44d6-821c-edfa036957c7', 'CREDIT', 'Transfer from ACC0010002: transfer', 450.00, 'ACC0010001', 1951.50, 'BWP'),
('77c63f3b-f3a3-4a21-98fd-b8623db79a19', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.35, 'ACC0130001', 700.35, 'BWP'),
('795e495e-c858-4958-bf72-13413d2adb02', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.75, 'ACC0010001', 1501.50, 'BWP'),
('7a3f2454-c141-4e4a-837e-6255c850235a', 'DEBIT', 'Transfer to ACC0010001: transfer', 450.00, 'ACC0010002', 4550.00, 'BWP'),
('852094fe-9d2f-4472-a190-3e935c743dfc', 'DEPOSIT', 'Monthly Interest (0.05%)', 1.60, 'ACC0050001', 3204.80, 'BWP'),
('91110c7a-d1ce-4b15-b4a0-99c3348b6660', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.49, 'ACC0060001', 980.98, 'BWP'),
('92fee33a-7941-462f-a07c-32d54cd7c49d', 'DEPOSIT', 'Monthly Interest (5%)', 2750.00, 'ACC0090001', 57750.00, 'BWP'),
('a4ae665b-1ecb-46a6-b182-070a951a162a', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.49, 'ACC0060001', 980.49, 'BWP'),
('ac486de4-4c72-4c9f-b331-69eb112c9142', 'WITHDRAWAL', 'Bank withdrawal', 500.00, 'ACC010001', 500.00, 'BWP'),
('ac8793f2-dd0d-4cdf-9eb6-33e1d285d05a', 'DEPOSIT', 'Monthly Interest (5%)', 227.50, 'ACC0010002', 4777.50, 'BWP'),
('af176cd2-dcd3-43c9-863c-31e68641ec4e', 'DEPOSIT', 'Monthly Interest (5%)', 651.00, 'ACC0070001', 13671.00, 'BWP'),
('bf5cb9df-20d1-4398-adbf-6a83c803457d', 'DEPOSIT', 'Monthly Interest (0.05%)', 1.60, 'ACC0050001', 3201.60, 'BWP'),
('d143f503-5112-493d-85c2-d9a6e5a9006b', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.35, 'ACC0130001', 701.05, 'BWP'),
('e11875ac-e5d6-46b1-80bb-4ea0ccdb130b', 'DEPOSIT', 'Monthly Interest (0.05%)', 1.25, 'ACC0020001', 2501.25, 'BWP'),
('f0a50c05-d1d6-4210-9146-373e74cca4b4', 'DEPOSIT', 'Monthly Interest (0.05%)', 1.25, 'ACC0020001', 2502.50, 'BWP'),
('f4de3e6f-be5b-446c-85ee-99aa19a28ed6', 'DEPOSIT', 'Monthly Interest (0.05%)', 0.25, 'ACC080001', 500.50, 'BWP');