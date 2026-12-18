-- Inisialisasi Role Aplikasi (Non-Superuser) dan Database UTF-8 untuk FindIT
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'findit_app') THEN
        CREATE ROLE findit_app WITH LOGIN PASSWORD 'findit_dev_2026' NOSUPERUSER NOCREATEDB NOCREATEROLE;
    END IF;
END
$$;

SELECT 'CREATE DATABASE findit_db WITH OWNER = findit_app ENCODING = ''UTF8'''
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'findit_db')\gexec

ALTER DATABASE findit_db SET timezone TO 'Asia/Jakarta';
GRANT ALL PRIVILEGES ON DATABASE findit_db TO findit_app;
