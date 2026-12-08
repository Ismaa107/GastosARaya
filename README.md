# Gastos a Raya

Aplicación para gestionar gastos personales: registrar y clasificar gastos, fijar un presupuesto mensual con avisos, ver un resumen del mes con un gráfico por categoría y exportar los gastos a CSV. Cada usuario tiene su cuenta y solo ve sus propios datos.

Proyecto del CFGS Desarrollo de Aplicaciones Multiplataforma (IES Julián Marías, curso 2026-2027).

## Tecnologías

- **Backend:** Java 25 y Spring Boot 4 (API REST con Spring Security y JWT).
- **Base de datos:** PostgreSQL 18, con las tablas creadas por Flyway.
- **Frontend:** React 19 con Vite y Material UI.

## Requisitos

- JDK 25
- PostgreSQL 18
- Node.js 20.19 o superior
- Git

Maven no hace falta: el proyecto trae `mvnw`.

## Instalación

Si un comando cambia entre sistemas, se indican los dos: **Windows** (PowerShell) y **Linux**.

### 1. Descargar el proyecto

```
git clone https://github.com/Ismaa107/GastosARaya.git
```

### 2. Crear la base de datos

Abre la consola de PostgreSQL como administrador:

- Windows: `& "C:\Program Files\PostgreSQL\18\bin\psql.exe" -U postgres`
- Linux: `sudo -u postgres psql`

Y escribe:

```
CREATE ROLE gastos_app WITH LOGIN;
\password gastos_app
CREATE DATABASE gastos_a_raya OWNER gastos_app ENCODING 'UTF8';
CREATE DATABASE gastos_a_raya_test OWNER gastos_app ENCODING 'UTF8';
\q
```

`\password` pide la contraseña del usuario `gastos_app`. La segunda base de datos solo la usan las pruebas.

### 3. Configurar la conexión y la clave

Genera una clave secreta para los tokens:

- Linux: `openssl rand -base64 32`
- Windows:

  ```
  $bytes = New-Object byte[] 32
  $generador = [System.Security.Cryptography.RandomNumberGenerator]::Create()
  $generador.GetBytes($bytes)
  [Convert]::ToBase64String($bytes)
  ```

Crea el archivo `backend/src/main/resources/application-local.properties` con tu contraseña y tu clave:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/gastos_a_raya
spring.datasource.username=gastos_app
spring.datasource.password=CONTRASENA_DE_GASTOS_APP
jwt.clave=CLAVE_GENERADA
```

Este archivo guarda datos privados, por eso está en el `.gitignore`.

### 4. Arrancar el backend

Desde la carpeta `backend`:

- Windows: `.\mvnw.cmd spring-boot:run`
- Linux: `./mvnw spring-boot:run`

La primera vez crea las tablas y carga las categorías y un usuario de prueba. La API queda en `http://localhost:8080/api` y su documentación en `http://localhost:8080/swagger-ui.html`.

### 5. Arrancar el frontend

En otra terminal, desde la carpeta `frontend`:

```
npm install
npm run dev
```

Abre `http://localhost:5173`.

### 6. Usuario de prueba

- Email: `prueba@example.com`
- Contraseña: `Prueba1234`

Tiene gastos de los últimos meses. También puedes crear una cuenta nueva.

## Pruebas

Desde la carpeta `backend`:

- Windows: `.\mvnw.cmd test`
- Linux: `./mvnw test`

Deben pasar los 10 tests (`BUILD SUCCESS`). Comprueban el registro y el inicio de sesión, que sin token no se puede usar la API, que un usuario no puede ver ni modificar los gastos de otro y la validación de los datos.

En `docs/postman` hay una colección de Postman con pruebas de la API. Al importarla, pon `http://localhost:8080/api` en la variable `baseUrl`.

## Problemas frecuentes

- **Windows, `npm` no deja ejecutar scripts:** ejecuta una vez `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`.
- **El backend no arranca:** revisa la contraseña y la clave de `application-local.properties` (la clave debe generarse como en el apartado 3).
- **La web dice que no puede conectar con el servidor:** el backend no está arrancado.
