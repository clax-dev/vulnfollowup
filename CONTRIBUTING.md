# Cómo trabajamos en este repo

Guía corta del flujo de trabajo del equipo (Jorge, Guille, Yoel). Si algo no está aquí, se pregunta en el grupo.

## Las 5 normas

1. **Nadie sube nada directo a `main` ni a `develop`.** Todo entra por Pull Request (PR).
2. **Una rama por tarea**, creada desde `develop` actualizado. Que dure 1-2 días como mucho.
3. **Cada PR lo revisan y lo aprueban los otros dos.** Sin las dos aprobaciones no se hace merge. Plazo para revisar: 24 h. Solo se aprueba lo que se entiende: si no entiendes algo, preguntas en el PR. Así los tres nos sabemos la parte de los demás.
4. **Commits con formato** `tipo(ámbito): qué hace`, en inglés (ver abajo).
5. **Nunca se suben contraseñas** ni ficheros generados (`target/`, `node_modules/`, `build/`, APK).

## Ramas

```
main          versiones entregadas (tag v0.6 el 11/12, v1.0 en febrero)
develop       donde se junta todo el trabajo
feature/...   una por tarea → vuelve a develop por PR
```

Nombre de rama: `tipo/modulo-descripcion` → `feature/di-login-page`, `feature/api-assets`, `fix/api-cvss-validation`, `docs/acta-02`.

## Commits

`tipo(ámbito): descripción en imperativo`, en inglés y sin punto final.

- tipos: `feat` (algo nuevo), `fix` (arreglo), `docs`, `test`, `refactor`, `chore` (configuración)
- ámbitos: `api`, `db`, `di`, `android`, `sge`, `docs`, `repo`

```
feat(api): add GET /api/assets endpoint
feat(di): add login page with form validation
fix(android): show error when API is unreachable
docs(ipe): add meeting minutes 02
```

## El flujo de cada tarea, paso a paso

```bash
# 1. Partir de develop actualizado y crear tu rama
git checkout develop
git pull
git checkout -b feature/di-login-page

# 2. Trabajar y hacer commits pequeños
git status                      # qué has cambiado
git add <ficheros>
git commit -m "feat(di): add login page layout"

# 3. Subir la rama
git push -u origin feature/di-login-page     # la primera vez; luego solo: git push
```

4. En GitHub sale **Compare & pull request** → base: `develop` → rellenas la plantilla (qué hace, `Closes #N`, cómo probarlo) → **Create pull request** → en *Reviewers* pones a **los otros dos**.
5. **Cada revisor** va a *Files changed*, lo prueba en su PC si hace falta (`git fetch` + `git checkout feature/la-rama`), comenta y pulsa **Review changes → Approve** (o *Request changes* si hay que arreglar algo).
6. **Si te piden cambios**: los haces en la misma rama, `commit` + `push`, y el PR se actualiza solo.
7. **Con las dos aprobaciones**, el autor pulsa **Squash and merge**. En `develop` queda un solo commit con el título del PR.
8. Vuelves a `develop` y actualizas: `git checkout develop && git pull`.

Si mientras trabajas `develop` ha avanzado: `git checkout develop && git pull && git checkout tu-rama && git merge develop`.

## Primera tarea de cada uno

Antes de nada, cada uno configura git con su nombre y el email de su cuenta de GitHub (así los commits salen a su nombre):

```bash
git config --global user.name "Nombre Apellido"
git config --global user.email "tu-email-de-github"
git clone https://github.com/clax-dev/vulnfollowup.git
cd vulnfollowup
git checkout develop
```

| Quién | Rama | Qué hace |
|---|---|---|
| Los tres | — | Revisar y aprobar el PR `chore/repo-setup` (el que añade esta guía). Es la primera práctica del flujo |
| Jorge | `feature/di-setup` | Crear el proyecto Ionic/Angular en `desktop-client/` y dejarlo arrancando con `ionic serve` |
| Yoel | `feature/android-setup` | Crear el proyecto de Android Studio en `android-app/` y dejarlo compilando |
| Guille | `feature/db-setup` | `docker-compose.yml` con PostgreSQL y la conexión en `application.properties` (con un `application-local.properties` para las contraseñas) |

**Cuidado al crear los proyectos:** si una carpeta tiene su propia carpeta oculta `.git` dentro, git la trata como otro repo y no se sube bien.

- Jorge, desde la raíz del repo:
  ```bash
  rm desktop-client/.gitkeep && rmdir desktop-client
  ionic start desktop-client blank --type=angular --no-git
  ```
- Yoel: en Android Studio, *New Project* → *Save location* = la carpeta `vulnfollowup/android-app` (borra antes el `.gitkeep`).
- Los dos: antes del commit, `git status` tiene que listar los ficheros nuevos de la carpeta. Si sale algo como `android-app (new commits)`, hay un `.git` dentro: bórralo.

## Registro (desde el primer día)

- `docs/ipe/actas/acta-NN.md`: un acta por reunión (copia la plantilla).
- `docs/DECISIONES.md`: cada decisión técnica con las alternativas descartadas.
- `docs/USO_IA.md`: cada uso de IA, en el mismo PR del trabajo.
- `docs/ipe/horas/<tu-nombre>.csv`: una fila por sesión de trabajo (fecha, issue, tarea, horas), el mismo día y en el mismo PR de la tarea. Cada uno tiene su fichero para que no haya conflictos. Más detalle en `docs/ipe/horas/README.md`.

## Configuración del repo (solo el dueño, una vez)

En *Settings* del repo:
- **General → Default branch** → `develop`.
- **General → Pull Requests** → dejar solo *Allow squash merging* y marcar *Automatically delete head branches*.
- **Branches → Add branch protection rule** para `main` y para `develop`: *Require a pull request before merging*, *Require approvals: 2*, *Do not allow bypassing the above settings*. En un repo privado esto solo funciona con GitHub Pro (gratis con el Student Developer Pack). Sin Pro, las normas se cumplen igual, por acuerdo.
