-- =====================================================
-- PROCEDIMIENTOS ALMACENADOS SEPARADOS PARA POSTGRESQL 16
-- =====================================================
-- Descripción: Procedimientos separados para obtener datos del cliente y sus cuentas
-- Cada procedimiento maneja un cursor específico
-- =====================================================

-- =====================================================
-- PROCEDIMIENTO 1: OBTENER DATOS DEL CLIENTE
-- =====================================================
CREATE OR REPLACE PROCEDURE get_client_data(
    p_identifier VARCHAR(50),
    INOUT p_client_cursor REFCURSOR DEFAULT 'client_cursor'
)
LANGUAGE plpgsql
AS $$
BEGIN
    -- Validar que el parámetro no sea nulo
    IF p_identifier IS NULL OR p_identifier = '' THEN
        RAISE EXCEPTION 'El identificador del cliente no puede ser nulo o vacío';
    END IF;
    
    -- Verificar que el cliente existe
    IF NOT EXISTS (SELECT 1 FROM public.client WHERE identifier = p_identifier) THEN
        RAISE EXCEPTION 'No se encontró un cliente con el identificador: %', p_identifier;
    END IF;
    
    -- Abrir el cursor con los datos del cliente
    OPEN p_client_cursor FOR
        SELECT 
            c.id,
            c.name,
            c.identifier,
            c.email,
            c.created_at
        FROM public.client c
        WHERE c.identifier = p_identifier;
    
    -- Log de información para debugging
    RAISE NOTICE 'Datos del cliente obtenidos exitosamente para el identificador: %', p_identifier;
    
EXCEPTION
    WHEN OTHERS THEN
        -- Cerrar cursor en caso de error
        IF p_client_cursor IS NOT NULL THEN
            CLOSE p_client_cursor;
        END IF;
        
        -- Re-lanzar el error
        RAISE;
END;
$$;

-- =====================================================
-- PROCEDIMIENTO 2: OBTENER CUENTAS DEL CLIENTE
-- =====================================================
CREATE OR REPLACE PROCEDURE get_client_accounts(
    p_identifier VARCHAR(50),
    INOUT p_accounts_cursor REFCURSOR DEFAULT 'accounts_cursor'
)
LANGUAGE plpgsql
AS $$
BEGIN
    -- Validar que el parámetro no sea nulo
    IF p_identifier IS NULL OR p_identifier = '' THEN
        RAISE EXCEPTION 'El identificador del cliente no puede ser nulo o vacío';
    END IF;
    
    -- Verificar que el cliente existe
    IF NOT EXISTS (SELECT 1 FROM public.client WHERE identifier = p_identifier) THEN
        RAISE EXCEPTION 'No se encontró un cliente con el identificador: %', p_identifier;
    END IF;
    
    -- Abrir el cursor con las cuentas asociadas al cliente
    OPEN p_accounts_cursor FOR
        SELECT 
            a.id,
            a.id_client,
            a.account_number,
            a.current_amount,
            a.created_at
        FROM public.account a
        INNER JOIN public.client c ON a.id_client = c.id
        WHERE c.identifier = p_identifier
        ORDER BY a.created_at DESC;
    
    -- Log de información para debugging
    RAISE NOTICE 'Cuentas del cliente obtenidas exitosamente para el identificador: %', p_identifier;
    
EXCEPTION
    WHEN OTHERS THEN
        -- Cerrar cursor en caso de error
        IF p_accounts_cursor IS NOT NULL THEN
            CLOSE p_accounts_cursor;
        END IF;
        
        -- Re-lanzar el error
        RAISE;
END;
$$;

-- =====================================================
-- COMENTARIOS SOBRE LOS PROCEDIMIENTOS
-- =====================================================
-- 
-- USO DE LOS PROCEDIMIENTOS:
-- 
-- PROCEDIMIENTO 1: Obtener datos del cliente
-- CALL get_client_data('IDENTIFICADOR_DEL_CLIENTE');
-- FETCH ALL FROM client_cursor;
-- CLOSE client_cursor;
-- 
-- PROCEDIMIENTO 2: Obtener cuentas del cliente
-- CALL get_client_accounts('IDENTIFICADOR_DEL_CLIENTE');
-- FETCH ALL FROM accounts_cursor;
-- CLOSE accounts_cursor;
-- 
-- CARACTERÍSTICAS:
-- - Compatible con PostgreSQL 16
-- - Manejo de errores robusto
-- - Validación de parámetros de entrada
-- - Verificación de existencia del cliente
-- - Ordenamiento de cuentas por fecha de creación (más recientes primero)
-- - Logs informativos para debugging
-- - Cada procedimiento maneja un solo cursor
-- 
-- =====================================================
-- EJEMPLO DE EJECUCIÓN EN DBEAVER
-- =====================================================
-- 
-- EJEMPLO 1: Obtener datos del cliente
-- En DBeaver, abre una nueva ventana SQL y ejecuta:
-- 
BEGIN;
    CALL get_client_data('CLI001');
    FETCH ALL FROM client_cursor;
    CLOSE client_cursor;
END;

-- EJEMPLO 2: Obtener cuentas del cliente
-- En DBeaver, abre una nueva ventana SQL y ejecuta:
-- 
BEGIN;
    CALL get_client_accounts('CLI001');
    FETCH ALL FROM accounts_cursor;
    CLOSE accounts_cursor;
END;

-- =====================================================
-- ALTERNATIVA: EJECUCIÓN EN UNA SOLA TRANSACCIÓN
-- =====================================================
-- 
-- En DBeaver, puedes ejecutar ambos procedimientos en una sola transacción:
-- 
BEGIN;

    -- =====================================================
    -- INICIO: Obtener datos del cliente
    -- =====================================================
    CALL get_client_data('CLI001');
    FETCH ALL FROM client_cursor;
    CLOSE client_cursor;
    -- =====================================================
    -- FIN: Datos del cliente obtenidos
    -- =====================================================

    -- =====================================================
    -- INICIO: Obtener cuentas del cliente
    -- =====================================================
    CALL get_client_accounts('CLI001');
    FETCH ALL FROM accounts_cursor;
    CLOSE accounts_cursor;
    -- =====================================================
    -- FIN: Cuentas del cliente obtenidas
    -- =====================================================

COMMIT;

-- =====================================================
-- NOTAS IMPORTANTES PARA DBEAVER:
-- =====================================================
-- 
-- 1. Los cursores se mantienen abiertos durante la sesión
-- 2. Es recomendable cerrar los cursores después de usarlos
-- 3. En DBeaver, puedes ver los resultados en la pestaña "Data"
-- 4. Si obtienes error de cursor no encontrado, verifica que el procedimiento
--    se haya ejecutado correctamente primero
-- 5. Los nombres de los cursores por defecto son: 'client_cursor' y 'accounts_cursor'
-- 6. Cada procedimiento maneja un solo cursor, lo que facilita el manejo
-- 7. Puedes ejecutar los procedimientos de forma independiente o en secuencia
-- 
-- =====================================================
-- VENTAJAS DE PROCEDIMIENTOS SEPARADOS:
-- =====================================================
-- 
-- 1. SIMPLICIDAD: Cada procedimiento maneja un solo cursor
-- 2. REUTILIZACIÓN: Puedes usar cada procedimiento independientemente
-- 3. MANTENIMIENTO: Más fácil de debuggear y mantener
-- 4. FLEXIBILIDAD: Puedes obtener solo datos del cliente o solo cuentas
-- 5. RENDIMIENTO: Mejor control sobre cuándo y qué datos obtener
-- 6. ESCALABILIDAD: Fácil agregar más procedimientos específicos
-- 
-- =====================================================
