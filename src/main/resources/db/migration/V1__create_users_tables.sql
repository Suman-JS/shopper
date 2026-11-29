CREATE TYPE public.user_status AS ENUM (
    'ACTIVE',
    'INACTIVE',
    'SUSPENDED'
);

CREATE TYPE public.user_roles AS ENUM (
    'USER',
    'ADMIN',
    'SUPER_ADMIN'
);

CREATE TABLE public.users (
    id UUID PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email_address VARCHAR(254) NOT NULL,
    email_verified_at TIMESTAMPTZ,
    country_code VARCHAR(5),
    phone_number VARCHAR(20),
    phone_e164 VARCHAR(16),
    phone_verified_at TIMESTAMPTZ,
    password_hash VARCHAR(255) NOT NULL,
    status public.user_status NOT NULL DEFAULT 'ACTIVE',
    role public.user_roles NOT NULL DEFAULT 'USER',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    locked_until TIMESTAMPTZ,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT chk_users_phone_details CHECK (
        (
            country_code IS NULL
            AND phone_number IS NULL
            AND phone_e164 IS NULL
            AND phone_verified_at IS NULL
        )
        OR
        (
            country_code IS NOT NULL
            AND phone_number IS NOT NULL
            AND phone_e164 IS NOT NULL
        )
    ),

    CONSTRAINT chk_users_phone_verification CHECK (
        phone_verified_at IS NULL
        OR phone_e164 IS NOT NULL
    )
);

CREATE UNIQUE INDEX idx_users_email_active
    ON public.users (email_address)
    WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX idx_users_phone_e164_active
    ON public.users (phone_e164)
    WHERE deleted_at IS NULL
      AND phone_e164 IS NOT NULL;

CREATE INDEX idx_users_status_active
    ON public.users (status)
    WHERE deleted_at IS NULL;