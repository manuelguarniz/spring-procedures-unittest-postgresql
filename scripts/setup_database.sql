-- =====================================================
-- SCRIPT DE CONFIGURACIÓN DE BASE DE DATOS
-- =====================================================
-- Este script crea la base de datos y las tablas necesarias
-- para el proyecto Spring Boot Test Concepts
-- =====================================================

-- Crear la base de datos (ejecutar como superusuario)
-- CREATE DATABASE spring_boot_test_db;

-- Conectar a la base de datos
-- \c spring_boot_test_db;

-- Crear las tablas
CREATE TABLE IF NOT EXISTS public.client (
    id serial PRIMARY KEY,
    name varchar(200) NOT NULL,
    identifier varchar(50) NOT NULL UNIQUE,
    email varchar(500),
    created_at timestamp DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS public.account (
    id serial PRIMARY KEY,
    id_client integer NOT NULL,
    account_number varchar(100) NOT NULL,
    current_amount numeric(10, 3),
    created_at timestamp DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_client_account FOREIGN KEY (id_client) REFERENCES public.client(id)
);

-- Crear índices para mejorar el rendimiento
CREATE INDEX IF NOT EXISTS idx_client_identifier ON public.client(identifier);
CREATE INDEX IF NOT EXISTS idx_account_client_id ON public.account(id_client);
CREATE INDEX IF NOT EXISTS idx_account_number ON public.account(account_number);

-- Insertar datos de prueba
INSERT INTO public.client (name, identifier, email) VALUES
    ('Juan Pérez', 'CLI001', 'juan.perez@email.com'),
    ('María García', 'CLI002', 'maria.garcia@email.com'),
    ('Carlos López', 'CLI003', 'carlos.lopez@email.com')
ON CONFLICT (identifier) DO NOTHING;

INSERT INTO public.account (id_client, account_number, current_amount) VALUES
    (1, 'ACC001', 1500.50),
    (1, 'ACC002', 2300.75),
    (2, 'ACC003', 500.00),
    (3, 'ACC004', 3200.25)
ON CONFLICT DO NOTHING;

-- Verificar que las tablas se crearon correctamente
SELECT 'Client table created successfully' as status, COUNT(*) as record_count FROM public.client
UNION ALL
SELECT 'Account table created successfully' as status, COUNT(*) as record_count FROM public.account;

-- Mostrar la estructura de las tablas
\d public.client
\d public.account
