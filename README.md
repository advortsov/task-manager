```markdown
# Task Manager

## Локальный запуск

### 1. Запустить PostgreSQL и Kafka через Docker

```bash
docker-compose up -d postgres zookeeper kafka
```

### 2. Создать базу данных (если не создалась автоматически)

```bash
docker exec -it task-manager-postgres psql -U postgres -c "CREATE DATABASE task_manager;"
``` 

### 3. Запустить приложение

```bash
./gradlew bootRun
```

Или через IDE: запустить `TaskManagerApplication.java`

### 4. Проверить

- Swagger: http://localhost:8080/swagger-ui.html
- API: http://localhost:8080/api/v1/tasks

### Конфигурация по умолчанию

- **PostgreSQL:** localhost:5432, user/postgres:postgres/postgres
- **Kafka:** localhost:9092
- **Порт приложения:** 8080

### Если нужен другой профиль

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

### Остановка

```bash
docker-compose down
```

```