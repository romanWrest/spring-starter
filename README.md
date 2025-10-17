# Spring Boot Starter Log

Пользовательский Spring Boot Starter для логирования и кэширования с поддержкой аспектов.

## Описание

Этот starter предоставляет набор аспектов для:
- Логирования ошибок базы данных
- Логирования исходящих HTTP запросов
- Измерения времени выполнения методов
- Кэширования результатов методов

## Состав starter

### Аннотации
- `@LogDatasourceError` - логирование ошибок при работе с источниками данных
- `@HttpOutcomeRequestLog` - логирование исходящих HTTP запросов
- `@Metric` - измерение времени выполнения методов
- `@Cached` - кэширование результатов методов

### Аспекты

- `LogDatasourceErrorAspect` - обработка ошибок с отправкой в Kafka
- `HttpOutcomeRequestLogAspect` - логирование HTTP запросов
- `MetricAspect` - контроль времени выполнения
- `CachedAspect` - кэширование данных

### Сервисы

- `LoggingService` (интерфейс) - сервис для отправки логов
- `CacheService` - сервис для управления кэшем

## Подключение

Добавьте зависимость в `pom.xml`:

```xml
<dependency>
    <groupId>roman.dev</groupId>
    <artifactId>spring-boot-starter-log</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Использование

### 1. Реализация LoggingService

Создайте реализацию интерфейса `LoggingService` в вашем микросервисе:

```java
@Service
public class LoggingServiceImpl implements roman.dev.starter.log.service.LoggingService {

    @Override
    public void sendLog(ServiceLogMessage logMessage, String logType) {
        // Отправка лога в Kafka или сохранение в БД
    }

    @Override
    public void logToConsole(ServiceLogMessage logMessage, String logType) {
        // Вывод лога в консоль
    }
}
```

### 2. Использование аннотаций

#### @LogDatasourceError

Логирование ошибок при работе с БД:

```java
@LogDatasourceError(logType = "ERROR")
public Account findAccountById(Long id) {
    return accountRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
}
```

#### @HttpOutcomeRequestLog

Логирование HTTP запросов:

```java
@HttpOutcomeRequestLog
public ResponseEntity<Account> getAccountInfo(Long accountId) {
    Account account = accountService.getAccount(accountId);
    return ResponseEntity.ok(account);
}
```

#### @Metric

Измерение времени выполнения:

```java
@Metric
public List<Transaction> processTransactions(List<Transaction> transactions) {
    // Долгая обработка
    return processedTransactions;
}
```

#### @Cached

Кэширование результатов:

```java
@Cached(cacheName = "accounts", useFirstParamAsKey = true)
public Account getAccountById(Long accountId) {
    return accountRepository.findById(accountId).orElse(null);
}
```

## Конфигурация

Добавьте параметры в `application.yml`:

```yaml
aspect:
  metric:
    execution-time-limit-ms: 1000  # Лимит времени выполнения (мс)
  cache:
    ttl-seconds: 300                # TTL для кэша (секунды)
```

## Автоконфигурация

Starter автоматически регистрирует все аспекты при наличии:
- `LoggingService` бин для аспектов логирования
- AspectJ в classpath

## Преимущества

1. **Устранение дублирования кода** - аспекты вынесены в общий модуль
2. **Единообразие** - все микросервисы используют одинаковые механизмы логирования
3. **Простота использования** - достаточно добавить аннотации
4. **Гибкость** - каждый микросервис реализует `LoggingService` под свои нужды

## Структура проекта

```
spring-boot-starter-log/
├── src/main/java/roman/dev/starter/log/
│   ├── annotation/       # Аннотации
│   ├── aspect/           # Аспекты
│   ├── config/           # Автоконфигурация
│   ├── dto/              # DTO для логов
│   └── service/          # Интерфейсы сервисов
└── src/main/resources/
    └── META-INF/
        └── spring.factories  # Регистрация автоконфигурации
```

## Версия

1.0.0

## Зависимости

- Spring Boot 3.5.5
- Spring AOP
- AspectJ
- Jackson
- Lombok
