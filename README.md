# Java ORM LMS

Учебная REST-платформа на Java 21, Spring Boot, Spring Data JPA (Hibernate) и PostgreSQL. Преподаватели ведут курсы, уроки, задания и тесты. Студенты записываются на курсы, сдают работы, проходят тесты и оставляют отзывы.

## Запуск через Docker

Требуется запущенный Docker Desktop или Docker Engine с Compose

**Windows (PowerShell)**

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
```

**Linux и macOS**

```sh
if [ ! -f .env ]; then cp .env.example .env; fi
```

Откройте `.env` и задайте значение `LMS_DB_PASSWORD` для локальной БД. Затем запустите оба контейнера. Команды одинаковы для всех трёх систем.

```sh
docker compose up -d --build
docker compose logs -f app
```

После запуска приложения откройте [Swagger UI](http://localhost:8080/). [Список курсов в JSON](http://localhost:8080/api/courses) и [спецификация OpenAPI](http://localhost:8080/v3/api-docs) доступны по отдельным адресам. В Swagger выберите метод, нажмите **Try it out**, заполните параметры и нажмите **Execute**.

Compose дождётся готовности PostgreSQL. Подключение к нему идёт по внутренней сети Compose. Данные хранятся в томе `lms-data`. Команда `docker compose down` останавливает приложение и сохраняет том. Чтобы использовать другой HTTP-порт, задайте `LMS_HTTP_PORT` в `.env`.

## Демо-сценарий

На пустой базе профиль `dev` создаёт преподавателя `teacher`, студентов `student` и `student2`, два курса, уроки, задание, тест, оценённое решение, результат теста и отзыв. У первого студента уже есть запись на курс «Основы Hibernate». Для демонстрации отправки нового решения используйте второго студента. Чтобы отключить начальное наполнение, задайте `LMS_DEMO_ENABLED=false`.

1. Откройте `GET /api/users` и `GET /api/courses` и возьмите ID пользователя `student2` и курса «Основы Hibernate».
2. Вызовите `POST /api/enrollments` с полями `courseId` и `studentId`. Проверьте запись через `GET /api/courses/{id}/students`.
3. Откройте `GET /api/courses/{id}/outline`. Возьмите ID задания из `modules[].lessons[].assignments[]` и ID теста из `modules[].quiz`.
4. Вызовите `POST /api/assignments/{id}/submissions` с `studentId` и `content`. Для оценки используйте `PUT /api/submissions/{id}/grade` с полями `teacherId`, `score` и `feedback`. Верхний предел оценки берётся из задания.
5. Запросите `GET /api/quizzes/{id}/content`, выберите варианты ответа и вызовите `POST /api/quizzes/{id}/attempts`. Результат доступен в ответе и по адресу из заголовка `Location`.
6. Оставьте отзыв через `POST /api/courses/{id}/reviews`, передав `studentId`, `rating` от 1 до 5 и необязательный `comment`.

Пример тела попытки. Подставьте значения из ответа с содержимым теста и списка пользователей.

```json
{
  "studentId": 3,
  "answers": [
    { "questionId": 1, "optionIds": [1] }
  ]
}
```

За вопрос начисляется один балл при точном совпадении вариантов. Пропущенные вопросы дают ноль. Сохраняются число верных ответов, общее число вопросов и дата попытки. Повторные попытки тестирования разрешены. Для домашнего задания допускается одна работа на студента, есть проверка дедлайна.

## Проверка через Postman

1. В Postman нажмите **Import** и выберите [коллекцию Java ORM LMS](postman/Java%20ORM%20LMS.postman_collection.json).
2. По умолчанию переменная `baseUrl` равна `http://localhost:8080`. Если вы изменили HTTP-порт, поправьте её в настройках коллекции.
3. Откройте **Run collection** и запустите папки по порядку. Для ручной проверки отправляйте запросы кнопкой **Send** в том же порядке. ID созданных объектов сохраняются в переменных коллекции автоматически.

Коллекция проверяет CRUD курса, запись и отписку, сдачу и оценку задания, тест с результатами 0% и 100%, отзыв и ожидаемые ошибки. Последняя папка удаляет только данные текущего прогона. Снимите её в Runner, если хотите оставить созданный курс для просмотра.
![image info](./screenshot/postman_imported_collection.png)
## REST API

Для ресурсов ниже доступны `GET /api/{resource}`, `POST /api/{resource}`, а также `GET`, `PUT` и `DELETE` по `/api/{resource}/{id}`. `PUT` принимает полное тело ресурса.

| Ресурс | Поля запроса |
| --- | --- |
| `users` | `username`, `email`, `role` (`STUDENT`, `TEACHER`, `ADMIN`) |
| `profiles` | `userId`, `fullName`, `bio`, `avatarUrl` |
| `categories` | `name`, `description` |
| `tags` | `name` |
| `courses` | `categoryId`, `instructorId`, `title`, `description`, `tagIds` |
| `modules` | `courseId`, `title`, `position` |
| `lessons` | `moduleId`, `title`, `content`, `position` |
| `assignments` | `lessonId`, `title`, `description`, `dueAt` (ISO 8601 UTC, необязателен), `maxScore` |
| `quizzes` | `moduleId`, `title` |
| `questions` | `quizId`, `text`, `type` (`SINGLE_CHOICE` или `MULTIPLE_CHOICE`) |
| `answer-options` | `questionId`, `text`, `correct`. Ответы API не включают признак правильности |

| Метод и путь | Назначение |
| --- | --- |
| `GET /api/courses/{id}/outline` | Модули, уроки, задания и тесты курса |
| `POST /api/enrollments` | Записать студента на курс |
| `GET, DELETE /api/enrollments/{id}` | Посмотреть запись или отписаться |
| `GET /api/courses/{id}/students` | Студенты курса |
| `GET /api/users/{id}/courses` | Курсы студента |
| `POST, GET /api/assignments/{id}/submissions` | Сдать решение или посмотреть работы по заданию |
| `GET /api/submissions/{id}` | Работа и её оценка |
| `PUT /api/submissions/{id}/grade` | Выставить или обновить оценку |
| `GET /api/users/{id}/submissions` | Решения студента |
| `GET /api/quizzes/{id}/content` | Вопросы и варианты ответа |
| `POST, GET /api/quizzes/{id}/attempts` | Пройти тест или посмотреть попытки |
| `GET /api/quiz-results/{id}` | Результат конкретной попытки |
| `GET /api/courses/{id}/quiz-results` | Результаты по курсу |
| `GET /api/users/{id}/quiz-results` | Результаты студента |
| `POST, GET /api/courses/{id}/reviews` | Добавить или прочитать отзывы о курсе |
| `GET, PUT, DELETE /api/reviews/{id}` | Прочитать, изменить или удалить отзыв |

Создание возвращает `201 Created` с `Location`, удаление - `204 No Content`. Ошибки возвращаются как `application/problem+json` с полем `detail`, а ошибки валидации содержат ещё и `fields`. Основные коды ошибок - `400` для некорректного запроса, `403` для нарушения учебного правила, `404` для отсутствующего объекта, `409` для дубликата или конфликта с зависимыми данными.

Роли используются в бизнес-правилах. Учебное API принимает ID участников прямо в запросах и работает без аутентификации. В Compose HTTP-порт привязан к localhost.

## Архитектура и БД

Исходники расположены в Maven-модуле `Java_ORM_LMS`.

| Пакет | Ответственность |
| --- | --- |
| `entity` | 15 сущностей JPA, внешние ключи, каскады и уникальные ограничения |
| `repository` | 15 Spring Data репозиториев и запросы по связям |
| `service` | Транзакции, правила учебных сценариев, преобразование сущностей в DTO |
| `api` | DTO входных запросов и ответов |
| `web` | REST-контроллеры и централизованная обработка ошибок |
| `config` | Начальное наполнение базы в профиле `dev` |

```mermaid
erDiagram
    USER ||--o| PROFILE : "профиль"
    USER ||--o{ COURSE : "преподаёт"
    CATEGORY ||--o{ COURSE : "содержит"
    COURSE ||--o{ COURSE_TAGS : "имеет метки"
    TAG ||--o{ COURSE_TAGS : "отмечает курс"
    COURSE ||--o{ MODULE : "включает"
    MODULE ||--o{ LESSON : "включает"
    LESSON ||--o{ ASSIGNMENT : "содержит"
    COURSE ||--o{ ENROLLMENT : "принимает"
    USER ||--o{ ENROLLMENT : "записывается"
    ASSIGNMENT ||--o{ SUBMISSION : "принимает"
    USER ||--o{ SUBMISSION : "сдаёт"
    MODULE ||--o| QUIZ : "включает"
    QUIZ ||--o{ QUESTION : "содержит"
    QUESTION ||--o{ ANSWER_OPTION : "предлагает"
    QUIZ ||--o{ QUIZ_SUBMISSION : "имеет результаты"
    USER ||--o{ QUIZ_SUBMISSION : "проходит"
    COURSE ||--o{ COURSE_REVIEW : "получает"
    USER ||--o{ COURSE_REVIEW : "оставляет"
```

`course_tags` - таблица связи `@ManyToMany`. Запись на курс хранится собственной сущностью `Enrollment`. Уникальные пары защищают от дублирования записей, отзывов и решений. Удаление курса каскадно удаляет его содержимое, записи, работы, результаты и отзывы. Общие объекты (пользователи, категории, теги) сохраняются. Удаление используемой категории, тега или пользователя блокируется внешним ключом. При отписке пройденные тесты и сданные работы сохраняются.

Коллекции объявлены с `FetchType.LAZY`, а `spring.jpa.open-in-view=false`. Сервисы читают вложенные данные и формируют DTO внутри транзакции. Тест с отсоединённой сущностью воспроизводит `LazyInitializationException` и проверяет, что запрос структуры курса работает после закрытия транзакции.

## Тестирование и IntelliJ IDEA
В IntelliJ IDEA откройте `Java_ORM_LMS/pom.xml` как Maven-проект, выберите JDK 21. Для unit и интеграционных тестов с H2 достаточно JDK. Зависимости скачивает Maven Wrapper.

```powershell
cd Java_ORM_LMS
.\mvnw.cmd clean verify
```

В Linux и macOS используйте `sh ./mvnw clean verify`. Набор проверяет CRUD, каскады, ограничения уникальности, LAZY, логику записи и оценивания, валидацию и подсчёт баллов. Отчёты Surefire сохраняются в `Java_ORM_LMS/target/surefire-reports`. GitHub Actions выполняет тесты с H2 и PostgreSQL 17, проверяет Java-код через Checkstyle, собирает образ и сохраняет JAR в артефактах запуска.

Те же интеграционные тесты запускаются на отдельной базе PostgreSQL через `LMS_TEST_DB_URL`, `LMS_TEST_DB_USER` и `LMS_TEST_DB_PASSWORD`. Профиль `test` пересоздаёт таблицы приложения при запуске и удаляет их после тестов. Используйте отдельную тестовую базу. Для запуска `Main` из IntelliJ с собственным PostgreSQL создайте базу и укажите `LMS_DB_URL`, `LMS_DB_USER`, `LMS_DB_PASSWORD` в конфигурации запуска. Профиль `dev` обновляет схему через Hibernate.
