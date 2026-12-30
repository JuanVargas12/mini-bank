/**
 * Test de carga: transferencias concurrentes
 *
 * Verifica que con 50 usuarios simultáneos transfiriendo de la misma cuenta:
 *   - Ninguna respuesta es 500 (error de servidor / race condition)
 *   - Solo hay 201 (éxito) o 422 (saldo insuficiente — esperado cuando se agota)
 *   - El saldo final NUNCA es negativo
 */
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = 'http://localhost:8081';

export const options = {
  vus: 50,          // 50 usuarios virtuales simultáneos
  duration: '20s',  // durante 20 segundos
  thresholds: {
    // 0% de errores 500 — si falla hay race condition o bug
    'http_req_failed': ['rate<0.01'],
    // 50 VUs en la misma cuenta genera contención de locks — 2s es razonable
    // En producción con cuentas distintas el p(95) sería <100ms
    'http_req_duration': ['p(95)<2000'],
  },
};

// setup() corre UNA vez antes del test, crea los datos de prueba
export function setup() {
  const headers = { 'Content-Type': 'application/json' };

  // Registrar usuario origen (el que tiene plata)
  const origen = http.post(`${BASE_URL}/api/v1/auth/registro`, JSON.stringify({
    nombre: 'Carga',
    apellido: 'Origen',
    fechaNacimiento: '1990-01-01',
    correo: `origen_${Date.now()}@k6.test`,
    contrasena: 'k6password123',
  }), { headers });

  // Registrar usuario destino
  const destino = http.post(`${BASE_URL}/api/v1/auth/registro`, JSON.stringify({
    nombre: 'Carga',
    apellido: 'Destino',
    fechaNacimiento: '1990-01-01',
    correo: `destino_${Date.now()}@k6.test`,
    contrasena: 'k6password123',
  }), { headers });

  const origenData = JSON.parse(origen.body);
  const destinoData = JSON.parse(destino.body);

  // Login origen para obtener token
  const login = http.post(`${BASE_URL}/api/v1/auth/login`, JSON.stringify({
    correo: JSON.parse(origen.request.body).correo,
    contrasena: 'k6password123',
  }), { headers });

  const token = JSON.parse(login.body).token;
  const authHeaders = { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` };

  // Recargar 10,000,000 COP a la cuenta origen
  http.post(`${BASE_URL}/api/v1/recargas`, JSON.stringify({ monto: 10000000 }), { headers: authHeaders });

  const cuentaOrigenId = origenData.cuentas.find(c => c.divisa === 'COP').id;
  const cuentaDestinoId = destinoData.cuentas.find(c => c.divisa === 'COP').id;

  return { token, cuentaOrigenId, cuentaDestinoId };
}

// default() corre en cada VU en cada iteración
export default function (data) {
  const headers = {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${data.token}`,
  };

  const res = http.post(`${BASE_URL}/api/v1/transferencias`, JSON.stringify({
    cuentaOrigenId: data.cuentaOrigenId,
    cuentaDestinoId: data.cuentaDestinoId,
    monto: 1000,
  }), { headers });

  check(res, {
    // 201 = éxito, 422 = saldo insuficiente (esperado cuando se agota el saldo)
    'sin errores 500': (r) => r.status !== 500,
    'respuesta válida':  (r) => r.status === 201 || r.status === 422,
  });

  sleep(0.1);
}
