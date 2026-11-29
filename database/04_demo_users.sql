-- Optional, local demonstration data. Existing users are preserved by ID.
CREATE EXTENSION IF NOT EXISTS pgcrypto;
INSERT INTO public.clientes(id,nombre,apellidos,celular,direccion,correo_electronico,password) VALUES
('1','Fatima','Sarai',9991111111,'Merida','fatima@gmail.com',crypt('123456',gen_salt('bf',10))),
('2','Jahdiel','Tzec',9992222222,'Merida','jahdiel@gmail.com',crypt('123456',gen_salt('bf',10))),
('3','Daniel','Llanos',9993333333,'Merida','daniel@gmail.com',crypt('123456',gen_salt('bf',10)))
ON CONFLICT(id) DO NOTHING;
