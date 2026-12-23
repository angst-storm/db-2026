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

## Проверка (ДЗ 1)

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

## Кэширование карточки игры при запросе по ID

Запросы:

```bash
curl "http://localhost:8080/api/games/2" # промах
curl "http://localhost:8080/api/games/2" # попадание
curl -X PUT "http://localhost:8080/api/games/2" --data-urlencode "title=Колонизаторы Делюкс" # изменение имени
curl "http://localhost:8080/api/games/2" # промах
```

Полученный лог:

```
# промах
TRACE CacheInterceptor : No cache entry for key '2' in cache(s) [games]
Hibernate: select g1_0.id,g1_0.title from games g1_0 where g1_0.id=?
TRACE CacheInterceptor : Creating cache entry for key '2' in cache(s) [games]

# попадание (без SQL)
TRACE CacheInterceptor : Cache entry for key '2' found in cache(s) [games]
```

`redis-cli` — ключ кэша и его TTL:

```
$ docker exec redis redis-cli EXISTS "games::2"
1
$ docker exec redis redis-cli TTL "games::2"
55
```

```
# изменение имени
Hibernate: update games set title=? where id=?
TRACE CacheInterceptor : Invalidating cache key [2] for operation ... updateTitle(...) caches=[games]

# промах
TRACE CacheInterceptor : No cache entry for key '2' in cache(s) [games]
Hibernate: select g1_0.id,g1_0.title from games g1_0 where g1_0.id=?
```

## Лимит на создание участий

Не более 5 операций в минуту на игрока при добавлении участия в сессию.

Запросы:

```bash
for s in 23 24 25 26 27 28; do
  curl -X POST "http://localhost:8080/api/participations?sessionId=$s&playerId=1&score=20&place=1"
done
```

Шестой ответ: `429` с сообщением:

```json
{"timestamp":"2026-12-23T13:53:27.591Z","status":429,"error":"Too Many Requests",
 "message":"Превышен лимит: не более 5 операций в минуту. Попробуйте снова через 60 сек.",
 "path":"/api/participations"}
```

`redis-cli` — ключ лимита и его TTL:

```
$ docker exec redis redis-cli GET "rate:participation:player:1"
6
$ docker exec redis redis-cli TTL "rate:participation:player:1"
60
```

## Рейтинг игроков по сумме очков

Запросы:

```bash
curl "http://localhost:8080/api/ratings/top?n=5"
curl "http://localhost:8080/api/ratings/1"
```

Ответы:

```json
[{"playerId":2,"playerName":"Мария","score":332,"rank":1},
 {"playerId":4,"playerName":"Елена","score":299,"rank":2},
 {"playerId":1,"playerName":"Алексей","score":253,"rank":3},
 {"playerId":3,"playerName":"Дмитрий","score":215,"rank":4}]

{"playerId":1,"playerName":"Алексей","score":253,"rank":3}
```

Восстановление после потери Redis:

```bash
docker exec redis redis-cli FLUSHALL # потеря данных Redis
docker compose restart app
curl "http://localhost:8080/api/ratings/top?n=5"
```

```json
[{"playerId":2,"playerName":"Мария","score":332,"rank":1},
 {"playerId":4,"playerName":"Елена","score":299,"rank":2},
 {"playerId":1,"playerName":"Алексей","score":253,"rank":3},
 {"playerId":3,"playerName":"Дмитрий","score":215,"rank":4}]
```

## Таблица самопроверки

| Пункт задания | Класс / метод |
|---|---|
| Redis поднят и доступен | `docker-compose.yaml` — healthcheck сервиса `redis` |
| Кэширование карточки игры по id | `GameService.findById()`, `GameService.updateTitle()`, `GameController` (`GET`/`PUT /api/games/{id}`), `GameDto` |
| Лимит операций в минуту на игрока | `RateLimiter.checkLimit()`, `ParticipationService.add()` |
| Рейтинг игроков на Sorted Set | `RatingService` (`increment`/`top`/`rank`/`rebuild`), `RatingController`, `ParticipationRepository.sumScoresByPlayer()` |
