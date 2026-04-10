# 🏨 Hotel Service API

RESTful API сервис для управления отелями.

## 🚀 Запуск

```bash mvn spring-boot:run``` 

Порт: 8092
Context path: /property-view
API Base: http://localhost:8092/property-view/api

## 📚 API Эндпоинты

| Метод | URL | Описание |
|-------|-----|----------|
| GET | /hotels | Все отели |
| GET | /hotels/{id} | Отель по ID |
| GET | /search?city=minsk | Поиск |
| POST | /hotels | Создать отель |
| POST | /hotels/{id}/amenities | Добавить удобства |
| GET | /histogram/{param} | Статистика |

Параметры поиска: name, brand, city, country, amenities
Параметры гистограммы: city, country, brand, amenities

## 📝 Примеры

### Создать отель

```bash curl -X POST http://localhost:8092/property-view/hotels \ -H "Content-Type: application/json" \ -d '{ "name": "Test Hotel", "brand": "Hilton", "address": { "houseNumber": "10", "street": "Main St", "city": "Minsk", "country": "Belarus", "postCode": "220000" }, "contacts": { "phone": "+375123456789", "email": "test@test.com" }, "arrivalTime": { "checkIn": "14:00", "checkOut": "12:00" } }```

### Добавить удобства

```bash curl -X POST http://localhost:8092/property-view/hotels/1/amenities \ -H "Content-Type: application/json" \ -d '["Free WiFi", "Parking", "Pool"]'``` 

### Получить статистику по городам

```bash curl http://localhost:8092/property-view/histogram/city``` 

## 🛠 Технологии

- Java 21
- Spring Boot 4.0.5
- Spring Data JPA
- H2 Database
- Liquibase
- MapStruct
- Lombok

## 🔗 Доступ

- Swagger: http://localhost:8092/property-view/swagger-ui.html
- H2 Console: http://localhost:8092/property-view/h2-console
- JDBC URL: jdbc:h2:mem:hoteldb
- User: sa
- Password: (empty)
