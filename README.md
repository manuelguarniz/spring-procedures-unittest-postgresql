# Spring Boot Test Concepts

Proyecto base de Spring Boot 3.5.4 con Java 17, JUnit 5, Mockito y Maven.

## Tecnologías utilizadas

- **Java 17**
- **Spring Boot 3.5.4**
- **Maven**
- **JUnit 5**
- **Mockito**
- **PostgreSQL 16**
- **Spring Data JPA**
- **Jakarta Persistence (EntityManager)**

## Estructura del proyecto

```
src/
├── main/
│   ├── java/
│   │   └── com/example/
│   │       ├── Application.java              # Clase principal Spring Boot
│   │       ├── controller/
│   │       │   ├── HealthController.java     # Controlador REST general
│   │       │   └── ClientController.java     # Controlador de clientes
│   │       ├── entity/
│   │       │   ├── Client.java               # Entidad JPA del cliente
│   │       │   └── Account.java              # Entidad JPA de la cuenta
│   │       ├── dto/
│   │       │   ├── ClientDTO.java            # DTO para datos del cliente
│   │       │   ├── AccountDTO.java           # DTO para datos de la cuenta
│   │       │   └── ClientWithAccountsDTO.java # DTO consolidado
│   │       ├── repository/
│   │       │   ├── ClientRepository.java     # Repositorio JPA estándar
│   │       │   └── CustomClientRepository.java # Repositorio personalizado con EntityManager
│   │       └── service/
│   │           ├── ClientService.java        # Interfaz del servicio
│   │           └── impl/
│   │               └── ClientServiceImpl.java # Implementación del servicio
│   ├── resources/
│   │   └── application.properties        # Configuración
│   └── test/
│       └── java/
│           └── com/example/
│               ├── ApplicationIntegrationTest.java     # Pruebas de integración
│               └── controller/
│                   └── HealthControllerTest.java # Pruebas unitarias
├── scripts/
│   ├── ddl.sql                      # Script de creación de tablas
│   ├── stored_procedure.sql         # Procedimientos almacenados
│   └── setup_database.sql           # Script de configuración de BD
├── pom.xml                          # Configuración Maven
├── README.md                        # Documentación
└── ./mvn                           # Script Maven incluido
```

## Arquitectura del proyecto

### **Capa de Repositorio:**
- **`ClientRepository`**: Extiende `JpaRepository` para operaciones CRUD estándar
- **`CustomClientRepository`**: Implementa lógica personalizada usando `EntityManager` para llamar procedimientos almacenados

### **Capa de Servicio:**
- **`ClientService`**: Define la interfaz con métodos para obtener cliente, cuentas o ambos
- **`ClientServiceImpl`**: Implementa la lógica de negocio y consolida datos de múltiples procedimientos

### **Capa de Controlador:**
- **`HealthController`**: Endpoints de salud general
- **`ClientController`**: Endpoints específicos para operaciones de clientes

### **Patrón de Diseño:**
- **Separación de Responsabilidades**: Cada capa tiene una responsabilidad específica
- **Inyección de Dependencias**: Uso de `@Autowired` para inyección de dependencias
- **Transaccionalidad**: Uso de `@Transactional` en la capa de servicio
- **Manejo de Errores**: Validación y manejo de excepciones en cada capa

## Endpoints disponibles

- **GET** `/api/health` - Endpoint de salud que responde con "OK"
- **GET** `/api/clients/{identifier}` - Obtiene solo datos del cliente usando procedimiento almacenado
- **GET** `/api/clients/{identifier}/accounts` - Obtiene cliente y cuentas usando procedimientos almacenados separados
- **GET** `/api/clients/{identifier}/accounts-only` - Obtiene solo las cuentas del cliente usando procedimiento almacenado
- **GET** `/api/clients/health` - Health check del controlador de clientes

## Cómo ejecutar

### Prerrequisitos
- Java 17 o superior
- Maven 3.6 o superior (incluido en el proyecto)
- PostgreSQL 16 o superior

### Configuración de Base de Datos
1. **Crear base de datos**: `CREATE DATABASE spring_boot_test_db;`
2. **Ejecutar DDL**: Ejecutar `scripts/ddl.sql` para crear las tablas
3. **Ejecutar procedimientos**: Ejecutar `scripts/stored_procedure.sql` para crear los procedimientos almacenados separados
4. **Configurar credenciales**: Verificar `src/main/resources/application.properties`

### Compilar y ejecutar
```bash
# Compilar el proyecto
./mvn clean compile

# Ejecutar las pruebas
./mvn test

# Ejecutar la aplicación
./mvn spring-boot:run
```

### Ejecutar con JAR
```bash
# Crear JAR ejecutable
./mvn clean package

# Ejecutar JAR
java -jar target/spring-boot-test-concepts-1.0.0.jar
```

## Pruebas

El proyecto incluye:

1. **Pruebas unitarias** (`HealthControllerTest.java`) - Prueban la lógica del controlador de forma aislada
2. **Pruebas de integración** (`ApplicationIntegrationTest.java`) - Prueban el endpoint completo con MockMvc

### Ejecutar solo las pruebas
```bash
./mvn test
```

## Acceso a la aplicación

Una vez ejecutada, la aplicación estará disponible en:
- **URL local**: http://localhost:8080
- **Endpoint de salud**: http://localhost:8080/api/health

## Comandos Maven útiles

```bash
./mvn clean           # Limpiar directorio target
./mvn compile         # Compilar código fuente
./mvn test           # Ejecutar pruebas
./mvn package        # Crear JAR
./mvn spring-boot:run # Ejecutar aplicación
./mvn dependency:tree # Ver árbol de dependencias
```

## 📊 **Análisis de Cobertura con JaCoCo**

### **¿Qué es JaCoCo?**
JaCoCo (Java Code Coverage Library) es una herramienta gratuita para medir la cobertura de código Java. Proporciona información detallada sobre qué líneas, ramas y métodos de tu código han sido ejecutados durante los tests.

### **Ejecutar Análisis de Cobertura:**

#### **Opción 1: Scripts Automatizados (Recomendado)**
```bash
# En macOS/Linux:
./scripts/run-coverage.sh

# En Windows:
scripts\run-coverage.bat
```

#### **Opción 2: Comandos Maven Manuales**
```bash
# Ejecutar tests con cobertura
./mvn clean test jacoco:report

# Verificar cobertura mínima
./mvn jacoco:check

# Solo generar reporte (si ya ejecutaste tests)
./mvn jacoco:report
```

### **Requisitos de Cobertura Mínima:**
- **Líneas de código**: 80%
- **Ramas (condicionales)**: 70%
- **Métodos**: 85%
- **Clases**: 90%

### **Reportes Generados:**
- **HTML**: `target/coverage-reports/jacoco-html/index.html` (Visual)
- **XML**: `target/coverage-reports/jacoco.xml` (Integración CI/CD)
- **CSV**: `target/coverage-reports/jacoco.csv` (Análisis de datos)
- **Exec**: `target/coverage-reports/jacoco.exec` (Datos brutos)

### **Interpretar el Reporte:**
- **🟢 Verde**: Código completamente cubierto
- **🟡 Amarillo**: Código parcialmente cubierto
- **🔴 Rojo**: Código no cubierto
- **⚪ Gris**: Código excluido del análisis

### **Clases Excluidas del Análisis:**
- DTOs y entidades (solo getters/setters)
- Clases de configuración
- Clases de utilidad
- Clases de test
- Recursos estáticos

### **Comandos de Cobertura:**
```bash
./mvn jacoco:prepare-agent  # Preparar agente JaCoCo
./mvn test jacoco:report    # Ejecutar tests y generar reporte
./mvn jacoco:check          # Verificar cobertura mínima
./mvn jacoco:merge          # Combinar múltiples reportes
```
