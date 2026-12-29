# Mini banco: backend en Java + Spring Boot + PostgreSQL

## Cómo trabajar conmigo (Claude Code)
- Avanza un paso a la vez y espera mis preguntas antes de seguir.
- Explícame lo que generes: debo poder defenderlo en una entrevista.
- Yo quiero enfocarme en la BD, Docker, despliegue, CI/CD y pruebas de carga.

## Historias de usuario y criterios de aceptación

**HU1. Registro**
Como persona, quiero registrarme con mis datos y la foto de mi documento, para tener una cuenta.
- El correo es único.
- La contraseña se guarda con BCrypt.
- Se crean 3 cuentas (COP, USD y EUR), cada una con saldo 0.
- Solo se usan documentos falsos.

**HU2. Autorización de menores**
Como acudiente, quiero autorizar la cuenta de un menor, para que la use de forma segura.
- Sin autorización, el menor no puede mover dinero.
- Por definir: cómo se identifica y verifica al acudiente.

**HU3. Inicio de sesión**
Como usuario, quiero que la app recuerde mi correo, para entrar solo con mi contraseña.
- El login correcto entrega un JWT que caduca en 15 minutos.
- La contraseña nunca se guarda en el dispositivo.

**HU4. Recarga por PSE (simulado)**
Como usuario, quiero recargar mi cuenta por PSE, para tener saldo para mis pagos.
- Solo recarga la cuenta en COP.
- El saldo sube solo si PSE aprueba.
- Una confirmación repetida no recarga dos veces.

**HU5. Envío de dinero**
Como usuario, quiero enviar dinero a otra cuenta, para pagar en tiendas o a otras personas.
- Se rechaza si no hay saldo, si el monto es 0 o negativo, o si el destino es la misma cuenta.
- El débito y el crédito ocurren juntos o no ocurren.
- Se puede enviar entre divisas distintas, usando la tasa de cambio vigente.
- La transacción guarda la tasa usada y los dos montos.

**HU6. Recepción de dinero**
Como usuario, quiero recibir dinero, para cobrar mi sueldo y lo que me deben.
- El saldo se actualiza al completarse la transferencia.

**HU7. Historial**
Como usuario, quiero ver mis envíos, recibos y recargas, para llevar mis cuentas claras.
- Ordenados por fecha, con paginación.
- Solo veo mis propios movimientos.

## Atributos de calidad (escenarios)
Las cifras, salvo los 2 s, son propuestas y se pueden cambiar.

| Atributo | Estímulo y ambiente | Respuesta | Medida |
|---|---|---|---|
| Desempeño | 200 usuarios transfiriendo a la vez | El sistema procesa los envíos | 95 % en menos de 2 s |
| Consistencia | Envíos simultáneos desde una cuenta | No se gasta más del saldo | 0 saldos negativos o descuadrados |
| Seguridad | Petición sin token válido o a datos ajenos | Se rechaza | 100 % rechazadas (401 o 403) |
| Recuperabilidad | La app cae en medio de un envío | La transacción se revierte | 0 transferencias a medias |

## Carpetas
config, controller, dto, entity, enums, exception, external, repository, service

## Orden
1. Proyecto Spring Boot (Web, Data JPA, PostgreSQL Driver, Validation, Security)
2. entity, enums, repository
3. dto, service, controller, exception
4. Conexión a PostgreSQL y Flyway
5. Login con JWT
6. PSE simulado
7. Pruebas unitarias y de integración
8. Docker, CI/CD con GitHub Actions y despliegue
9. Pruebas de carga con k6

## Clases y atributos

### Entidades (entity)
**Usuario**
- id, nombre, apellido, fechaNacimiento, correo (único), contrasenaHash, fotoDocumento

**Cuenta**
- id, usuario, divisa, saldo (BigDecimal)

**Transaccion**
- id, cuentaOrigen (vacía en recargas), cuentaDestino, montoOrigen, montoDestino (BigDecimal), tasaUsada, tipo, estado, fecha

**TasaCambio**
- id, divisaOrigen, divisaDestino, tasa (BigDecimal), fecha

### Enums (enums)
- Divisa: COP, USD, EUR
- TipoTransaccion: RECARGA, TRANSFERENCIA
- EstadoTransaccion: PENDIENTE, COMPLETADA, RECHAZADA

### Relaciones
- Un Usuario tiene 3 Cuentas, una por divisa (usuario + divisa no se repite).
- Cada Cuenta pertenece a un solo Usuario.
- Una Cuenta puede ser origen o destino de muchas Transacciones.
- Una Transaccion no se relaciona directamente con Usuario: se llega por la Cuenta.

### Reglas de divisas
- PSE solo recarga la cuenta en COP (cuentaOrigen y montoOrigen vacíos).
- Si las dos cuentas tienen la misma divisa, tasaUsada es 1.
- Las tasas son simuladas al principio.
