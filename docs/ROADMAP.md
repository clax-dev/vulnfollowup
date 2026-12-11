# Roadmap VulnFollowUp

Proyecto intermodular 2.º DAM · curso 2026-2027 · equipo de 3.
Enunciado: el PDF del proyecto (los apartados citados aquí son los suyos).

**Entregas:**
- **Entrega 1 · 11/12/2026:** 60 % del proyecto, sin defensa. Misma estructura que la final (repo, README, memoria con todas sus secciones), con menos contenido. Tag `v0.6` en `main`.
- **Entrega 2 · febrero (fecha por confirmar):** 100 % + defensa. Tag `v1.0` en `main`.
- Congelación 2 días antes de cada entrega: solo arreglos y documentación.

Requisitos del 60 %: documento del Hito de Seguimiento (entrega en un zip con el repositorio y la memoria en PDF). Pendiente de confirmar la fecha de febrero.

---

## Las 6 reglas que deciden el orden

1. **Los datos primero.** API, web, móvil e importador dependen de la forma de los datos. Cambiar la base de datos con código encima es lo más caro.
2. **El contrato de la API antes que el código.** Con las rutas y los JSON de ejemplo escritos, los 3 podemos trabajar a la vez.
3. **Un esqueleto de punta a punta cuanto antes.** Una función mínima que cruce base de datos → API → web → móvil. Los problemas de conexión salen pronto, cuando son baratos.
4. **Por casos de uso completos, no por capas.** En cualquier momento hay algo que enseñar.
5. **Lo que no tiene dependencias, al final.** Empaquetado, ProcessBuilder, caché sin conexión, informes.
6. **Documentar mientras se hace.** La memoria es el 30 % y premia explicar las alternativas descartadas.

---

## S0 · Organización

- [x] Carpeta `vulnfollowup/` con la estructura del apartado 12.3 del PDF
- [x] Repositorio en GitHub con ramas `main` y `develop`
- [x] `CONTRIBUTING.md` (flujo de trabajo), plantillas de PR, issue y acta
- [x] Generar el proyecto Spring Boot en `backend/` (Spring Initializr)
- [ ] Generar el proyecto Ionic/Angular en `desktop-client/`
- [ ] Generar el proyecto Android en `android-app/` (Android Studio)
- [ ] Rama por defecto `develop`, solo squash merge y protección de ramas (Settings)
- [ ] `README.md` (en inglés) y `.gitignore` en la raíz
- [ ] Tablero de tareas (GitHub Projects)
- [ ] Acta de reunión n.º 1 con el reparto de roles → `docs/ipe/`
- [x] `docs/DECISIONES.md` (qué decidimos y qué descartamos) y `docs/USO_IA.md`

**Por qué primero:** con 3 personas, sin orden nos pisamos el código. El acta y la planificación ya son entregables de IPE.

## S1 · Diseño

- [x] Diagrama entidad-relación
- [x] Script SQL de creación (incluida la tabla de proveedores) → `backend/sql/`
- [ ] Datos de prueba → `data/`
  - [ ] JSON con 20 o más vulnerabilidades
  - [ ] Otro JSON con errores a propósito (para la demo del rollback)
  - [ ] Activos, proveedores y usuarios de prueba
- [ ] Contrato de la API: rutas + JSON de ejemplo de petición y respuesta → `docs/api/`
- [ ] Wireframes de la web: login, listado con filtros, detalle, formulario, dashboard

**Por qué:** todo depende de los datos y de la API. La tabla de proveedores entra ya, aunque el módulo se haga después: añadirla más tarde obliga a migrar.

## S2 · Esqueleto de punta a punta

- [ ] `docker-compose.yml` con PostgreSQL
- [ ] Spring Boot arrancando contra esa base de datos
- [ ] `GET /api/assets` funcionando (entidad → repositorio → servicio → controlador)
- [ ] Web: una página que lista los activos
- [ ] Android: una pantalla que lista los activos
- [ ] Swagger activado

**Por qué:** aquí salen CORS, la URL `10.0.2.2` del emulador y el HTTP bloqueado en Android. Mejor ahora que en la semana 5.

## S3 · Núcleo (CU2, CU3 y CU4)

- [ ] Validador CVSS, con los tests escritos primero
- [ ] CRUD de activos
- [ ] CRUD de vulnerabilidades + relación N:M con activos
- [ ] Cambio de estado, comentarios y evidencias
- [ ] Filtros combinados (severidad, estado, activo, responsable, rango de puntuación)
- [ ] `GET /api/dashboard/summary`
- [ ] Web: listado con filtros, detalle y formulario con validación

**Por qué:** son los casos de uso obligatorios y lo que más se evalúa.

## S4 · Seguridad y concurrencia

- [ ] Login con BCrypt + JWT + roles (ADMIN, ANALYST, VIEWER)
- [ ] Token en la web (interceptor) y en Android
- [ ] `@Version` + test de pérdida de actualizaciones (con y sin protección)
- [ ] Auditoría de cambios

**Por qué en este orden:** el login complica todas las pruebas, así que va después del CRUD, pero antes de que los clientes crezcan.

## S5 · Cierre del 60 %

- [ ] Importador JSON en segundo plano con transacción y rollback + informe de errores
- [ ] Dashboard web con gráficos
- [ ] Android: login, listado, detalle y cambio de estado
- [ ] Borrador del README en inglés
- [ ] Acta n.º 2
- [ ] Borrador del Lean Canvas

**Por qué:** el importador reutiliza el validador y las entidades que ya existen.

**Con esto está el 60 %:** CU1 a CU4 con login, importador, demo de concurrencia, web funcional y móvil básico.

---

## Después de Navidad (el 40 % restante)

- [ ] Proveedores TIC (SGE): diagrama BPMN, endpoints, regla de riesgo, informe por proveedor
- [ ] ProcessBuilder: proceso externo que genera el informe
- [ ] Android: caché sin conexión (Room)
- [ ] Web: exportar CSV
- [ ] Empaquetado: Docker + Nginx (o Electron)
- [ ] Sostenibilidad: 2 mejoras medidas antes y después
- [ ] Informes de Digitalización e IPE (DAFO, presupuesto, forma jurídica)
- [ ] Inglés: glosario de 30 términos, executive summary, vídeo de 3 a 5 minutos
- [ ] Memoria final (un único PDF) + declaración de uso de IA
- [ ] Ensayo de la defensa (20 minutos + 5 de preguntas, 3 minutos en inglés)

**Por qué al final:** nada depende de esto.

**Ojo:** las mediciones de sostenibilidad necesitan la versión "antes". Apuntar el tamaño de las respuestas de la API antes de paginar.

---

## Dudas para el profesor

- [ ] Fecha exacta de la entrega del 60 % y qué debe incluir
- [ ] ¿La exportación a PDF es obligatoria (apartado 11.3) o una ampliación (apartado 15)?
- [ ] ¿Cómo se evalúa la defensa de Ampliación de Inglés?
- [ ] ¿La app Android tiene que ser nativa (Kotlin) o vale Ionic?
