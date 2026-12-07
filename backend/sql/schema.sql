-- Estructura. Se puede ejecutar varias veces: solo crea las tablas que faltan.

CREATE TABLE IF NOT EXISTS roles (
                       id  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       rol VARCHAR(20) NOT NULL UNIQUE CHECK (rol IN ('ADMIN', 'ANALYST', 'VIEWER'))
);

CREATE TABLE IF NOT EXISTS users (
                       id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       usuario    VARCHAR(50)  NOT NULL UNIQUE,
                       contrasena VARCHAR(100) NOT NULL,
                       tipo_rol   BIGINT       NOT NULL REFERENCES roles (id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS providers (
                           id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           nombre_empresa VARCHAR(100) NOT NULL,
                           servicio       VARCHAR(150) NOT NULL,
                           criticidad     VARCHAR(10)  NOT NULL CHECK (criticidad IN ('LOW', 'MEDIUM', 'HIGH')),
                           contrato       VARCHAR(100),
                           fecha_revision DATE,
                           contacto       VARCHAR(150)
);

CREATE TABLE IF NOT EXISTS assets (
                        id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        nombre      VARCHAR(100) NOT NULL,
                        tipo_asset  VARCHAR(30)  NOT NULL,
                        responsable BIGINT       NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
                        entorno     VARCHAR(30)  NOT NULL,
                        estado      VARCHAR(10)  NOT NULL DEFAULT 'ACTIVE' CHECK (estado IN ('ACTIVE', 'INACTIVE')),
                        proveedor   BIGINT       REFERENCES providers (id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS vulnerabilities (
                                 id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                 identificador  VARCHAR(30)  NOT NULL UNIQUE,
                                 titulo         VARCHAR(200) NOT NULL,
                                 descripcion    TEXT         NOT NULL,
                                 referencias    TEXT,
                                 fecha          TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                 estado         VARCHAR(25)  NOT NULL DEFAULT 'OPEN'
                                     CHECK (estado IN ('OPEN', 'PENDING_REMEDIATION', 'RESOLVED', 'CLOSED')),
                                 responsable    BIGINT       REFERENCES users (id) ON DELETE SET NULL,
                                 fecha_objetivo DATE,
                                 version        BIGINT       NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS vulnerability_asset (
                                     vulnerabilidad BIGINT NOT NULL REFERENCES vulnerabilities (id) ON DELETE CASCADE,
                                     activo         BIGINT NOT NULL REFERENCES assets (id) ON DELETE RESTRICT,
                                     PRIMARY KEY (vulnerabilidad, activo)
);

CREATE TABLE IF NOT EXISTS cvss_assessments (
                                  id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                  vulnerabilidad   BIGINT       NOT NULL UNIQUE REFERENCES vulnerabilities (id) ON DELETE CASCADE,
                                  version_cvss     VARCHAR(3)   NOT NULL CHECK (version_cvss IN ('3.1', '4.0')),
                                  vector           VARCHAR(255) NOT NULL,
                                  puntuacion       NUMERIC(3,1) NOT NULL,
                                  severidad        VARCHAR(10)  NOT NULL,
                                  fecha_valoracion TIMESTAMPTZ  NOT NULL DEFAULT now(),
                                  fecha_revaloracion TIMESTAMPTZ, -- NULL hasta la primera revaloración
                                  CHECK (vector LIKE 'CVSS:' || version_cvss || '/%'),
                                  CHECK (
                                      (severidad = 'NONE'     AND puntuacion = 0) OR
                                      (severidad = 'LOW'      AND puntuacion BETWEEN 0.1 AND 3.9) OR
                                      (severidad = 'MEDIUM'   AND puntuacion BETWEEN 4.0 AND 6.9) OR
                                      (severidad = 'HIGH'     AND puntuacion BETWEEN 7.0 AND 8.9) OR
                                      (severidad = 'CRITICAL' AND puntuacion BETWEEN 9.0 AND 10.0)
                                      )
);

CREATE TABLE IF NOT EXISTS comments (
                          id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          vulnerabilidad BIGINT      NOT NULL REFERENCES vulnerabilities (id) ON DELETE CASCADE,
                          usuario        BIGINT      NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
                          texto          TEXT        NOT NULL,
                          tipo           VARCHAR(10) NOT NULL CHECK (tipo IN ('COMMENT', 'EVIDENCE')),
                          fecha          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS audit_logs (
                            id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            usuario       BIGINT      NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
                            entidad       VARCHAR(50) NOT NULL,
                            registro      BIGINT      NOT NULL,
                            campo         VARCHAR(50) NOT NULL,
                            valor_antiguo TEXT,
                            valor_nuevo   TEXT,
                            fecha         TIMESTAMPTZ NOT NULL DEFAULT now()
);
