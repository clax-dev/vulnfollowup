// Mide el coste del listado de vulnerabilidades para el informe de sostenibilidad.
//
// Uso (con el backend arrancado y los datos de prueba cargados):
//   node docs/sostenibilidad/medir-api.mjs antes
//   node docs/sostenibilidad/medir-api.mjs despues
//
// Variables opcionales: API_URL (por defecto http://localhost:8080/api), USUARIO y CLAVE
// (por defecto el usuario de prueba "analyst"). Escribe una fila por petición en
// docs/sostenibilidad/mediciones-<fase>.csv y un resumen por pantalla.

import { writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const fase = process.argv[2] ?? 'antes';
const API = process.env.API_URL ?? 'http://localhost:8080/api';
const REPETICIONES = 20;

async function login() {
  const res = await fetch(`${API}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      username: process.env.USUARIO ?? 'analyst',
      password: process.env.CLAVE ?? 'Analyst2026!', // usuario de prueba local, no es una contraseña real
    }),
  });
  if (!res.ok) throw new Error(`Login fallido: ${res.status}`);
  return (await res.json()).token;
}

async function pedir(token, etag) {
  const headers = { Authorization: `Bearer ${token}` };
  if (etag) headers['If-None-Match'] = etag; // simula al navegador que ya tiene los datos
  const inicio = performance.now();
  const res = await fetch(`${API}/vulnerabilities`, { headers });
  const cuerpo = await res.text();
  const ms = performance.now() - inicio;
  let elementos = 0;
  if (cuerpo) {
    const json = JSON.parse(cuerpo);
    elementos = Array.isArray(json) ? json.length : (json.content?.length ?? 0); // lista o página
  }
  return {
    estado: res.status,
    bytes: Buffer.byteLength(cuerpo),
    elementos,
    ms,
    etag: res.headers.get('etag'),
    cacheControl: res.headers.get('cache-control'),
  };
}

const token = await login();
const filas = [];
for (let i = 0; i < REPETICIONES; i++) filas.push({ tipo: 'normal', ...(await pedir(token)) });

// Segunda visita: se manda la huella de la primera respuesta (solo sirve si la API devuelve ETag).
const conEtag = await pedir(token, filas[0].etag);
filas.push({ tipo: 'refresco', ...conEtag });

const normales = filas.filter((f) => f.tipo === 'normal');
const media = (campo) => normales.reduce((a, f) => a + f[campo], 0) / normales.length;
const GB = media('bytes') / 1e9;
const gCO2 = GB * 0.194 * 494; // modelo SWDM v4 (ver informe, apartado 3)

const csv = ['fase,tipo,estado,elementos,bytes,ms,etag,cache_control']
  .concat(filas.map((f) => [fase, f.tipo, f.estado, f.elementos, f.bytes, f.ms.toFixed(1), f.etag ?? '', `"${f.cacheControl ?? ''}"`].join(',')))
  .join('\n');
const salida = join(dirname(fileURLToPath(import.meta.url)), `mediciones-${fase}.csv`);
writeFileSync(salida, `${csv}\n`);

console.log(`Fase: ${fase}`);
console.log(`Elementos por petición: ${normales[0].elementos}`);
console.log(`Bytes medios por petición: ${Math.round(media('bytes'))}`);
console.log(`Tiempo medio: ${media('ms').toFixed(1)} ms`);
console.log(`Refresco sin cambios: estado ${conEtag.estado}, ${conEtag.bytes} bytes`);
console.log(`Emisiones estimadas por petición: ${gCO2.toExponential(2)} g CO2e`);
console.log(`Detalle guardado en ${salida}`);
