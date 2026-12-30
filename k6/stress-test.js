/**
 * Stress test: rampa gradual hasta encontrar el límite de la app
 * Prueba el endpoint más pesado: transferencia (lock + BD + tasa de cambio)
 */
import http from 'k6/http';
import { check, sleep } from 'k6';

const BASE_URL = 'http://localhost:8081';

export const options = {
  stages: [
    { duration: '15s', target: 10  },  // calentamiento
    { duration: '15s', target: 50  },  // carga normal
    { duration: '15s', target: 100 },  // carga alta
    { duration: '15s', target: 200 },  // estrés
    { duration: '15s', target: 50  },  // recuperación
  ],
  thresholds: {
    'http_req_failed':   ['rate<0.05'],    // menos del 5% de errores
    'http_req_duration': ['p(95)<3000'],   // 95% bajo 3s
  },
};

export function setup() {
  const headers = { 'Content-Type': 'application/json' };

  const origen = http.post(`${BASE_URL}/api/v1/auth/registro`, JSON.stringify({
    nombre: 'Stress', apellido: 'Origen',
    fechaNacimiento: '1990-01-01',
    correo: `stress_origen_${Date.now()}@test.com`,
    contrasena: 'stress123',
  }), { headers });

  const destino = http.post(`${BASE_URL}/api/v1/auth/registro`, JSON.stringify({
    nombre: 'Stress', apellido: 'Destino',
    fechaNacimiento: '1990-01-01',
    correo: `stress_destino_${Date.now()}@test.com`,
    contrasena: 'stress123',
  }), { headers });

  const origenData  = JSON.parse(origen.body);
  const destinoData = JSON.parse(destino.body);

  const login = http.post(`${BASE_URL}/api/v1/auth/login`, JSON.stringify({
    correo: JSON.parse(origen.request.body).correo,
    contrasena: 'stress123',
  }), { headers });

  const token = JSON.parse(login.body).token;
  const authHeaders = { 'Content-Type': 'application/json', 'Authorization': `Bearer ${token}` };

  // Recarga generosa para aguantar todo el test
  http.post(`${BASE_URL}/api/v1/recargas`, JSON.stringify({ monto: 999999999 }), { headers: authHeaders });

  return {
    token,
    cuentaOrigenId:  origenData.cuentas.find(c => c.divisa === 'COP').id,
    cuentaDestinoId: destinoData.cuentas.find(c => c.divisa === 'COP').id,
  };
}

export default function (data) {
  const headers = {
    'Content-Type': 'application/json',
    'Authorization': `Bearer ${data.token}`,
  };

  const res = http.post(`${BASE_URL}/api/v1/transferencias`, JSON.stringify({
    cuentaOrigenId:  data.cuentaOrigenId,
    cuentaDestinoId: data.cuentaDestinoId,
    monto: 1,
  }), { headers });

  check(res, {
    'sin errores 500': r => r.status !== 500,
    'respuesta válida': r => r.status === 201 || r.status === 422,
  });

  sleep(0.1);
}
