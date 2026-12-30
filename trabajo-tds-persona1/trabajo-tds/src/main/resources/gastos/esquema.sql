CREATE TABLE IF NOT EXISTS categoria (nombre TEXT PRIMARY KEY);
CREATE TABLE IF NOT EXISTS cuenta (id TEXT PRIMARY KEY, nombre TEXT NOT NULL);
CREATE TABLE IF NOT EXISTS participante (
  cuenta_id TEXT REFERENCES cuenta(id), nombre TEXT,
  porcentaje REAL NOT NULL, saldo REAL NOT NULL DEFAULT 0,
  PRIMARY KEY (cuenta_id, nombre));
CREATE TABLE IF NOT EXISTS gasto (
  id TEXT PRIMARY KEY, cantidad REAL NOT NULL CHECK (cantidad > 0),
  fecha TEXT NOT NULL, categoria TEXT NOT NULL REFERENCES categoria(nombre),
  cuenta_id TEXT, pagador TEXT,
  FOREIGN KEY (cuenta_id, pagador) REFERENCES participante(cuenta_id, nombre));
CREATE TABLE IF NOT EXISTS alerta (
  id TEXT PRIMARY KEY, limite REAL NOT NULL, periodo TEXT NOT NULL,
  categoria TEXT REFERENCES categoria(nombre));
CREATE TABLE IF NOT EXISTS notificacion (
  alerta_id TEXT REFERENCES alerta(id), inicio_periodo TEXT,
  mensaje TEXT NOT NULL, leida INTEGER NOT NULL DEFAULT 0,
  PRIMARY KEY (alerta_id, inicio_periodo));
