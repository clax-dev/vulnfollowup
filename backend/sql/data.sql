-- Datos iniciales. Si ya existen, no los repite.

INSERT INTO roles (rol) VALUES ('ADMIN'), ('ANALYST'), ('VIEWER')
ON CONFLICT (rol) DO NOTHING;

-- Un usuario de prueba por rol. Las contraseñas son ficticias y están en el README;
-- aquí solo se guarda su hash BCrypt (lleva el salt dentro), nunca el texto plano.
INSERT INTO users (usuario, contrasena, tipo_rol) VALUES
    ('admin',   '$2a$10$clNaE2VIdSnG9ziQZ7bPCuQ21ayDVpRMFoeldq7KJeP.HZ5QIuez6', (SELECT id FROM roles WHERE rol = 'ADMIN')),
    ('analyst', '$2a$10$.jScz5sUs/vowt2D0n/TQ.7700pUd4DlsVEcg8KZT.AE3sIpJQW8u', (SELECT id FROM roles WHERE rol = 'ANALYST')),
    ('viewer',  '$2a$10$yah4fnfz5FBjdIqJ/VXWo.P/hay3aK.e3ewPFUlkEkvBcyFzLEg.u', (SELECT id FROM roles WHERE rol = 'VIEWER'))
ON CONFLICT (usuario) DO NOTHING;
