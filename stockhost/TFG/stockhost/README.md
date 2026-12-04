# StockHost – Incremento 1

Gestión de inventario de productos perecederos para hostelería.
Proyecto Intermodular · CFGS Desarrollo de Aplicaciones Multiplataforma (DAM) · CESUR
Alumno: Juan José Martínez Bernal

Este incremento incluye:

- **Servidor** (`backend/`): API REST en Java 21 + Spring Boot 3.5 + PostgreSQL, con inicio de sesión por token JWT y permisos por rol.
- **App Android** (`android/`): Java, con inicio de sesión, menú principal y gestión de productos y proveedores (listado, búsqueda, alta, edición, baja y consulta).
- **Documentación técnica** (`docs/`): modelo de datos completo del proyecto en SQL y colección de Postman para probar la API.

```
stockhost/
├── backend/                  Servidor Spring Boot (Maven)
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/stockhost/
│       │   ├── config/       Seguridad y datos de demostración
│       │   ├── controller/   Endpoints REST
│       │   ├── dto/          Objetos de entrada y salida de la API
│       │   ├── exception/    Errores y su traducción a HTTP
│       │   ├── model/        Entidades JPA (tablas)
│       │   ├── repository/   Acceso a datos (Spring Data JPA)
│       │   ├── security/     Generación y validación de tokens JWT
│       │   └── service/      Lógica de negocio
│       ├── main/resources/application.properties
│       └── test/java/        Pruebas unitarias (JUnit 5 + Mockito)
├── android/                  App Android (Gradle)
│   └── app/src/main/
│       ├── java/com/stockhost/app/
│       │   ├── api/          Cliente Retrofit y llamadas a la API
│       │   ├── model/        Clases de datos
│       │   ├── ui/           Pantallas (Activities) y adaptador de listas
│       │   └── util/         Sesión, formatos, utilidades
│       └── res/              Layouts, textos, colores, tema
└── docs/
    ├── modelo_datos.sql                 Modelo de datos completo (todos los incrementos)
    └── StockHost.postman_collection.json
```

---

## 1. Requisitos

Probado para desarrollar en macOS (MacBook con Apple Silicon):

| Herramienta | Para qué |
|---|---|
| JDK 21 (p. ej. Eclipse Temurin 21) | Compilar y ejecutar el servidor |
| IntelliJ IDEA Community | Abrir y ejecutar el servidor (trae Maven integrado) |
| PostgreSQL 16 o superior (recomendado: Postgres.app) | Base de datos |
| Android Studio | Abrir y ejecutar la app (trae su propio JDK y Gradle) |
| Postman (opcional) | Probar la API sin la app |

## 2. Preparar la base de datos

Con Postgres.app arrancado, abrir la Terminal y ejecutar:

```bash
psql postgres
```

Dentro de `psql`:

```sql
CREATE USER stockhost WITH PASSWORD 'stockhost';
CREATE DATABASE stockhost OWNER stockhost;
\q
```

No hace falta crear tablas: el servidor las crea al arrancar a partir de las entidades JPA.

## 3. Arrancar el servidor

**Opción A – IntelliJ IDEA**

1. *File → Open* y seleccionar la carpeta `backend`.
2. Esperar a que descargue las dependencias de Maven.
3. Abrir `StockHostApplication.java` y pulsar ▶ *Run*.

**Opción B – Terminal** (con Maven instalado: `brew install maven`)

```bash
cd backend
mvn spring-boot:run
```

El servidor queda en `http://localhost:8080`. La primera vez carga datos de demostración:
un local (*Bar La Plaza*), 8 categorías, 2 proveedores, 7 productos y estos usuarios
(contraseña **demo1234** para todos):

| Email | Rol | Qué puede hacer |
|---|---|---|
| propietario@stockhost.es | Propietario | Todo |
| encargado@stockhost.es | Encargado | Consultar, crear, modificar y eliminar productos y proveedores |
| empleado@stockhost.es | Empleado | Solo consultar |

Si la base de datos o el usuario son distintos, se pueden indicar con las variables de entorno
`DB_URL`, `DB_USER` y `DB_PASSWORD`.

**Ejecutar las pruebas unitarias:** en IntelliJ, clic derecho sobre `src/test/java` → *Run 'All Tests'*,
o en la Terminal `mvn test`. No necesitan base de datos.

## 4. Arrancar la app Android

1. Con el servidor ya arrancado, abrir Android Studio → *Open* → carpeta `android`.
2. Esperar a que termine la sincronización de Gradle (la primera vez tarda varios minutos).
   Si Android Studio propone actualizar el plugin de Gradle (AGP), se puede aceptar.
3. Crear un emulador en *Device Manager*: por ejemplo **Pixel 6**, imagen **arm64** de Android 14 o 15,
   con 2 GB de RAM.
4. Pulsar ▶ *Run 'app'*.
5. Entrar con uno de los usuarios de la tabla anterior.

La app se conecta a `http://10.0.2.2:8080/`, que es la dirección del Mac vista desde el emulador.

**Para usar un móvil Android físico** (misma wifi que el Mac):

1. Averiguar la IP del Mac: *Ajustes del Sistema → Wi‑Fi → Detalles* (p. ej. `192.168.1.50`).
2. En `android/app/build.gradle`, cambiar `API_URL` por `"\"http://192.168.1.50:8080/\""`.
3. En `android/app/src/main/res/xml/network_security_config.xml`, añadir `<domain includeSubdomains="false">192.168.1.50</domain>`.

**Consejo con 8 GB de RAM:** mientras se usa el emulador, arrancar el servidor desde la Terminal
(`mvn spring-boot:run`) y cerrar IntelliJ.

## 5. Probar la API con Postman

Importar `docs/StockHost.postman_collection.json`. Ejecutar primero **Login (encargado)**:
el token se guarda automáticamente y lo usan el resto de peticiones.

## 6. Endpoints del Incremento 1

| Método | Ruta | Roles |
|---|---|---|
| POST | /api/auth/login | Público |
| GET | /api/categorias | Todos |
| GET | /api/unidades | Todos |
| GET | /api/productos?q=texto | Todos |
| GET | /api/productos/{id} | Todos |
| POST | /api/productos | Propietario, Encargado |
| PUT | /api/productos/{id} | Propietario, Encargado |
| DELETE | /api/productos/{id} | Propietario, Encargado |
| GET | /api/proveedores | Todos |
| GET | /api/proveedores/{id} | Todos |
| POST | /api/proveedores | Propietario, Encargado |
| PUT | /api/proveedores/{id} | Propietario, Encargado |
| DELETE | /api/proveedores/{id} | Propietario, Encargado |

Todas las rutas salvo el login requieren la cabecera `Authorization: Bearer <token>`.

## 7. Problemas frecuentes

| Problema | Solución |
|---|---|
| La app dice "No se puede conectar con el servidor" | Comprobar que el servidor está arrancado y que se usa el emulador (10.0.2.2). En móvil físico, revisar la IP y la configuración de red del punto 4. |
| El servidor no arranca: *Connection refused* a PostgreSQL | Arrancar Postgres.app y comprobar que existe la base de datos `stockhost` (punto 2). |
| El servidor no arranca: *password authentication failed* | El usuario o la contraseña de PostgreSQL no coinciden con `application.properties`. |
| Error 401 en Postman | Ejecutar antes la petición de login; el token caduca a las 8 horas. |
| Error 403 al crear un producto | El usuario conectado es *empleado*: solo puede consultar. |
