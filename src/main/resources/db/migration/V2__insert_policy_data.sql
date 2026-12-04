INSERT INTO policies (
    id,
    policy_number,
    policyholder_name,
    line_of_business,
    premium_amount,
    currency,
    status,
    effective_date,
    expiry_date,
    region,
    underwriter,
    flagged_for_review
)
SELECT
    gen_random_uuid(),
    'POL-' || LPAD(gs::TEXT, 5, '0'),
    CASE (gs % 10)
        WHEN 0 THEN 'John Smith'
        WHEN 1 THEN 'David Wilson'
        WHEN 2 THEN 'Michael Brown'
        WHEN 3 THEN 'Sarah Johnson'
        WHEN 4 THEN 'Emma Davis'
        WHEN 5 THEN 'Robert Taylor'
        WHEN 6 THEN 'Olivia Martin'
        WHEN 7 THEN 'James Anderson'
        WHEN 8 THEN 'Sophia Thomas'
        ELSE 'William Garcia'
    END,
    CASE (gs % 4)
        WHEN 0 THEN 'Property'
        WHEN 1 THEN 'Casualty'
        WHEN 2 THEN 'A&H'
        ELSE 'Marine'
    END,
    (1000 + (gs * 125))::NUMERIC(15, 2),
    'USD',
    CASE (gs % 4)
        WHEN 0 THEN 'Active'
        WHEN 1 THEN 'Expired'
        WHEN 2 THEN 'Pending'
        ELSE 'Cancelled'
    END,
    CURRENT_DATE - ((gs % 700) * INTERVAL '1 day'),
    CURRENT_DATE + ((gs % 365) * INTERVAL '1 day'),
    CASE (gs % 4)
        WHEN 0 THEN 'India'
        WHEN 1 THEN 'Singapore'
        WHEN 2 THEN 'Australia'
        ELSE 'Hong Kong'
    END,
    CASE (gs % 5)
        WHEN 0 THEN 'James Miller'
        WHEN 1 THEN 'Emily Clark'
        WHEN 2 THEN 'Daniel Lewis'
        WHEN 3 THEN 'Sophia Walker'
        ELSE 'Oliver Hall'
    END,
    CASE WHEN gs % 10 = 0 THEN TRUE ELSE FALSE END
FROM generate_series(1, 250) AS gs;