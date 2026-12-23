# Игротека настольных игр

Стек: PostgreSQL 19, Redis 7, Java 21, Spring Boot 4.2.0 (всё поднимается через Docker Compose).

## Сущности и схема (`sql/init/01_schema.sql`)

- Игра (Game)
   - long id (PK)
   - string title
- Книга правил (Rulebook)
   - long id (PK)
   - long game_id (FK, UNIQUE, связь 1:1 с Game)
   - string content
- Игровая сессия (GameSession)
   - long id (PK)
   - long game_id (FK, связь 1:N с Game)
   - timestamp played_at
- Игрок (Player)
   - long id (PK)
   - string name
- Участие (Participation) — связь N:M между Player и GameSession
   - long session_id (PK, FK на GameSession)
   - long player_id (PK, FK на Player)
   - int score
   - int place

Тестовые данные (`sql/init/02_seed.sql`) загружаются автоматически при первом старте БД.

## Запуск

```bash
docker compose up -d
```

Поднимутся Postgres, Redis и само приложение на `localhost:8080`.

## Проверка

1. Сущности со связями (`entity/`):
   ```bash
   curl "http://localhost:8080/api/games/rulebooks"           # 1:1
   curl "http://localhost:8080/api/sessions"                  # 1:N
   curl "http://localhost:8080/api/participations/search"     # N:M
   ```

2. Запрос из имени метода (`GameRepository.findByTitle`):
   ```bash
   curl -G "http://localhost:8080/api/games/by-title" --data-urlencode "title=Каркассон"
   ```

3. JPQL (`GameSessionRepository.findByGameTitle`):
   ```bash
   curl -G "http://localhost:8080/api/sessions/by-game" --data-urlencode "title=Каркассон"
   ```

4. Чистый SQL (`ParticipationRepository.findWinsByPlayerId`):
   ```bash
   curl "http://localhost:8080/api/participations/wins?playerId=2"
   ```

5. Criteria API (`ParticipationService.search`):
   ```bash
   curl "http://localhost:8080/api/participations/search?place=1"
   curl "http://localhost:8080/api/participations/search?place=1&minScore=70"
   curl "http://localhost:8080/api/participations/search?sessionId=1&playerId=1"
   ```
