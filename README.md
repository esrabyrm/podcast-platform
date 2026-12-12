# Платформа для подкастов

Учебный проект по дисциплине «Программирование на Kotlin».

## Запуск

1. Установите JDK 17 и PostgreSQL. Создайте базу `podcast_platform`.
2. Задайте переменные `PODCAST_DB_URL`, `PODCAST_DB_USER` и `PODCAST_DB_PASSWORD`. URL по умолчанию: `jdbc:postgresql://localhost:5432/podcast_platform`.
3. Для демонстрационных данных установите `SPRING_PROFILES_ACTIVE=demo` и задайте собственный пароль через `PODCAST_DEMO_PASSWORD`. Демо-профиль создаёт администратора `admin@example.test` и слушателя `listener@example.test`.
4. Выполните `.\gradlew.bat bootRun` в PowerShell или `./gradlew bootRun` в Linux. API доступен на порту 8080.
5. Для тестов выполните `.\gradlew.bat test`. Тесты используют отдельную базу H2 в памяти.

## API

Коллекции: `/api/podcasts`, `/api/episodes`, `/api/users`, `/api/subscriptions`, `/api/ratings`. Все поддерживают GET списка и объекта, POST, PUT, DELETE. Дополнительно: `GET /api/podcasts/search?title=технологии` и `GET /api/episodes/by-podcast/{id}`.

В Postman отправьте `POST /api/auth/login` с JSON `{"email":"admin@example.test","password":"<ваш пароль>"}`. Сохраняйте cookie сессии. Перед POST, PUT, DELETE и выходом получите `GET /api/csrf` и передайте полученный токен в указанном заголовке. Выход: `POST /api/auth/logout`. Администратор управляет данными, слушатель читает каталог подкастов и эпизодов. Ссылки на аудио хранятся как метаданные.
