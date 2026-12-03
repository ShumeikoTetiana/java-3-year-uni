# Photo Gallery — ЛР1 (Spring Security) + ЛР2 (Unit-тести)

Персональний хмарний сервіс для зберігання фото: альбоми, теги, рівні доступу (PRIVATE / SHARED / PUBLIC).
Кожен користувач бачить лише свої альбоми та фото (ізоляція за `preferred_username`).

## Структура
```
src/main/java/com/gallery
 ├─ config/       SecurityConfig, OpenApiConfig
 ├─ controller/   AlbumController, PhotoController, TagController
 ├─ dto/          *Request / *Response / TagDto (records)
 ├─ mapper/       MapStruct: AlbumMapper, PhotoMapper, TagMapper
 ├─ model/        Album, Photo, Tag, AccessLevel
 ├─ repository/   Spring Data JPA
 ├─ service/      AlbumService, PhotoService, TagService
 ├─ exception/    NotFoundException, GlobalExceptionHandler
 └─ GalleryApplication.java
src/main/resources
 ├─ db.changelog/ Liquibase (master + changes/001-init-schema.yaml)
 ├─ static/index.html   простий UI
 └─ application.yml
src/test/java/com/gallery/service   Unit-тести (ЛР2)
postman/Gallery.postman_collection.json
```

## Запуск
1. Postgres: база `gallery`, користувач `postgres`. Пароль — у `application.yml` (`DB_PASSWORD`) або змінна середовища `DB_PASSWORD`.
2. Keycloak: `docker compose up -d` → http://localhost:8180 (admin / admin).
3. Налаштування Keycloak:
   - Створити realm **gallery**.
   - Realm roles: **USER**, **ADMIN**.
   - Users: `alice` / `alice` (роль USER) та `admin1` / `admin1` (роль ADMIN) — Credentials → пароль, Temporary = Off.
   - Clients → Create: `gallery-app`, Client authentication = **On**, Standard flow + **Direct access grants** = On,
     Valid redirect URIs: `http://localhost:8080/login/oauth2/code/keycloak`. Секрет — вкладка Credentials.
   - Client scopes → `roles` → Mappers → `realm roles`: увімкнути **Add to ID token** та **Add to userinfo**
     (щоб ролі потрапляли у UI-логін).
4. Задати секрет: `KEYCLOAK_CLIENT_SECRET=<secret>` (або у `application.yml`).
5. `mvn spring-boot:run` → http://localhost:8080 (UI, редирект на Keycloak). Swagger: `/swagger-ui.html`.

Postman: імпортувати колекцію, у змінних колекції вказати `clientSecret`, запустити папки по порядку (Runner).

## ЛР1 — де що
| AC | Реалізація |
|----|-----------|
| 1 | Controller/Service/Repository/Entity/DTO + MapStruct (`mapper/`) |
| 2 | Liquibase `db.changelog/`, `ddl-auto: validate` |
| 3 | `static/index.html` |
| 4 | `oauth2Login` у `SecurityConfig` (редирект на Keycloak) |
| 5 | `oauth2ResourceServer().jwt()` — `Authorization: Bearer <token>` |
| 6 | `DELETE /api/tags/**` → `hasRole("ADMIN")` у `SecurityFilterChain` (USER отримує 403) |
| 7 | `@PreAuthorize("hasRole('ADMIN')")` на `PhotoService.getAllForAdmin()` (`GET /api/photos/admin/all`; фільтр пускає всіх автентифікованих, метод блокує USER) |
| 8 | Postman-колекція |

## ЛР2 — Unit-тести
Запуск: `mvn test`. Звіт покриття: `target/site/jacoco/index.html` (сервіси ≈ 100%).
Тести: `AlbumServiceTest`, `PhotoServiceTest`, `TagServiceTest` — Mockito (`@Mock/@InjectMocks`), без Spring-контексту, БД і мережі;
кожен публічний метод має позитивний і негативний тест; побічні ефекти перевіряються через `verify`/`ArgumentCaptor`.

**AC4 (доказ, що тест справді перевіряє логіку):**
1. У `AlbumService.getOwnedEntity` змінити `album.getOwner().equals(owner)` на `!album.getOwner().equals(owner)`.
2. `mvn test` → тести падають → зробити скріншот.
3. Повернути код назад → `mvn test` → усе зелене → (за бажанням) другий скріншот.

## ЛР3 — Кастомні анотації
Три анотації, кожна своєї категорії (`src/main/java/com/gallery/annotation/`):

| Тип | Анотація | Що робить | Де використана |
|-----|----------|-----------|----------------|
| 1. Bean Validation | `@ValidPhotoAccess` + `validation/PhotoAccessValidator` | PUBLIC-фото має мати ≥ 1 тег і https-URL; повідомлення пояснюють причину | `dto/PhotoRequest` (на рівні класу) |
| 2. Композитна | `@PostCreated` = `@PostMapping` + `@ResponseStatus(CREATED)` | один рядок замість двох у кожному create-методі | `create` у `AlbumController`, `PhotoController`, `TagController` |
| 3. Резолвер аргументів | `@CurrentUser` + `resolver/CurrentUserArgumentResolver` | підставляє ім'я автентифікованого користувача замість `Principal principal` + `principal.getName()` | `AlbumController`, `PhotoController` |

Реєстрація резолвера: `config/WebMvcConfig`. Приховування `@CurrentUser` зі Swagger: `config/OpenApiConfig`.

Тести (`mvn test`, без БД і Keycloak):
- `validation/PhotoAccessValidatorTest`: AC1-AC3
- `controller/AlbumControllerTest`: AC4-AC5 (композитна) і AC8 (резолвлене значення використовується)
- `controller/PhotoControllerTest`: constraint у справжньому запиті (400 з поясненням) і AC8
- `resolver/CurrentUserArgumentResolverTest`: AC6-AC7

## ЛР4 — AOP (анотація + аспект)
Три пари «анотація + аспект» (`annotation/` і `aspect/`). Аспекти вмикає `config/AopConfig` (`@EnableAspectJAutoProxy`).

| Анотація | Аспект і advice | Що робить | Де застосована |
|----------|-----------------|-----------|----------------|
| `@RateLimited(maxCalls, perSeconds)` | `RateLimitAspect`, **@Around** | не більше N викликів за вікно на користувача; інакше `proceed()` не викликається і повертається 429 | `PhotoService.create` (5 за 60 с) |
| `@Retry(maxAttempts, retryFor, delayMillis)` | `RetryAspect`, **@Around** | повторює метод при тимчасових помилках БД (`TransientDataAccessException`) | `create` у `PhotoService`, `AlbumService`, `TagService` |
| `@AuditTrail("action")` | `AuditAspect`, **@AfterReturning + @AfterThrowing** | пише в журнал `AUDIT`: користувач, дія, метод, SUCCESS або FAILED | `create/update/delete` у всіх трьох сервісах |

Порядок аспектів (`@Order`): Audit(1) → RateLimit(2) → Retry(3) → `@Transactional`.
Аудит найзовнішній і бачить відмови; Retry зовні транзакції, тож кожна спроба в новій транзакції.

Тести (`src/test/java/com/gallery/aspect/`):
- `RateLimitAspectTest`, `RetryAspectTest`, `AuditAspectTest`: модульні, mock `ProceedingJoinPoint`/`JoinPoint`, без Spring;
  перевіряють, чи викликається `proceed()` і що відбувається, якщо ні.
- `AspectProxyTest`: мінімальний Spring-контекст (без `@SpringBootTest` і БД). Показує **self-invocation**:
  `work()` з анотацією через проксі (зовнішній виклик) пише аудит, а `this.work()` з іншого методу цього ж класу
  не пише нічого й без помилок. Також показано виправлення через `AopContext.currentProxy()`.

Ручна перевірка: у консолі застосунку рядки `AUDIT user=... action=photo.create ... outcome=SUCCESS`;
шосте створення фото за хвилину повертає 429 (`Rate limit exceeded: at most 5 calls per 60 seconds`).

## ЛР5 — Асинхронність (@Async)
- `config/AsyncConfig` — `@EnableAsync`, пул `gallery-async-` (core 2, max 4, черга 10), логування помилок void-методів.
- `service/NotificationService` — `@Async void`: лист після завантаження фото (fire-and-forget), викликається з `PhotoService.create`.
- `service/MediaService` — `@Async CompletableFuture`: мініатюра і скан (по ~1с).
- `service/PhotoProcessingService` — запускає обидві паралельно, `thenCombine`, `exceptionally`, `orTimeout(5с)`.
- `POST /api/photos/{id}/process` (кнопка «Обробити» в UI); пул повний → 503, тайм-аут → 503.
- Тести: `src/test/java/com/gallery/async/AsyncTest`.

## ЛР6 — Quartz Scheduler
- Схема QRTZ_* — Liquibase (`changes/002-quartz-schema.sql`, `003-quartz-and-reports.yaml`); Spring: `initialize-schema: never`, JDBC job store.
- `config/QuartzConfig` — JobDetail і Trigger в одному місці. `statsReport` має 2 тригери (щодня 23:00 Kyiv + щохвилини для демо, `reportType` перевизначається), `reportCleanup` — 1 (щоночі 03:00 Kyiv, `retentionDays=30`).
- `job/*` — "легкі" завдання: читають JobDataMap і викликають один метод `ReportService`; `@DisallowConcurrentExecution`.
- Ідемпотентність: звіт унікальний за (дата, тип); очищення повторно нічого не видаляє.
- Збій: `JobExecutionException(e, false)` — помилка логується, наступний запуск за розкладом.
- Тести: `src/test/java/com/gallery/job/QuartzTest`.

## ЛР7 — Multi-module Maven
Структура: `pom.xml` (packaging pom, `<modules>`, спільний `spring-boot-starter-test`) і модулі:
- `common` — лише спільні DTO (`ProcessingReport`, `ReportDto`), звичайний jar;
- `gallery-service` — альбоми, фото, теги, безпека, async, AOP (порт **8080**);
- `report-service` — Quartz-звіти (порт **8081**, `GET /api/reports`).

Кожен сервіс має свій main, `application.yml`, тести, `Dockerfile` і `spring-boot-maven-plugin` у власному pom. Сервіси не залежать один від одного (лише від `common`).
Збірка: `mvn verify` з кореня. Запуск: `mvn -pl gallery-service spring-boot:run`, `mvn -pl report-service spring-boot:run`.
Docker (з кореня): `docker build -f gallery-service/Dockerfile -t gallery-service .`

## ЛР8 — Message brokers (RabbitMQ)
- Брокер: RabbitMQ у `docker-compose.yml` (`docker compose up -d rabbitmq`, UI: http://localhost:15672, guest/guest).
- `gallery-service` (producer) публікує `GalleryEvent` (DTO у `common`) після commit: `photo.created`, `photo.deleted`, `album.created` (`EventPublisher`, `@TransactionalEventListener(AFTER_COMMIT)`).
- `report-service` (consumer) читає чергу `report.gallery-events`, зберігає подію в `activity_events` (ідемпотентно за `eventId`), список: `GET http://localhost:8081/api/activity`.
- Адреса брокера: `RABBITMQ_HOST` (за замовчуванням `localhost`, у compose — `rabbitmq`).
- Черга durable і оголошена в обох сервісах, тому події не губляться, поки consumer зупинений.

## ЛР9 — Interservice communication
- `common/src/main/proto/stats.proto` — gRPC-контракт (Java-класи генеруються при збірці в `target`).
- `report-service` (B) віддає дані через REST (`/api/reports/{date}/{type}`, `/api/activity/count`, `/api/activity/latest`) і gRPC (`StatsService`, порт 9090, вимкнено за замовчуванням: `gallery.grpc.server.enabled=true`). Відсутній звіт — HTTP 404 / gRPC `NOT_FOUND`.
- `gallery-service` (A): порти `ReportLookup`, `ActivityLookup`; адаптери `HttpStatsAdapter` (`@HttpExchange`) і `GrpcStatsAdapter`; вибір через `gallery.stats.client=http|grpc` (невідоме значення — помилка старту).
- Адреси й тайм-аути в `application.yml`; `REPORT_HTTP_URL`, `REPORT_GRPC_TARGET` перевизначають адреси.
- `NotFoundException` → 404, `ServiceUnavailableException` → 503 (`GlobalExceptionHandler`).
- Ендпоінти A: `GET /api/stats/report?date=YYYY-MM-DD`, `/api/stats/activity/count`, `/api/stats/activity`.

## ЛР10 — Resilience
- `gallery-service`: `stats/ResilientStatsSource` (`@Primary`, декоратор над адаптером ЛР9) з `@Retry` і `@CircuitBreaker` (Resilience4j); контролери й сервіси його не знають. Retry — лише `ServiceUnavailableException`; `NotFoundException` не є збоєм. Брейкер відкритий → fallback кидає `CircuitOpenException` → HTTP 503. Усі числа — `resilience4j.*` в `application.yml`; кожна спроба retry і кожен перехід стану брейкера логуються (`config/ResilienceLoggingConfig`).
- Idempotency-Key: `POST /api/photos` з заголовком `Idempotency-Key`; відповідь зберігається в `idempotency_keys` (унікально за користувач + ключ), повтор повертає збережену відповідь без створення; помилки не зберігаються; без заголовка — як раніше (`IdempotencyService`).
- ShedLock: `report-service`, `job/ActivitySummaryTask` (`@Scheduled` + `@SchedulerLock`), блокування в таблиці `shedlock` (`JdbcTemplateLockProvider`); параметри — `gallery.scheduler.*`.

## ЛР11 — Auditing
- Audit fields: `model/Auditable` (`createdAt/By`, `updatedAt/By`) для `Album`, `Photo`, `Tag`; користувач — `config/SecurityAuditorAware` (з `SecurityContext`, немає користувача → `system`).
- History: Hibernate Envers (`@Audited`, `model/AuditRevision` з автором і часом ревізії); `@NotAudited` на `updatedAt` — час зміни вже є в ревізії. `GET /api/history/{albums|photos|tags}/{id}` — тільки ADMIN.
- Імпорт CSV: Spring Batch (`batch/*`), job `albumImport` (`name,description,owner`), chunk і ліміт skip — `gallery.import.*`; файли беруться з `gallery.import.dir` (`./import`), ім'я файлу валідується (path traversal). Імпорт виконується від імені `csv-import`.
  - `POST /api/import/albums?file=albums.csv[&force=true]` → 202 `{executionId}`; повторний імпорт того самого файлу → 409; `GET /api/import/{executionId}` → статус і лічильники read/write/filter/skip. Обидва ендпоінти — ADMIN.
- Схема таблиць (audit, Envers, Spring Batch) — Liquibase `003-audit.yaml`, `004-batch-schema.yaml`; `spring.batch.jdbc.initialize-schema=never`.

## ЛР12 — Reporting
- Шаблони FreeMarker: `templates/pdf/*.ftlh` (стилі — `styles.ftlh`, підключається через `#include`); PDF — openhtmltopdf (`pdf/PdfRenderer`), шрифт DejaVu Sans вбудовано, наявність перевіряється при старті. Дані для друку — окремі класи (`AlbumCardData`, `PhotosReportData`, `AlbumCertificateData`), дати й підсумки рахуються в Java (`pdf/PdfDocumentService`, зона `gallery.report.zone`).
- `GET /api/albums/{id}/pdf` — картка альбому (власник).
- `GET /api/reports/photos.pdf` — адмін-звіт (ADMIN): номери сторінок, заголовок таблиці на кожній сторінці; понад `gallery.report.max-rows` → 413.
- Помилка шаблону або рендерингу → 500 з повідомленням, а не файл.
- `POST /api/albums/{id}/certificate` з `Idempotency-Key` — довідка зберігається в `exported_documents` (користувач + ключ); повтор, зокрема після перезапуску, повертає збережений PDF (`X-Idempotent-Replay: true`).
