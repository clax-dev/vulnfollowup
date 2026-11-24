-- Datos iniciales. Si ya existen, no los repite.

INSERT INTO roles (rol) VALUES ('ADMIN'), ('ANALYST'), ('VIEWER')
ON CONFLICT (rol) DO NOTHING;
