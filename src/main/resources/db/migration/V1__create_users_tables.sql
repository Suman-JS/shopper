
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
    email_address VARCHAR(255) NOT NULL,
    country_code VARCHAR(10),
    phone_number VARCHAR(20),
    password_hash VARCHAR(255) NOT NULL,
    status public.user_status NOT NULL DEFAULT 'ACTIVE',
    role public.user_roles NOT NULL DEFAULT 'USER',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    locked_until TIMESTAMPTZ,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX idx_users_email_active
    ON public.users (email_address)
    WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX idx_users_phone_active
    ON public.users (country_code, phone_number)
    WHERE deleted_at IS NULL
      AND phone_number IS NOT NULL;
