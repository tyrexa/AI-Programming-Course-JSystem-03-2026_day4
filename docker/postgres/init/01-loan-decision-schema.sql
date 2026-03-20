CREATE TABLE IF NOT EXISTS customers (
  id TEXT PRIMARY KEY,
  customer_type TEXT NOT NULL,
  full_name TEXT NOT NULL,
  pesel TEXT,
  vat_id TEXT,
  email TEXT,
  phone TEXT,
  date_of_birth DATE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS customer_addresses (
  id TEXT PRIMARY KEY,
  customer_id TEXT NOT NULL REFERENCES customers(id),
  city TEXT NOT NULL,
  country TEXT NOT NULL,
  postal_code TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS customer_financial_profiles (
  id TEXT PRIMARY KEY,
  customer_id TEXT NOT NULL REFERENCES customers(id),
  employment_status TEXT,
  employment_months INTEGER,
  monthly_income_net NUMERIC(12, 2),
  monthly_expenses NUMERIC(12, 2),
  existing_liabilities_total NUMERIC(12, 2),
  has_income_verification BOOLEAN,
  credit_history_length_months INTEGER,
  last_updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS repayment_history (
  id TEXT PRIMARY KEY,
  customer_id TEXT NOT NULL REFERENCES customers(id),
  late_payments_12m INTEGER,
  delinquency_flag BOOLEAN,
  last_delinquency_date DATE,
  notes TEXT
);

CREATE TABLE IF NOT EXISTS loan_products (
  id TEXT PRIMARY KEY,
  product_code TEXT NOT NULL UNIQUE,
  display_name TEXT NOT NULL,
  min_amount NUMERIC(12, 2) NOT NULL,
  max_amount NUMERIC(12, 2) NOT NULL,
  default_term_min INTEGER NOT NULL,
  default_term_max INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS chat_sessions (
  id TEXT PRIMARY KEY,
  employee_id TEXT NOT NULL,
  customer_identifier TEXT,
  customer_identifier_type TEXT,
  status TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS loan_applications (
  id TEXT PRIMARY KEY,
  customer_id TEXT REFERENCES customers(id),
  chat_session_id TEXT NOT NULL REFERENCES chat_sessions(id),
  loan_product_id TEXT NOT NULL REFERENCES loan_products(id),
  requested_amount NUMERIC(12, 2) NOT NULL,
  requested_term_months INTEGER NOT NULL,
  declared_purpose TEXT NOT NULL,
  submitted_by_employee_id TEXT NOT NULL,
  status TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS application_form_snapshots (
  id TEXT PRIMARY KEY,
  application_id TEXT NOT NULL REFERENCES loan_applications(id),
  form_version TEXT NOT NULL,
  prefilled_json JSONB NOT NULL,
  submitted_json JSONB NOT NULL,
  validation_errors_json JSONB NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS decision_results (
  id TEXT PRIMARY KEY,
  application_id TEXT NOT NULL REFERENCES loan_applications(id),
  rule_set_version TEXT NOT NULL,
  deterministic_score INTEGER NOT NULL,
  llm_risk_label TEXT,
  llm_confidence NUMERIC(6, 4),
  recommendation TEXT NOT NULL,
  top_factors_json JSONB NOT NULL,
  explanation_text TEXT NOT NULL,
  next_steps_text TEXT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS audit_events (
  id TEXT PRIMARY KEY,
  application_id TEXT,
  chat_session_id TEXT NOT NULL,
  actor_type TEXT NOT NULL,
  actor_id TEXT NOT NULL,
  event_type TEXT NOT NULL,
  payload_json JSONB NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_customers_pesel ON customers(pesel);
CREATE INDEX IF NOT EXISTS idx_customers_vat_id ON customers(vat_id);
CREATE INDEX IF NOT EXISTS idx_chat_sessions_employee ON chat_sessions(employee_id);
CREATE INDEX IF NOT EXISTS idx_loan_applications_session ON loan_applications(chat_session_id);
CREATE INDEX IF NOT EXISTS idx_audit_events_session ON audit_events(chat_session_id, created_at);
