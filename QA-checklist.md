# Store RNV — Checklist QA

**Proyecto:** Store RNV  
**Fecha:** ___________  
**Tester:** ___________  
**Versión / rama:** ___________  

**Entorno:**

- PostgreSQL `prueba` activo
- API: [http://localhost:8081](http://localhost:8081)
- Front: [http://localhost:4200](http://localhost:4200)
- Swagger: [http://localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)

**Usuarios de prueba:**


| Rol     | Email | Password | Notas |
| ------- | ----- | -------- | ----- |
| ADMIN   |       |          |       |
| CLIENTE |       |          |       |


---

## 1. Autenticación


| ID      | Prueba                    | Pasos                          | Esperado                | ✅/❌ | Notas |
| ------- | ------------------------- | ------------------------------ | ----------------------- | --- | ----- |
| AUTH-01 | Login ADMIN OK            | POST `/auth/login` o UI login  | 200, token, rol ADMIN   |     |       |
| AUTH-02 | Login CLIENTE OK          | Igual con usuario CLIENTE      | 200, token, rol CLIENTE |     |       |
| AUTH-03 | Login password incorrecto | Password mal                   | Error 4xx, sin token    |     |       |
| AUTH-04 | Register nuevo CLIENTE    | POST `/auth/register`          | 201, rol CLIENTE        |     |       |
| AUTH-05 | Register email duplicado  | Mismo email otra vez           | Error                   |     |       |
| AUTH-06 | GET sin token             | GET `/productos` sin Authorize | 401 o 403               |     |       |
| AUTH-07 | Logout UI                 | Cerrar sesión                  | Redirige a `/login`     |     |       |


---

## 2. Seguridad y roles (API — Swagger)

**Token:** Authorize → pegar JWT del login.


| ID     | Prueba          | Método | Ruta                     | Token   | Esperado | ✅/❌ | Notas |
| ------ | --------------- | ------ | ------------------------ | ------- | -------- | --- | ----- |
| SEC-01 | GET productos   | GET    | `/api/v1/productos`      | CLIENTE | 200      |     |       |
| SEC-02 | POST categoría  | POST   | `/api/v1/categorias`     | CLIENTE | 403      |     |       |
| SEC-03 | POST categoría  | POST   | `/api/v1/categorias`     | ADMIN   | 201      |     |       |
| SEC-04 | DELETE producto | DELETE | `/api/v1/productos/{id}` | CLIENTE | 403      |     |       |
| SEC-05 | DELETE producto | DELETE | `/api/v1/productos/{id}` | ADMIN   | 200/204  |     |       |


---

## 3. Panel ADMIN (UI)

Login como **ADMIN**.


| ID     | Prueba                    | Pasos                        | Esperado                         | ✅/❌ | Notas |
| ------ | ------------------------- | ---------------------------- | -------------------------------- | --- | ----- |
| ADM-01 | Redirect tras login       | Login                        | Va a `/usuarios` o home ADMIN    |     |       |
| ADM-02 | Gestión usuarios          | `/usuarios`                  | Lista carga, CRUD si aplica      |     |       |
| ADM-03 | Gestión productos         | `/productos`                 | Tablas + crear/editar            |     |       |
| ADM-04 | Todos los pedidos         | `/pedidos`                   | Lista pedidos de la tienda       |     |       |
| ADM-05 | Detalle pedido ADMIN      | Ver detalle en `/pedidos`    | Líneas + email cliente           |     |       |
| ADM-06 | CLIENTE no entra usuarios | URL `/usuarios` como CLIENTE | Redirige (adminGuard)            |     |       |
| ADM-07 | Header                    | Revisar barra superior       | Texto «Administración de tienda» |     |       |


---

## 4. Tienda y carrito (CLIENTE — UI)

Login como **CLIENTE** (ventana incógnito recomendada).


| ID     | Prueba              | Pasos               | Esperado                                | ✅/❌ | Notas |
| ------ | ------------------- | ------------------- | --------------------------------------- | --- | ----- |
| CLI-01 | Redirect tras login | Login               | Va a `/tienda`                          |     |       |
| CLI-02 | Listar productos    | `/tienda`           | Grid productos activos                  |     |       |
| CLI-03 | Filtro categoría    | Clic en categoría   | Filtra productos                        |     |       |
| CLI-04 | Agregar al carrito  | Botón en producto   | Mensaje éxito + enlace carrito          |     |       |
| CLI-05 | Ver carrito         | `/carrito`          | Ítems y total correctos                 |     |       |
| CLI-06 | Cambiar cantidad    | +/- en carrito      | Actualiza total                         |     |       |
| CLI-07 | Carrito vacío       | Sin ítems           | Botones confirmar/vaciar deshabilitados |     |       |
| CLI-08 | Confirmar pedido    | Confirmar → aceptar | Redirige `/mis-pedidos`                 |     |       |
| CLI-09 | Carrito tras pedido | `/carrito`          | Vacío                                   |     |       |
| CLI-10 | Mis pedidos         | `/mis-pedidos`      | Aparece pedido #ID                      |     |       |
| CLI-11 | Detalle pedido      | Ver detalle         | Líneas, precios, subtotales             |     |       |
| CLI-12 | Header CLIENTE      | Barra superior      | «Tienda en línea»                       |     |       |
| CLI-13 | Menú móvil          | F12 responsive      | Tienda, Carrito, Mis pedidos            |     |       |


---

## 5. Pedidos (API — Swagger)


| ID     | Prueba        | Pasos                               | Token   | Esperado                 | ✅/❌ | Notas |
| ------ | ------------- | ----------------------------------- | ------- | ------------------------ | --- | ----- |
| PED-01 | Checkout      | Carrito con ítems → POST `/pedidos` | CLIENTE | 201, body con id y items |     |       |
| PED-02 | Carrito vacío | POST `/pedidos` sin ítems           | CLIENTE | 400 error                |     |       |
| PED-03 | Mis pedidos   | GET `/pedidos/mios`                 | CLIENTE | 200, lista               |     |       |
| PED-04 | Detalle       | GET `/pedidos/{id}`                 | CLIENTE | 200, líneas              |     |       |
| PED-05 | Todos pedidos | GET `/pedidos`                      | CLIENTE | 403                      |     |       |
| PED-06 | Todos pedidos | GET `/pedidos`                      | ADMIN   | 200                      |     |       |


---

## 6. Regresión rápida (antes de entregar)


| ID     | Prueba                                    | ✅/❌ |
| ------ | ----------------------------------------- | --- |
| REG-01 | Back compila: `mvnw compile` en `demo/`   |     |
| REG-02 | Front compila: `ng build` en `store-rnv/` |     |
| REG-03 | Flujo CLIENTE completo (CLI-01 → CLI-11)  |     |
| REG-04 | CORS: front sin error 0 en Network        |     |


---

## 7. Bugs encontrados


| #   | ID prueba | Descripción | Severidad (Alta/Media/Baja) | Estado (Abierto/Corregido) |
| --- | --------- | ----------- | --------------------------- | -------------------------- |
| 1   |           |             |                             |                            |
| 2   |           |             |                             |                            |
| 3   |           |             |                             |                            |


---

## 8. Resumen final


| Área          | Total casos | Pasaron | Fallaron | Bloqueantes |
| ------------- | ----------- | ------- | -------- | ----------- |
| Auth          | 7           |         |          |             |
| Seguridad API | 5           |         |          |             |
| ADMIN UI      | 7           |         |          |             |
| CLIENTE UI    | 13          |         |          |             |
| Pedidos API   | 6           |         |          |             |
| Regresión     | 4           |         |          |             |


**Veredicto:** [ ] Apto para entrega MVP  [ ] Requiere correcciones  

**Firma / revisado por:** ___________