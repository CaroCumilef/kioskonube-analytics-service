# kioskonube-analytics-service (puerto 8088)

Consume los tópicos Kafka y genera recomendaciones y métricas en tiempo real.

| Consumer group | Tópicos | Consumidores | Para qué |
|---|---|---|---|
| `analytics-recomendaciones` | kioskonube.navegacion | 3 (uno por partición) | Historial por usuario y recomendaciones (PostgreSQL) |
| `analytics-metricas` | kioskonube.navegacion + kioskonube.pagos | 1 | Métricas en memoria; al iniciar relee lo retenido |

- Manejo de errores: payload inválido → directo a `<tópico>.DLT`; error temporal → 2 reintentos (1 s) y luego DLT. Todo queda en el log.
- Idempotencia: `eventoId` único en `interacciones` (Kafka entrega al menos una vez).
- Dashboard: `http://<host>:8088/dashboard.html` (WebSocket `ws://<host>:8088/ws/metricas`).

| Método | Ruta | Descripción |
|---|---|---|
| GET | /recomendaciones | Recomendaciones del usuario del JWT |
| GET | /metricas | Foto de las métricas |
