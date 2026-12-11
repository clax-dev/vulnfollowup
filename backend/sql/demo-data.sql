-- Datos de demostración: proveedores, activos y vulnerabilidades con su valoración CVSS.
-- Se puede ejecutar varias veces: si un dato ya existe, no lo repite.
-- Los CVE son reales (vector y puntuación de NVD). Los VF-2026-xxx son hallazgos internos inventados.
-- Los correos usan el dominio reservado .example, que no existe.

-- Proveedores
INSERT INTO providers (nombre_empresa, servicio, criticidad, contrato, fecha_revision, contacto)
SELECT 'CloudIbérica Hosting', 'Alojamiento de servidores y copias de seguridad', 'HIGH', 'CT-2025-014', DATE '2027-03-15', 'soporte@cloudiberica.example'
WHERE NOT EXISTS (SELECT 1 FROM providers WHERE nombre_empresa = 'CloudIbérica Hosting');
INSERT INTO providers (nombre_empresa, servicio, criticidad, contrato, fecha_revision, contacto)
SELECT 'Nexo Software ERP', 'ERP de gestión y facturación', 'HIGH', 'CT-2024-087', DATE '2027-01-20', 'cuentas@nexoerp.example'
WHERE NOT EXISTS (SELECT 1 FROM providers WHERE nombre_empresa = 'Nexo Software ERP');
INSERT INTO providers (nombre_empresa, servicio, criticidad, contrato, fecha_revision, contacto)
SELECT 'RedSegura Telecom', 'Conectividad y VPN corporativa', 'MEDIUM', 'CT-2025-031', DATE '2027-06-01', 'noc@redsegura.example'
WHERE NOT EXISTS (SELECT 1 FROM providers WHERE nombre_empresa = 'RedSegura Telecom');
INSERT INTO providers (nombre_empresa, servicio, criticidad, contrato, fecha_revision, contacto)
SELECT 'MailPro Servicios', 'Correo electrónico corporativo', 'MEDIUM', 'CT-2023-112', DATE '2026-12-31', 'soporte@mailpro.example'
WHERE NOT EXISTS (SELECT 1 FROM providers WHERE nombre_empresa = 'MailPro Servicios');
INSERT INTO providers (nombre_empresa, servicio, criticidad, contrato, fecha_revision, contacto)
SELECT 'PrintOffice', 'Mantenimiento de impresoras', 'LOW', 'CT-2024-005', DATE '2027-09-10', 'tecnico@printoffice.example'
WHERE NOT EXISTS (SELECT 1 FROM providers WHERE nombre_empresa = 'PrintOffice');
INSERT INTO providers (nombre_empresa, servicio, criticidad, contrato, fecha_revision, contacto)
SELECT 'DevTools Cloud', 'Repositorio de código e integración continua', 'HIGH', 'CT-2025-077', DATE '2027-04-30', 'security@devtools.example'
WHERE NOT EXISTS (SELECT 1 FROM providers WHERE nombre_empresa = 'DevTools Cloud');

-- Activos
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'web-01', 'SERVIDOR', (SELECT id FROM users WHERE usuario = 'analyst'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'CloudIbérica Hosting')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'web-01');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'api-gateway', 'APLICACION', (SELECT id FROM users WHERE usuario = 'analyst'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'CloudIbérica Hosting')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'api-gateway');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'db-clientes', 'BASE_DE_DATOS', (SELECT id FROM users WHERE usuario = 'admin'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'CloudIbérica Hosting')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'db-clientes');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'erp-facturacion', 'APLICACION', (SELECT id FROM users WHERE usuario = 'admin'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'Nexo Software ERP')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'erp-facturacion');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'vpn-edge', 'RED', (SELECT id FROM users WHERE usuario = 'admin'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'RedSegura Telecom')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'vpn-edge');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'correo-corporativo', 'APLICACION', (SELECT id FROM users WHERE usuario = 'analyst'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'MailPro Servicios')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'correo-corporativo');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'portal-rrhh', 'APLICACION', (SELECT id FROM users WHERE usuario = 'analyst'), 'PREPRODUCCION', 'ACTIVE', NULL
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'portal-rrhh');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'nas-backup', 'SERVIDOR', (SELECT id FROM users WHERE usuario = 'admin'), 'PRODUCCION', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'CloudIbérica Hosting')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'nas-backup');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'impresoras-oficina', 'DISPOSITIVO', (SELECT id FROM users WHERE usuario = 'analyst'), 'OFICINA', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'PrintOffice')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'impresoras-oficina');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'ci-pipeline', 'APLICACION', (SELECT id FROM users WHERE usuario = 'analyst'), 'DESARROLLO', 'ACTIVE', (SELECT id FROM providers WHERE nombre_empresa = 'DevTools Cloud')
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'ci-pipeline');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'dc-01', 'SERVIDOR', (SELECT id FROM users WHERE usuario = 'admin'), 'PRODUCCION', 'ACTIVE', NULL
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'dc-01');
INSERT INTO assets (nombre, tipo_asset, responsable, entorno, estado, proveedor)
SELECT 'servidor-antiguo', 'SERVIDOR', (SELECT id FROM users WHERE usuario = 'admin'), 'PRODUCCION', 'INACTIVE', NULL
WHERE NOT EXISTS (SELECT 1 FROM assets WHERE nombre = 'servidor-antiguo');

-- Vulnerabilidades
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2021-44228', 'Log4Shell: ejecución remota de código en Apache Log4j', 'La librería de logs Log4j 2 interpreta búsquedas JNDI en los mensajes y permite ejecutar código remoto sin autenticación.', 'https://nvd.nist.gov/vuln/detail/CVE-2021-44228', now() - INTERVAL '90 days', 'RESOLVED', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 90 + 7))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2022-22965', 'Spring4Shell: ejecución remota de código en Spring Framework', 'El enlace de datos de Spring MVC sobre JDK 9 o superior permite modificar la configuración del servidor y ejecutar código.', 'https://nvd.nist.gov/vuln/detail/CVE-2022-22965', now() - INTERVAL '120 days', 'CLOSED', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 120 + 7))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2014-0160', 'Heartbleed: lectura de memoria en OpenSSL', 'La extensión heartbeat de OpenSSL permite leer memoria del servidor, incluidas claves privadas y contraseñas.', 'https://nvd.nist.gov/vuln/detail/CVE-2014-0160', now() - INTERVAL '200 days', 'CLOSED', (SELECT id FROM users WHERE usuario = 'admin'), (CURRENT_DATE - 200 + 14))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2023-44487', 'HTTP/2 Rapid Reset: denegación de servicio', 'Abrir y cancelar flujos HTTP/2 muy rápido agota los recursos del servidor web.', 'https://nvd.nist.gov/vuln/detail/CVE-2023-44487', now() - INTERVAL '20 days', 'PENDING_REMEDIATION', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 20 + 14))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2024-3094', 'Puerta trasera en la librería de compresión xz', 'Las versiones 5.6.0 y 5.6.1 de xz incluyen código malicioso que puede comprometer el acceso por SSH.', 'https://nvd.nist.gov/vuln/detail/CVE-2024-3094', now() - INTERVAL '60 days', 'RESOLVED', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 60 + 3))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2021-41773', 'Recorrido de rutas en Apache HTTP Server 2.4.49', 'Un fallo al normalizar rutas permite leer ficheros fuera de la carpeta publicada.', 'https://nvd.nist.gov/vuln/detail/CVE-2021-41773', now() - INTERVAL '5 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 5 + 14))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2020-1472', 'Zerologon: elevación de privilegios en Netlogon', 'Un fallo criptográfico en el protocolo Netlogon permite tomar el control del controlador de dominio.', 'https://nvd.nist.gov/vuln/detail/CVE-2020-1472', now() - INTERVAL '150 days', 'RESOLVED', (SELECT id FROM users WHERE usuario = 'admin'), (CURRENT_DATE - 150 + 3))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('CVE-2023-23397', 'Elevación de privilegios en Microsoft Outlook', 'Un correo manipulado hace que Outlook envíe el hash NTLM del usuario a un servidor del atacante, sin abrir el mensaje.', 'https://nvd.nist.gov/vuln/detail/CVE-2023-23397', now() - INTERVAL '12 days', 'PENDING_REMEDIATION', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 12 + 7))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-001', 'Credenciales por defecto en el panel del NAS', 'El panel de administración del NAS de copias sigue con el usuario y la contraseña de fábrica.', NULL, now() - INTERVAL '3 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'admin'), (CURRENT_DATE - 3 + 7))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-002', 'Inyección SQL en el buscador de facturas del ERP', 'El filtro por cliente concatena el texto en la consulta sin parametrizar.', NULL, now() - INTERVAL '8 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 8 + 14))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-003', 'XSS almacenado en los comentarios del portal de RRHH', 'Los comentarios de las solicitudes se muestran sin escapar y pueden ejecutar JavaScript en el navegador de otros empleados.', NULL, now() - INTERVAL '15 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 15 + 30))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-004', 'Faltan cabeceras de seguridad en el portal de clientes', 'El portal no envía Content-Security-Policy ni X-Frame-Options.', NULL, now() - INTERVAL '25 days', 'OPEN', NULL, (CURRENT_DATE - 25 + 60))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-005', 'TLS 1.0 habilitado en la VPN', 'La VPN acepta TLS 1.0, con cifrados débiles que permiten descifrar el tráfico en ciertos escenarios.', NULL, now() - INTERVAL '30 days', 'PENDING_REMEDIATION', (SELECT id FROM users WHERE usuario = 'admin'), (CURRENT_DATE - 30 + 30))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-006', 'Listado de directorios habilitado en el servidor web', 'La carpeta de descargas muestra todos sus ficheros, incluidos documentos internos.', NULL, now() - INTERVAL '40 days', 'RESOLVED', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 40 + 30))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-007', 'Sin límite de intentos en el login de la API', 'El endpoint de login no limita los intentos fallidos, lo que facilita los ataques de fuerza bruta.', NULL, now() - INTERVAL '6 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 6 + 14))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-008', 'Copias de seguridad sin cifrar', 'Las copias nocturnas se guardan en el NAS sin cifrar.', NULL, now() - INTERVAL '18 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'admin'), (CURRENT_DATE - 18 + 30))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-009', 'Firmware desactualizado en las impresoras', 'Las impresoras de la oficina tienen un firmware de 2021 con fallos conocidos en su servidor web.', NULL, now() - INTERVAL '45 days', 'OPEN', NULL, (CURRENT_DATE - 45 + 90))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-010', 'SPF y DMARC mal configurados en el dominio de correo', 'La política DMARC está en modo de solo informe y permite suplantar el dominio en correos de phishing.', NULL, now() - INTERVAL '22 days', 'PENDING_REMEDIATION', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 22 + 30))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-011', 'Token del pipeline de CI con permisos excesivos', 'El token que usa el pipeline puede escribir en todos los repositorios de la organización.', NULL, now() - INTERVAL '4 days', 'OPEN', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 4 + 14))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-012', 'Puerto de la base de datos expuesto a internet', 'El puerto 5432 de la base de datos de clientes acepta conexiones desde cualquier IP.', NULL, now() - INTERVAL '10 days', 'PENDING_REMEDIATION', (SELECT id FROM users WHERE usuario = 'admin'), (CURRENT_DATE - 10 + 7))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-013', 'Datos personales sin enmascarar en los logs de la API', 'Los logs guardan el correo y el teléfono completos de los clientes.', NULL, now() - INTERVAL '70 days', 'CLOSED', (SELECT id FROM users WHERE usuario = 'analyst'), (CURRENT_DATE - 70 + 30))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-014', 'Versión del servidor visible en las cabeceras del ERP', 'El ERP anuncia su versión exacta en la cabecera Server. Es informativo: no supone riesgo por sí solo.', NULL, now() - INTERVAL '80 days', 'CLOSED', NULL, (CURRENT_DATE - 80 + 90))
ON CONFLICT (identificador) DO NOTHING;
INSERT INTO vulnerabilities (identificador, titulo, descripcion, referencias, fecha, estado, responsable, fecha_objetivo)
VALUES ('VF-2026-015', 'Posible fuga de datos en la exportación a Excel', 'Un usuario avisa de que el Excel exportado incluye columnas ocultas con datos de otros clientes. Pendiente de confirmar y valorar.', NULL, now() - INTERVAL '1 days', 'OPEN', NULL, NULL)
ON CONFLICT (identificador) DO NOTHING;

-- Valoraciones CVSS (versión, vector, puntuación y severidad coherentes)
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H', 10.0, 'CRITICAL', now() - INTERVAL '90 days' FROM vulnerabilities WHERE identificador = 'CVE-2021-44228'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL', now() - INTERVAL '120 days' FROM vulnerabilities WHERE identificador = 'CVE-2022-22965'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N', 7.5, 'HIGH', now() - INTERVAL '200 days' FROM vulnerabilities WHERE identificador = 'CVE-2014-0160'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:N/I:N/A:H', 7.5, 'HIGH', now() - INTERVAL '20 days' FROM vulnerabilities WHERE identificador = 'CVE-2023-44487'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H', 10.0, 'CRITICAL', now() - INTERVAL '60 days' FROM vulnerabilities WHERE identificador = 'CVE-2024-3094'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N', 7.5, 'HIGH', now() - INTERVAL '5 days' FROM vulnerabilities WHERE identificador = 'CVE-2021-41773'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H', 10.0, 'CRITICAL', now() - INTERVAL '150 days' FROM vulnerabilities WHERE identificador = 'CVE-2020-1472'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 9.8, 'CRITICAL', now() - INTERVAL '12 days' FROM vulnerabilities WHERE identificador = 'CVE-2023-23397'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:A/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H', 8.8, 'HIGH', now() - INTERVAL '3 days' FROM vulnerabilities WHERE identificador = 'VF-2026-001'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:N/S:U/C:H/I:H/A:N', 8.1, 'HIGH', now() - INTERVAL '8 days' FROM vulnerabilities WHERE identificador = 'VF-2026-002'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:L/UI:R/S:C/C:L/I:L/A:N', 5.4, 'MEDIUM', now() - INTERVAL '15 days' FROM vulnerabilities WHERE identificador = 'VF-2026-003'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:U/C:L/I:N/A:N', 3.1, 'LOW', now() - INTERVAL '25 days' FROM vulnerabilities WHERE identificador = 'VF-2026-004'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:N/A:N', 5.9, 'MEDIUM', now() - INTERVAL '30 days' FROM vulnerabilities WHERE identificador = 'VF-2026-005'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:L/I:N/A:N', 5.3, 'MEDIUM', now() - INTERVAL '40 days' FROM vulnerabilities WHERE identificador = 'VF-2026-006'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:H/A:N', 7.4, 'HIGH', now() - INTERVAL '6 days' FROM vulnerabilities WHERE identificador = 'VF-2026-007'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:L/AC:L/PR:L/UI:N/S:U/C:H/I:N/A:N', 5.5, 'MEDIUM', now() - INTERVAL '18 days' FROM vulnerabilities WHERE identificador = 'VF-2026-008'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:A/AC:L/PR:N/UI:N/S:U/C:L/I:L/A:L', 6.3, 'MEDIUM', now() - INTERVAL '45 days' FROM vulnerabilities WHERE identificador = 'VF-2026-009'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:R/S:U/C:N/I:L/A:N', 4.3, 'MEDIUM', now() - INTERVAL '22 days' FROM vulnerabilities WHERE identificador = 'VF-2026-010'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:H/UI:N/S:C/C:H/I:H/A:N', 8.7, 'HIGH', now() - INTERVAL '4 days' FROM vulnerabilities WHERE identificador = 'VF-2026-011'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:H/A:H', 8.1, 'HIGH', now() - INTERVAL '10 days' FROM vulnerabilities WHERE identificador = 'VF-2026-012'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:L/AC:L/PR:H/UI:N/S:U/C:L/I:N/A:N', 2.3, 'LOW', now() - INTERVAL '70 days' FROM vulnerabilities WHERE identificador = 'VF-2026-013'
ON CONFLICT (vulnerabilidad) DO NOTHING;
INSERT INTO cvss_assessments (vulnerabilidad, version_cvss, vector, puntuacion, severidad, fecha_valoracion)
SELECT id, '3.1', 'CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:N/I:N/A:N', 0.0, 'NONE', now() - INTERVAL '80 days' FROM vulnerabilities WHERE identificador = 'VF-2026-014'
ON CONFLICT (vulnerabilidad) DO NOTHING;

-- Activos afectados por cada vulnerabilidad
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2021-44228' AND a.nombre = 'api-gateway'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2022-22965' AND a.nombre = 'portal-rrhh'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2014-0160' AND a.nombre = 'vpn-edge'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2023-44487' AND a.nombre = 'web-01'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2023-44487' AND a.nombre = 'api-gateway'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2024-3094' AND a.nombre = 'ci-pipeline'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2021-41773' AND a.nombre = 'web-01'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2020-1472' AND a.nombre = 'dc-01'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'CVE-2023-23397' AND a.nombre = 'correo-corporativo'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-001' AND a.nombre = 'nas-backup'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-002' AND a.nombre = 'erp-facturacion'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-003' AND a.nombre = 'portal-rrhh'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-004' AND a.nombre = 'web-01'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-005' AND a.nombre = 'vpn-edge'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-006' AND a.nombre = 'web-01'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-007' AND a.nombre = 'api-gateway'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-008' AND a.nombre = 'nas-backup'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-009' AND a.nombre = 'impresoras-oficina'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-010' AND a.nombre = 'correo-corporativo'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-011' AND a.nombre = 'ci-pipeline'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-012' AND a.nombre = 'db-clientes'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-013' AND a.nombre = 'api-gateway'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-014' AND a.nombre = 'erp-facturacion'
ON CONFLICT DO NOTHING;
INSERT INTO vulnerability_asset (vulnerabilidad, activo)
SELECT v.id, a.id FROM vulnerabilities v, assets a WHERE v.identificador = 'VF-2026-015' AND a.nombre = 'erp-facturacion'
ON CONFLICT DO NOTHING;
