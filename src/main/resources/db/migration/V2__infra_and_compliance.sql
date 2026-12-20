CREATE TABLE IF NOT EXISTS outbox_events (
    id UUID PRIMARY KEY,
    event_type VARCHAR(128) NOT NULL,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id VARCHAR(128) NOT NULL,
    topic VARCHAR(128) NOT NULL,
    message_key VARCHAR(128) NOT NULL,
    correlation_id VARCHAR(128) NOT NULL,
    payload JSONB NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    attempts INTEGER NOT NULL DEFAULT 0,
    last_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_outbox_events_pending
    ON outbox_events (status, created_at)
    WHERE status = 'PENDING';

CREATE TABLE IF NOT EXISTS processed_events (
    event_id UUID PRIMARY KEY,
    topic VARCHAR(128) NOT NULL,
    consumer_group VARCHAR(128) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id UUID PRIMARY KEY,
    auth_user_id INTEGER NOT NULL REFERENCES user_auth (id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_refresh_tokens_auth_user
    ON refresh_tokens (auth_user_id);

ALTER TABLE audit_logs
    ADD COLUMN IF NOT EXISTS correlation_id VARCHAR(128),
    ADD COLUMN IF NOT EXISTS legal_hold BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS retention_until TIMESTAMPTZ;

CREATE TABLE IF NOT EXISTS territorial_rules (
    id UUID PRIMARY KEY,
    country VARCHAR(2) NOT NULL,
    state VARCHAR(2),
    city VARCHAR(120),
    activity VARCHAR(32) NOT NULL,
    condition_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    required_documents_json JSONB NOT NULL DEFAULT '[]'::jsonb,
    outcome VARCHAR(32) NOT NULL,
    version INTEGER NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE,
    legal_source_url TEXT,
    legal_source_article TEXT,
    checked_at DATE,
    approved_by VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_territorial_outcome CHECK (
        outcome IN ('ALLOW', 'BLOCK', 'REQUIRE_DOCUMENT', 'RESTRICT', 'MANUAL_REVIEW')
    ),
    CONSTRAINT chk_territorial_activity CHECK (
        activity IN ('BREEDING', 'SALE', 'ADOPTION', 'EXCHANGE', 'LISTING', 'TRANSFER', 'MATING')
    )
);

CREATE INDEX IF NOT EXISTS idx_territorial_rules_lookup
    ON territorial_rules (country, state, city, activity, valid_from, valid_to);

INSERT INTO territorial_rules (
    id,
    country,
    state,
    city,
    activity,
    condition_json,
    required_documents_json,
    outcome,
    version,
    valid_from,
    legal_source_url,
    legal_source_article,
    checked_at,
    approved_by
) VALUES (
    '00000000-0000-0000-0000-000000000001',
    'BR',
    'SP',
    'São Paulo',
    'LISTING',
    '{"minAgeDays": 120, "advertiserTypes": ["PJ"], "enforceCastrationBlock": false}'::jsonb,
    '["CNPJ", "CADESP", "ALVARA", "CMVS", "CMCA", "CRMV_RT", "MICROCHIP", "VET_HEALTH_REPORT", "VACCINATION_RECORD"]'::jsonb,
    'REQUIRE_DOCUMENT',
    1,
    '2026-12-20',
    'https://www.al.sp.gov.br/repositorio/legislacao/lei/2024/compilacao-lei-17972-10.07.2024.html',
    'Lei Estadual SP 17.972/2024 e Lei Municipal SP 14.483/2007 (trava conservadora de 120 dias; pendente revisao juridica e ADI 7704)',
    '2026-11-12',
    'MVP_BOOTSTRAP'
) ON CONFLICT (id) DO NOTHING;
