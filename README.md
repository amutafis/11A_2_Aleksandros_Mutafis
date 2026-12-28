# ПейТУЕС

Опростен електронен портфейл по модела на Paysera: сметка с IBAN в евро, преводи, заявки за плащане и
администратор, който одобрява преводите към други банки.

Общ проект за 11 клас (Разработка на софтуер, ООП, Бази данни, ВОТ). Александрос Мутафис, 11А, №2.

## Пускане

Нужен е само [Docker](https://docs.docker.com/get-docker/).

1. Копирайте `.env.example` като `.env` и сменете паролите в него:
   ```
   cp .env.example .env
   ```
2. Пуснете базата и приложението:
   ```
   docker compose up --build
   ```
3. Отворете <http://localhost:8080>.

Администраторът влиза с `ADMIN_EMAIL` и `ADMIN_PASSWORD` от `.env`. Клиентите се регистрират сами и започват
със сумата от `STARTING_BALANCE`: в проекта няма внасяне на пари, затова тя служи само за демонстрация.

Спиране: `docker compose down`. С `docker compose down -v` се изтриват и данните; това е нужно и след промяна в
`db/schema.sql`, защото схемата се изпълнява само върху празна база.

## Тестове

Нужна е Java 21. Базата не е необходима, защото тестовете ползват хранилища в паметта.

```
./mvnw test
```

Под Windows командата е `mvnw.cmd test`.

## Какво може приложението

| Use case | Кой | Правила |
|---|---|---|
| Регистрация и вход | клиент | Имейлът е уникален, паролата се пази само хеширана (BCrypt), всеки клиент получава сметка с IBAN. |
| Вътрешен превод | клиент | Парите пристигат веднага. Не може над наличността и към собствената сметка. |
| Превод към друга банка | клиент, администратор | Сумата се удържа веднага и чака решение. При отказ се връща. |
| История | клиент | Филтър по посока и статус. |
| Заявка за плащане | клиент | Платецът я плаща или отказва, а изпратилият я може да я оттегли, докато чака. |
| Блокиране на клиент | администратор | Блокираният не може да влиза, да превежда и да иска плащания, но може да получава пари. |

## Архитектура

```mermaid
flowchart TB
  WEB["<b>web</b><br/>контролери и HTML шаблони"]
  SVC["<b>service</b><br/>use case-и и бизнес правила"]
  REPO["<b>repository</b><br/>интерфейси"]
  JDBC["<b>persistence</b><br/>JDBC реализация"]
  MEM["<b>In-memory реализация</b><br/>само в тестовете"]
  DB[("PostgreSQL")]
  WEB --> SVC --> REPO
  JDBC -. implements .-> REPO
  MEM -. implements .-> REPO
  JDBC --> DB
```

Зависимостите сочат само надолу. Всички слоеве ползват обектите от `domain` (`Money`, `Iban`, `Account`,
`Transaction`, `PaymentRequest`), а `domain` не зависи от никого.

- `web` чете формулярите и показва резултата. В него няма SQL и бизнес правила.
- `service` не знае нито за HTTP, нито за PostgreSQL.
- `persistence` е единственото място със SQL.
- `App` създава всички обекти и ги свързва през конструкторите им.

## База данни

Схемата е в [`db/schema.sql`](db/schema.sql). Тя разширява [модела от фаза 1](docs/ER_diagrama_PayTUES.pdf) с блокиране на
клиенти, основание на превода и заявки за плащане. Описанието на идеята е в [документа от фаза 1](docs/Faza1_PayTUES.pdf).

```mermaid
erDiagram
  USERS ||--o{ ACCOUNTS : "притежава"
  ACCOUNTS ||--o{ TRANSACTIONS : "изпраща"
  ACCOUNTS |o--o{ TRANSACTIONS : "получава"
  USERS |o--o{ TRANSACTIONS : "одобрява"
  USERS ||--o{ PAYMENT_REQUESTS : "иска"
  USERS ||--o{ PAYMENT_REQUESTS : "плаща"
  TRANSACTIONS |o--o| PAYMENT_REQUESTS : "изпълнява"
  USERS {
    bigserial id PK
    varchar email UK
    varchar password_hash
    varchar full_name
    varchar role
    boolean blocked
  }
  ACCOUNTS {
    bigserial id PK
    bigint user_id FK
    varchar iban UK
    numeric balance
  }
  TRANSACTIONS {
    bigserial id PK
    bigint from_account_id FK
    bigint to_account_id FK
    varchar external_iban
    numeric amount
    varchar description
    varchar status
    timestamptz created_at
    bigint approved_by FK
    timestamptz decided_at
  }
  PAYMENT_REQUESTS {
    bigserial id PK
    bigint requester_id FK
    bigint payer_id FK
    numeric amount
    varchar description
    varchar status
    timestamptz created_at
    bigint transaction_id FK
  }
```

Как се пазят парите при едновременни преводи:

- Всеки превод е една транзакция в базата: или се записват и двата баланса, и самият превод, или нищо.
- Сметките се заключват с `SELECT ... FOR UPDATE`, преди да се прочете балансът.
- Двете сметки се заключват винаги в един и същ ред (по id), за да няма deadlock.
- `CHECK (balance >= 0)` е последна защита, дори в кода да има грешка.

## Design patterns

**Strategy** (`TransferMethod`, `InternalTransferMethod`, `ExternalTransferMethod`)
- Проблем: преводът се изпълнява различно според банката на получателя: веднага или след одобрение.
- Защо е подходящ: `TransferService` прави общите проверки и избира начина според IBAN-а, без да знае подробностите.
  Нов вид превод е нов клас и един ред в `App`.

**Repository** (интерфейсите в `repository`, реализациите в `persistence`)
- Проблем: бизнес логиката не бива да зависи от PostgreSQL и трябва да се тества без база.
- Защо е подходящ: услугите работят с интерфейси. Приложението им подава JDBC реализация, а тестовете подават
  реализация в паметта.

**Unit of Work** (`UnitOfWork`, реализиран от `Database`)
- Проблем: един превод променя няколко таблици, а бизнес логиката не бива да управлява JDBC връзки.
- Защо е подходящ: услугата казва кои операции са едно цяло, а `Database` прави commit или rollback. Плащането на
  заявка се присъединява към същата транзакция като превода, така че няма платена заявка без превод.

**Adapter** (`PasswordHasher`, `BCryptPasswordHasher`)
- Проблем: библиотеката jBCrypt предлага само статични методи, които не могат да се подменят в тест.
- Защо е подходящ: адаптерът ги представя като наш интерфейс, а тестовете ползват бърза замяна.

## Технологии

Java 21, Maven, [Javalin](https://javalin.io) (уеб сървър), JMustache (HTML шаблони), JDBC с HikariCP,
PostgreSQL 16, JUnit, Docker Compose.
