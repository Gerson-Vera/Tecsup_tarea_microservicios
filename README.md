# LMS - Migración de Monolito a Microservicios

Trabajo final: migración de un LMS monolítico a **microservicios con Spring Boot**, comunicación **síncrona con RestTemplate** y **asíncrona con Kafka**. El enunciado completo está en [TRABAJO_FINAL.md](TRABAJO_FINAL.md).

## Arquitectura

| Microservicio | Puerto | Base de datos | Puerto BD | Responsabilidad |
|---|---|---|---|---|
| user-service | 8081 | userdb | 5434 | Gestión de usuarios |
| course-service | 8083 | coursedb | 5435 | Gestión de cursos |
| enrollment-service | 8084 | enrollmentdb | 5436 | Gestión de matrículas |
| payment-service | 8085 | paymentdb | 5437 | Gestión de pagos |
| notification-service | 8086 | notificationdb | 5438 | Notificaciones por eventos |

> `product-service` (puerto 8082, productdb 5433) pertenece al laboratorio anterior y no forma parte del flujo LMS.

### Comunicación síncrona (RestTemplate)

- `enrollment-service` → `user-service` (validar usuario) y `course-service` (validar curso publicado)
- `payment-service` → `enrollment-service` (validar matrícula pendiente de pago)

### Comunicación asíncrona (Kafka)

| Topic | Evento | Producer | Consumers |
|---|---|---|---|
| lms.enrollment.events | ENROLLMENT_CREATED / ENROLLMENT_UPDATED | enrollment-service | notification-service |
| lms.payment.events | PAYMENT_APPROVED / PAYMENT_REJECTED | payment-service | enrollment-service, notification-service |
| lms.course.events | COURSE_PUBLISHED | course-service | notification-service |

### Flujo end-to-end

```
1. Admin crea y publica un curso        -> course-service emite COURSE_PUBLISHED
2. Cliente crea matrícula               -> valida user/course por REST, queda PENDING_PAYMENT
                                           y emite ENROLLMENT_CREATED (notificación al alumno)
3. Cliente registra el pago             -> payment-service valida la matrícula por REST y emite
                                           PAYMENT_APPROVED (amount > 0) o PAYMENT_REJECTED (amount <= 0)
4. enrollment-service consume el pago   -> matrícula pasa a CONFIRMED o CANCELLED
                                           y emite ENROLLMENT_UPDATED
5. notification-service consume todo    -> guarda y "envía" las notificaciones (tabla notifications)
```

## 1. Levantar infraestructura (Kafka + BDs)

```
docker-compose up -d
```

Esto levanta:
- **Kafka** (localhost:9092, modo KRaft) y **Kafka UI** en http://localhost:8090
- **PostgreSQL** por microservicio (los scripts de `*/database/` se ejecutan automáticamente al crear cada contenedor por primera vez)
- **pgAdmin** en http://localhost:5050 (admin@admin.com / admin)

Verificar:
```
docker ps
```

> Nota: si un contenedor de BD ya existía de antes (volumen con datos), los scripts de init no se re-ejecutan. En ese caso ejecutar manualmente los scripts de `<servicio>/database/` con un cliente SQL, en orden V1 → V2 → V3.

## 2. Levantar los microservicios

Desde la raíz, en 5 terminales separadas (el orden recomendado es este):

```
cd user-service         && mvn spring-boot:run
cd course-service       && mvn spring-boot:run
cd enrollment-service   && mvn spring-boot:run
cd payment-service      && mvn spring-boot:run
cd notification-service && mvn spring-boot:run
```

Requisitos: JDK 17+, Maven 3.9+, Docker.

## 3. Probar el flujo end-to-end (Postman)

Importar `postman/lms-microservices.postman_collection.json` y ejecutar en orden:

1. **Crear usuario** — `POST http://localhost:8081/api/users`
2. **Crear curso** — `POST http://localhost:8083/api/courses`
3. **Publicar curso** — `POST http://localhost:8083/api/courses/{id}/publish` *(emite CoursePublishedEvent)*
4. **Crear matrícula** — `POST http://localhost:8084/api/enrollments` con `{"userId":1,"courseId":1}` → queda `PENDING_PAYMENT` *(emite EnrollmentCreatedEvent)*
5. **Registrar pago** — `POST http://localhost:8085/api/payments` con `{"enrollmentId":1,"amount":350.00}` → `APPROVED` *(emite PaymentApprovedEvent)*
   - Para simular un pago rechazado, enviar `"amount": 0` → `REJECTED` *(emite PaymentRejectedEvent)*
6. **Verificar matrícula** — `GET http://localhost:8084/api/enrollments/1` → estado `CONFIRMED` (o `CANCELLED` si fue rechazado) *(consistencia eventual vía Kafka)*
7. **Ver notificaciones** — `GET http://localhost:8086/api/notifications` → notificaciones de matrícula creada, pago y confirmación

Los mensajes de los topics se pueden inspeccionar en **Kafka UI**: http://localhost:8090

## Estructura de cada microservicio (Clean Architecture)

```
<servicio>/
├── database/                 # Scripts SQL (V1 tablas, V2 índices, V3 datos)
├── pom.xml
└── src/main/java/com/tecsup/app/micro/<modulo>/
    ├── domain/               # Modelo, excepciones y puertos (sin frameworks)
    ├── application/service/  # Casos de uso / orquestación
    └── infrastructure/
        ├── client/           # Clientes RestTemplate a otros microservicios
        ├── config/           # Beans (RestTemplate, topics Kafka)
        ├── messaging/        # Producers / consumers de eventos Kafka
        ├── persistence/      # Entidades JPA y adaptadores de repositorio
        └── web/              # Controllers, DTOs y manejo de errores
```

## Entregables cubiertos

- [x] 5 microservicios (user, course, enrollment, payment, notification)
- [x] Base de datos independiente por servicio (Docker Compose)
- [x] RestTemplate: enrollment→user/course, payment→enrollment
- [x] Kafka: topics `lms.enrollment.events`, `lms.payment.events`, `lms.course.events`
- [x] Consistencia eventual: la matrícula se confirma/cancela al consumir el evento de pago
- [x] Colección Postman con el flujo end-to-end
