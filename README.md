# Gestión Tienda (Store RNV)

Monorepo fullstack para la gestión de una tienda online: catálogo, carrito, pedidos y autenticación con roles.

| Módulo | Carpeta | Stack | Puerto |
|--------|---------|-------|--------|
| Backend | `demo/` | Java 21, Spring Boot 4, PostgreSQL, JWT | `8081` |
| Frontend | `store-rnv/` | Angular 21, Tailwind CSS | `4200` |

**Repositorio:** [hrrobinsonnolasco/Gesti-n-Tienda](https://github.com/hrrobinsonnolasco/Gesti-n-Tienda)

## Requisitos previos

- Java 21
- Maven (o usar `./mvnw` incluido en `demo/`)
- Node.js y npm
- PostgreSQL en ejecución

## Base de datos

Crear la base de datos antes de levantar el backend:

```sql
CREATE DATABASE prueba;
```

La configuración por defecto está en `demo/src/main/resources/application.properties`:

| Parámetro | Valor por defecto |
|-----------|-------------------|
| Host | `localhost:5432` |
| Base de datos | `prueba` |
| Usuario | `postgres` |
| Contraseña | `123` |

> Ajusta usuario y contraseña según tu entorno local.

## Arrancar el backend

```bash
cd demo
./mvnw spring-boot:run
```

En Windows:

```bash
cd demo
mvnw.cmd spring-boot:run
```

- API base: `http://localhost:8081/api/v1`
- Swagger UI: `http://localhost:8081/swagger-ui/index.html`

## Arrancar el frontend

```bash
cd store-rnv
npm install
npm start
```

- App: `http://localhost:4200`
- La URL de la API está en `store-rnv/src/app/core/config/api.config.ts` (`http://localhost:8081/api/v1`)

## Estructura del proyecto

```text
servicios/
├── demo/           # API REST (Spring Boot)
│   └── src/main/java/com/Api/demo/
│       ├── auth/           # Login, registro, JWT
│       └── controller/     # Productos, categorías, carrito, pedidos, usuarios
├── store-rnv/      # Interfaz web (Angular)
│   └── src/app/
│       ├── features/catalog/   # Catálogo y pedidos
│       └── features/iam/       # Autenticación
├── QA-checklist.md # Pruebas manuales del flujo completo
└── README.md
```

## Endpoints principales

| Recurso | Ruta |
|---------|------|
| Autenticación | `/api/v1/auth` |
| Productos | `/api/v1/productos` |
| Categorías | `/api/v1/categorias` |
| Carrito | `/api/v1/carrito` |
| Pedidos | `/api/v1/pedidos` |
| Usuarios | `/api/v1/usuarios` |

## Roles

- **ADMIN** — gestión de catálogo, pedidos y usuarios
- **CLIENTE** — compras, carrito y pedidos propios

## Pruebas

**Backend:**

```bash
cd demo
./mvnw test
```

**Frontend:**

```bash
cd store-rnv
npm test
```

Para QA manual, usar `QA-checklist.md`.

## Flujo de trabajo con Git

```bash
# Desde la raíz del monorepo
git status
git add .
git commit -m "Descripción del cambio"
git push
```

> No crear archivos llamados `nul`, `con` o `prn` en Windows: son nombres reservados del sistema y Git no puede indexarlos.

## Próximos pasos

- [ ] Conectar el repositorio con Linear
- [ ] Variables de entorno para credenciales (no commitear secretos)
- [ ] Documentar usuarios de prueba en `QA-checklist.md`
- [ ] Pipeline CI para tests de backend y frontend
