INSERT INTO loan_products (id, product_code, display_name, min_amount, max_amount, default_term_min, default_term_max) VALUES
  ('prod-personal', 'PERSONAL_LOAN', 'Personal Loan', 1000, 50000, 6, 72),
  ('prod-car', 'CAR_LOAN', 'Car Loan', 5000, 80000, 12, 84),
  ('prod-cash', 'CASH_LOAN', 'Cash Loan', 1000, 25000, 6, 48)
ON CONFLICT (product_code) DO NOTHING;

INSERT INTO customers (id, customer_type, full_name, pesel, vat_id, email, phone, date_of_birth) VALUES
  ('cust-001', 'INDIVIDUAL', 'Jan Kowalski', '90010112345', NULL, 'jan.kowalski@example.test', '+48111111111', '1990-01-01'),
  ('cust-002', 'INDIVIDUAL', 'Anna Nowak', '92020223456', NULL, 'anna.nowak@example.test', '+48222222222', '1992-02-02'),
  ('cust-003', 'INDIVIDUAL', 'Piotr Zielinski', '88030334567', NULL, 'piotr.zielinski@example.test', '+48333333333', '1988-03-03'),
  ('cust-004', 'INDIVIDUAL', 'Maria Wisniewska', '95040445678', NULL, 'maria.wisniewska@example.test', '+48444444444', '1995-04-04'),
  ('cust-005', 'INDIVIDUAL', 'Tomasz Lewandowski', '87050556789', NULL, 'tomasz.lewandowski@example.test', '+48555555555', '1987-05-05'),
  ('cust-006', 'INDIVIDUAL', 'Alicja Dabrowska', '93060667890', NULL, 'alicja.dabrowska@example.test', '+48666666666', '1993-06-06'),
  ('cust-007', 'INDIVIDUAL', 'Pawel Kaczmarek', '91070778901', NULL, 'pawel.kaczmarek@example.test', '+48777777777', '1991-07-07'),
  ('cust-008', 'INDIVIDUAL', 'Karolina Wrobel', '96080889012', NULL, 'karolina.wrobel@example.test', '+48888888888', '1996-08-08'),
  ('cust-009', 'COMPANY', 'Baltic Trade Sp. z o.o.', NULL, 'PL1234567890', 'office@baltictrade.test', '+48999999999', NULL),
  ('cust-010', 'COMPANY', 'Nova Services S.A.', NULL, 'PL0987654321', 'contact@novaservices.test', '+481010101010', NULL)
ON CONFLICT (id) DO NOTHING;

INSERT INTO customer_addresses (id, customer_id, city, country, postal_code) VALUES
  ('addr-001', 'cust-001', 'Warsaw', 'Poland', '00-001'),
  ('addr-002', 'cust-002', 'Krakow', 'Poland', '30-002'),
  ('addr-003', 'cust-003', 'Gdansk', 'Poland', '80-003'),
  ('addr-004', 'cust-004', 'Wroclaw', 'Poland', '50-004'),
  ('addr-005', 'cust-005', 'Poznan', 'Poland', '60-005'),
  ('addr-006', 'cust-006', 'Lodz', 'Poland', '90-006'),
  ('addr-007', 'cust-007', 'Szczecin', 'Poland', '70-007'),
  ('addr-008', 'cust-008', 'Katowice', 'Poland', '40-008'),
  ('addr-009', 'cust-009', 'Gdynia', 'Poland', '81-009'),
  ('addr-010', 'cust-010', 'Lublin', 'Poland', '20-010')
ON CONFLICT (id) DO NOTHING;

INSERT INTO customer_financial_profiles (id, customer_id, employment_status, employment_months, monthly_income_net, monthly_expenses, existing_liabilities_total, has_income_verification, credit_history_length_months) VALUES
  ('fin-001', 'cust-001', 'EMPLOYED', 48, 12000, 3500, 900, TRUE, 60),
  ('fin-002', 'cust-002', 'EMPLOYED', 36, 6200, 2900, 2200, TRUE, 48),
  ('fin-003', 'cust-003', 'SELF_EMPLOYED', 30, 7000, 2500, 600, FALSE, 30),
  ('fin-004', 'cust-004', 'EMPLOYED', 40, 8500, 3200, 500, TRUE, 54),
  ('fin-005', 'cust-005', 'EMPLOYED', 4, 6800, 2600, 400, TRUE, 10),
  ('fin-006', 'cust-006', 'EMPLOYED', 20, 5400, 2400, 0, TRUE, 24),
  ('fin-007', 'cust-007', NULL, 12, 5100, 2200, 700, TRUE, 18),
  ('fin-008', 'cust-008', 'EMPLOYED', 18, 9800, 4100, 1000, TRUE, 30),
  ('fin-009', 'cust-009', 'COMPANY_OWNER', 60, 16000, 8000, 2500, TRUE, 72),
  ('fin-010', 'cust-010', 'COMPANY_OWNER', 8, 9000, 5000, 1500, FALSE, 8)
ON CONFLICT (id) DO NOTHING;

INSERT INTO repayment_history (id, customer_id, late_payments_12m, delinquency_flag, last_delinquency_date, notes) VALUES
  ('rep-001', 'cust-001', 0, FALSE, NULL, 'Strong applicant'),
  ('rep-002', 'cust-002', 1, FALSE, NULL, 'High debt burden'),
  ('rep-003', 'cust-003', 0, FALSE, NULL, 'Income verification missing'),
  ('rep-004', 'cust-004', 3, TRUE, '2025-12-18', 'Recent delinquency'),
  ('rep-005', 'cust-005', 0, FALSE, NULL, 'New employment'),
  ('rep-006', 'cust-006', 0, FALSE, NULL, 'Zero liabilities'),
  ('rep-007', 'cust-007', 0, FALSE, NULL, 'Missing employment status'),
  ('rep-008', 'cust-008', 0, FALSE, NULL, 'Healthy but large request'),
  ('rep-009', 'cust-009', 1, FALSE, NULL, 'Corporate identifier case'),
  ('rep-010', 'cust-010', 0, FALSE, NULL, 'Corporate missing verification')
ON CONFLICT (id) DO NOTHING;
