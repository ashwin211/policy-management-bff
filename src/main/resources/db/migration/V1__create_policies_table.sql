
CREATE TABLE policies (
    id UUID PRIMARY KEY,
    policy_number VARCHAR(50) NOT NULL UNIQUE,
    policyholder_name VARCHAR(150) NOT NULL,
    line_of_business VARCHAR(50) NOT NULL,
    premium_amount NUMERIC(15, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    status VARCHAR(30) NOT NULL,
    effective_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    region VARCHAR(100) NOT NULL,
    underwriter VARCHAR(150) NOT NULL,
    flagged_for_review BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_policies_status
    ON policies(status);

CREATE INDEX idx_policies_line_of_business
    ON policies(line_of_business);

CREATE INDEX idx_policies_region
    ON policies(region);

CREATE INDEX idx_policies_effective_date
    ON policies(effective_date);

CREATE INDEX idx_policies_expiry_date
    ON policies(expiry_date);

CREATE INDEX idx_policies_policyholder
    ON policies(policyholder_name);
