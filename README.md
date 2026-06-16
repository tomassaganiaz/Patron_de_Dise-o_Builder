# Sistema Bancario - Patrones Builder y Singleton

Trabajo Practico Ndeg 1 - Patrones de Diseno

## Que hace la aplicacion

Sistema bancario que demuestra dos patrones de diseno del libro *Design Patterns* (GoF):

| Parte | Patron | Funcionalidad |
|-------|--------|--------------|
| **A** | **Builder** | Crear cuentas bancarias sin constructores monstruosos. El `CuentaBancariaBuilder` permite configurar una cuenta paso a paso con una API fluida (encadenada) y un `Director` que provee configuraciones predefinidas. |
| **B** | **Singleton** | Sistema de auditoria (logs) compartido por todos los servicios. `Logger` garantiza una unica instancia durante toda la ejecucion, evitando que cada servicio cree su propio logger. |

Ademas implementa **Chain of Responsibility**: los mensajes de log pasan por una cadena de handlers (consola -> archivo -> base de datos), cada uno con una unica responsabilidad.

## Estructura del proyecto

```
src/main/java/
├── builder/
│   ├── TipoCuenta.java              # Enum: CAJA_AHORRO, CUENTA_CORRIENTE
│   ├── Moneda.java                  # Enum: ARS, USD
│   ├── CuentaBancaria.java          # Producto (inmutable, constructor paquete-privado)
│   ├── CuentaBancariaBuilder.java   # Builder con fluent API y validaciones
│   └── Director.java                # Configuraciones predefinidas (GoF clasico)
├── singleton/
│   ├── ILogger.java                 # Interfaz (DIP - los servicios dependen de esto)
│   ├── Logger.java                  # Singleton (eager initialization, thread-safe)
│   ├── LogHandler.java              # Template Method para Chain of Responsibility
│   ├── ConsoleLogHandler.java       # Escribe en consola
│   ├── FileLogHandler.java          # Persiste en auditoria.log
│   ├── DatabaseLogHandler.java      # Persiste en PostgreSQL
│   ├── BaseService.java             # Clase base que obtiene el Logger
│   ├── LoginService.java            # Servicio de inicio/cierre de sesion
│   ├── TransferService.java         # Servicio de transferencias
│   └── AccountService.java          # Servicio de consulta de saldo
├── database/
│   └── DatabaseManager.java         # Singleton para PostgreSQL (double-checked locking)
└── Main.java                        # Punto de entrada que demuestra todo
```

## Requisitos

| Herramienta | Version minima |
|-------------|---------------|
| Java JDK    | 11+           |
| Maven       | 3.8+ (opcional) |
| Docker      | 24+ (opcional, para PostgreSQL) |

## Como compilar y ejecutar

### Opcion 1: Solo Java (sin Maven, sin Docker)

No requiere nada mas que el JDK instalado.

```bash
# Compilar (desde la raiz del proyecto - donde esta pom.xml)
javac -encoding UTF-8 -d out src/main/java/builder/*.java src/main/java/singleton/*.java src/main/java/database/*.java src/main/java/Main.java

# Ejecutar
java -cp out Main
```

La base de datos es opcional: si no hay PostgreSQL corriendo, la aplicacion sigue funcionando y muestra las cuentas y logs en consola y archivo.

### Opcion 2: Con Maven

```bash
# Compilar, correr tests y empaquetar JAR
mvn clean package

# Ejecutar el JAR generado
java -jar target/sistema-bancario-1.0.0.jar

# Solo correr tests
mvn test
```

### Opcion 3: Con Docker (app + PostgreSQL)

```bash
# Levanta PostgreSQL 16 y la aplicacion
docker-compose up --build

# Ver solo los logs de la app
docker-compose logs -f app
```

## Como testear manualmente

La clase `Main.java` ejecuta automaticamente todos los casos de prueba al iniciar. No hace falta pasar argumentos ni configurar nada.

### Parte A - Patron Builder

El programa construye y muestra 5 cuentas distintas:

| Cuenta | Tipo | Moneda | Debito | Chequera | Home Banking | Limite |
|--------|------|--------|--------|----------|-------------|--------|
| Juan Perez (manual) | Caja de Ahorro | ARS | Si | No | Si | $100.000 |
| Maria Gonzalez (manual) | Cuenta Corriente | USD | Si | Si | Si | $2.000.000 |
| Carlos Lopez (Director) | Caja de Ahorro | ARS | Si | No | Si | $100.000 |
| Ana Martinez (Director) | Cuenta Corriente | USD | Si | Si | Si | $2.000.000 |
| Empresa SA (Director) | Cuenta Corriente | ARS | Si | Si | Si | $5.000.000 |

#### Probar tus propias configuraciones

Edita `Main.java` y agrega algo como:

```java
// Cuenta personalizada
CuentaBancaria miCuenta = new CuentaBancariaBuilder("Tu Nombre", "40123456",
        TipoCuenta.CAJA_AHORRO, Moneda.ARS)
    .conTarjetaDebito(true)
    .conHomeBanking(true)
    .conLimiteExtraccion(150000.0)
    .build();
miCuenta.mostrarDatos();
```

Tambien podes usar el `Director` para construir configuraciones rapidamente:

```java
Director director = new Director();
director.construirCuentaBasica("Juan", "12345678").mostrarDatos();
director.construirCuentaPremium("Ana", "27123456").mostrarDatos();
director.construirCuentaEmpresarial("Corp SA", "30567890123").mostrarDatos();
```

### Parte B - Patron Singleton

El programa ejecuta este flujo de eventos:

```
LoginService  -> "Usuario fede inicio sesion"
TransferService -> "Transferencia realizada por $50.000"
AccountService -> "Consulta de saldo realizada"
LoginService  -> "Usuario fede cerro sesion"
```

#### Verificar que hay una unica instancia

Al final de la ejecucion, el programa imprime los `hashCode` del Logger obtenido desde distintos lugares:

```
Logger.getInstance()         hashCode: 935044096
Logger.getInstance() (2da)   hashCode: 935044096
LoginService.getLogger()     hashCode: 935044096
TransferService.getLogger()  hashCode: 935044096
AccountService.getLogger()   hashCode: 935044096

Todas las referencias apuntan a la misma instancia? SI - Singleton correcto
```

Si todos los numeros son iguales, el patron Singleton funciona correctamente.

### Salida en archivo

El `FileLogHandler` escribe los eventos en `auditoria.log` en el directorio de trabajo:

```bash
cat auditoria.log
```

Cada ejecucion agrega lineas al final del archivo (sin sobrescribir).

### Base de datos (opcional)

Si PostgreSQL esta disponible, los eventos y cuentas se persisten en las tablas `logs_auditoria` y `cuentas`. Sin BD, la aplicacion muestra:

```
[DB] No se pudo conectar a PostgreSQL: ...
[DB] La aplicacion continuara sin persistencia en base de datos.
```

Y sigue funcionando normalmente con consola y archivo.

## Que valida cada test

### Tests del Builder (`CuentaBancariaBuilderTest`)

| Test | Que verifica |
|------|-------------|
| `debeCrearCuentaConDatosValidos` | Construccion basica exitosa |
| `debeLanzarExcepcionSiTitularEsNull` | Rechaza titular null |
| `debeLanzarExcepcionSiTitularEstaVacio` | Rechaza titular vacio |
| `debeLanzarExcepcionSiDniEsNull` | Rechaza DNI null |
| `debeLanzarExcepcionSiDniTieneLetras` | DNI solo acepta digitos |
| `debeLanzarExcepcionSiTipoCuentaEsNull` | Rechaza tipo cuenta null |
| `debeLanzarExcepcionSiMonedaEsNull` | Rechaza moneda null |
| `debeLanzarExcepcionSiLimiteEsCero` | Rechaza limite 0 |
| `debeLanzarExcepcionSiLimiteEsNegativo` | Rechaza limite negativo |
| `debeAplicarLimitePersonalizado` | Limite personalizado se asigna bien |
| `debeTenerValorPorDefectoParaOpcionales` | Opcionales tienen defaults correctos |
| `debeConfigurarServiciosOpcionales` | Servicios opcionales se activan bien |
| `debePoderReiniciarElBuilder` | `reiniciar()` permite reusar el builder |
| `cuentaEsInmutable` | El producto es inmutable |
| `buildSinDatosObligatoriosDebeLanzarExcepcion` | `build()` valida campos obligatorios |
| `buildConDatosParcialesDebeLanzarExcepcion` | Con `reiniciar()` previo, `build()` funciona |

### Tests del Singleton (`LoggerSingletonTest`, `ServicesTest`)

| Test | Que verifica |
|------|-------------|
| `getInstanceSiempreRetornaLaMismaInstancia` | Misma instancia en dos llamadas |
| `noSePuedeInstanciarConNew` | Constructor es privado |
| `loggerImplementaILogger` | Cumple la interfaz |
| `logNoLanzaExcepciones` | No hay errores al loguear |
| `serviciosUsanMismaInstanciaDeLogger` | Todos los servicios comparten el mismo Logger |
| `loginServiceDebeExtenderBaseService` | LoginService hereda de BaseService |
| `iniciarSesionEscribeEnConsola` | El log del login aparece en System.out |
| `cerrarSesionEscribeEnConsola` | El log del cierre aparece en System.out |

## Principios SOLID aplicados

| Principio | Como se cumple |
|-----------|---------------|
| **S** (SRP) | Cada handler de log tiene una sola responsabilidad (consola, archivo, BD). Los servicios solo tienen logica de negocio. |
| **O** (OCP) | Agregar un nuevo tipo de cuenta o moneda es agregar una constante al enum. Agregar un nuevo medio de log es crear un nuevo handler. |
| **L** (LSP) | `BaseService` puede ser reemplazada por cualquier subclase sin romper el sistema. |
| **I** (ISP) | `ILogger` expone un solo metodo: `log()`. Nadie depende de metodos que no usa. |
| **D** (DIP) | `LoginService`, `TransferService` y `AccountService` dependen de la interfaz `ILogger`, no de `Logger` concreto. |
