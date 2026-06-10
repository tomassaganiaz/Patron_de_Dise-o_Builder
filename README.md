# Sistema Bancario - Patrones Builder y Singleton

Trabajo Práctico N°1 – Patrones de Diseño
**Builder y Singleton en un Sistema Bancario**

## Estructura del Proyecto

```
src/main/java/
├── builder/                  # Patrón Builder
│   ├── TipoCuenta.java       # Enum: CAJA_AHORRO, CUENTA_CORRIENTE
│   ├── Moneda.java           # Enum: ARS, USD
│   ├── CuentaBancaria.java   # Producto final (inmutable)
│   ├── CuentaBancariaBuilder.java  # Builder con fluent API
│   └── Director.java         # Configuraciones predefinidas (bonus)
├── singleton/                # Patrón Singleton
│   ├── ILogger.java          # Interface (DIP - SOLID)
│   ├── Logger.java           # Singleton del sistema de auditoría
│   ├── LoginService.java     # Servicio consumidor
│   ├── TransferService.java  # Servicio consumidor
│   └── AccountService.java   # Servicio consumidor
├── database/
│   └── DatabaseManager.java  # Singleton de conexión PostgreSQL
├── resources/
│   └── schema.sql            # Esquema SQL de la base de datos
└── Main.java                 # Punto de entrada
```

## Requisitos

| Herramienta  | Versión |
|-------------|---------|
| Java        | 11+     |
| Maven       | 3.8+    |
| Docker      | 24+     |
| Docker Compose | 2.20+ |

## Cómo ejecutar

### Opción 1: Solo Java (sin base de datos)

```bash
# Compilar
javac -d out -encoding UTF-8 src/main/java/builder/*.java src/main/java/singleton/*.java src/main/java/database/*.java src/main/java/Main.java

# Ejecutar
java -cp out Main
```

### Opción 2: Maven (con base de datos local)

```bash
# Compilar y empaquetar
mvn clean package

# Ejecutar (requiere PostgreSQL en local)
java -jar target/sistema-bancario-1.0.0.jar
```

> Nota: si no hay PostgreSQL disponible, la aplicación corre igual
> y muestra una advertencia en consola.

### Opción 3: Docker (recomendado)

```bash
# Construir y ejecutar todo (app + PostgreSQL)
docker-compose up --build

# Para ver solo los logs de la aplicación
docker-compose logs -f app
```

Esto levanta:
- **PostgreSQL 16** en `localhost:5432` (usuario: `bancouser`, password: `bancopass`, db: `bancodb`)
- **App Java** que se conecta automáticamente y ejecuta los casos de prueba

## Patrones implementados

### Builder (Parte A)

**Problema:** La creación de `CuentaBancaria` requiere ~8 parámetros, la mayoría opcionales.
Un constructor telescópico sería ilegible e inmantenible.

**Solución:** `CuentaBancariaBuilder` con fluent API:

```java
CuentaBancaria cuenta = new CuentaBancariaBuilder("Juan", "12345678",
        TipoCuenta.CAJA_AHORRO, Moneda.ARS)
    .conTarjetaDebito(true)
    .conHomeBanking(true)
    .build();
```

### Singleton (Parte B)

**Problema:** Múltiples servicios necesitan registrar eventos en un mismo archivo
de auditoría. Sin Singleton podrían crearse múltiples instancias compitiendo por
el mismo recurso.

**Solución:** `Logger` con eager initialization + interfaz `ILogger`:

```java
ILogger logger = Logger.getInstance();
logger.log("Evento registrado");
```

## Persistencia

| Medio       | Archivo/DB                                       |
|-------------|--------------------------------------------------|
| Archivo     | `auditoria.log` (en el directorio de trabajo)    |
| PostgreSQL  | Tablas `cuentas` y `logs_auditoria`              |

## Principios SOLID aplicados

| Principio | Implementación |
|-----------|---------------|
| **S** (SRP) | Cada clase tiene una única responsabilidad |
| **O** (OCP) | Enums extensibles, Builder permite nuevos campos sin modificar producto |
| **L** (LSP) | No aplica (no hay herencia) |
| **I** (ISP) | `ILogger` con un único método `log()` |
| **D** (DIP) | Servicios dependen de `ILogger`, no de `Logger` concreto |

## Verificación de Singleton

Cada ejecución imprime los `hashCode()` del Logger desde todos los servicios.
Todas las referencias deben mostrar el **mismo valor numérico**, demostrando
que existe una única instancia compartida.
