-- Схема на базата данни на ПейТУЕС (PostgreSQL).
-- Изпълнява се автоматично при първото пускане на контейнера с базата.

CREATE TABLE users (
  id            BIGSERIAL PRIMARY KEY,
  email         VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  full_name     VARCHAR(100) NOT NULL,
  role          VARCHAR(10)  NOT NULL DEFAULT 'USER'
                CHECK (role IN ('USER', 'ADMIN')),
  blocked       BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE accounts (
  id      BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  iban    VARCHAR(34) NOT NULL UNIQUE,
  balance NUMERIC(15,2) NOT NULL DEFAULT 0 CHECK (balance >= 0)
);

CREATE TABLE transactions (
  id              BIGSERIAL PRIMARY KEY,
  from_account_id BIGINT NOT NULL REFERENCES accounts(id),
  to_account_id   BIGINT REFERENCES accounts(id),
  external_iban   VARCHAR(34),
  amount          NUMERIC(15,2) NOT NULL CHECK (amount > 0),
  description     VARCHAR(140) NOT NULL DEFAULT '',
  status          VARCHAR(10) NOT NULL
                  CHECK (status IN ('PENDING', 'COMPLETED', 'REJECTED')),
  created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
  approved_by     BIGINT REFERENCES users(id),
  decided_at      TIMESTAMPTZ,
  -- точно един получател: или вътрешна сметка, или външен IBAN
  CHECK ((to_account_id IS NULL) <> (external_iban IS NULL)),
  CHECK (from_account_id <> to_account_id)
);

CREATE TABLE payment_requests (
  id             BIGSERIAL PRIMARY KEY,
  requester_id   BIGINT NOT NULL REFERENCES users(id),
  payer_id       BIGINT NOT NULL REFERENCES users(id),
  amount         NUMERIC(15,2) NOT NULL CHECK (amount > 0),
  description    VARCHAR(140) NOT NULL DEFAULT '',
  status         VARCHAR(10) NOT NULL
                 CHECK (status IN ('PENDING', 'PAID', 'DECLINED', 'CANCELLED')),
  created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
  -- преводът, с който е платена заявката
  transaction_id BIGINT UNIQUE REFERENCES transactions(id),
  CHECK (requester_id <> payer_id),
  CHECK ((status = 'PAID') = (transaction_id IS NOT NULL))
);

-- PostgreSQL не създава индекси за външните ключове автоматично.
CREATE INDEX idx_accounts_user         ON accounts(user_id);
CREATE INDEX idx_transactions_from     ON transactions(from_account_id);
CREATE INDEX idx_transactions_to       ON transactions(to_account_id);
CREATE INDEX idx_requests_requester    ON payment_requests(requester_id);
CREATE INDEX idx_requests_payer        ON payment_requests(payer_id);
