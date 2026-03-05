# CashaGacha

CashaGacha es una app de coleccionables con mecánica gacha: tiradas diarias, rachas, colecciones por rareza, amigos/grupos y eventos de temporada.

## Stack

- **Backend:** Spring Boot (Java 17)
- **App móvil:** Flutter
- **Arquitectura:** monorepo (`backend/` + `mobile/` + `docs/`)

## Qué viene implementado en esta versión

### Backend (MVP funcional)

- Registro rápido de usuario
- Catálogo de figuritas por rareza
- Tirada diaria con bonus por racha
- Tiradas por anuncios (límite diario)
- Progreso de colección
- Leaderboard básico
- Recompensas por tareas
- Evento activo de ejemplo

### Mobile (base)

- Flujo de alta usuario
- Botón de tirada diaria
- Tirada por anuncio
- Vista de colección
- Leaderboard

## Estructura

```text
cashagacha/
  backend/
  mobile/
  docs/
```

## Ejecutar backend

> Requiere Java 17+ y Maven.

```bash
cd backend
mvn spring-boot:run
```

Backend base URL: `http://localhost:8080`

## Ejecutar app Flutter

```bash
cd mobile
flutter pub get
flutter run
```

Configura el `baseUrl` en `mobile/lib/main.dart` según dispositivo/emulador.

## Roadmap corto

- Autenticación real (JWT)
- Persistencia SQL + Redis
- Grupos y torneos completos
- Sistema de eventos estacionales configurable
- Integración de rewarded ads real
