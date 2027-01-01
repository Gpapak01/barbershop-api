# Barbershop Appointment API

A Java REST API for a single-barber shop. Customers can browse services, book a one-hour slot and manage their own appointments. Administrators can manage services and bookings for all customers.

Built with Java 21, Spring Boot, Spring Security, Spring Data JPA and MariaDB. The original coursework version was deployed on Linux. This portfolio version runs locally with a separate demo database and synthetic accounts.

## What the API enforces

- **Booking ownership:** A customer cannot view, change or cancel someone else's appointment. The API identifies the customer from the authenticated account, not a user ID supplied by the client.
- **No double booking:** Appointments start on the hour from 09:00 to 17:00. If two people request the same time, only one booking can be saved, even if they choose different services. A database uniqueness constraint backs up the application check.
- **Booking history:** Administrators can deactivate a service to stop new bookings without deleting past appointments. A service with existing appointments cannot be deleted.

| Endpoint | Customer (`GUEST`) | Administrator (`ADMIN`) |
| --- | --- | --- |
| `/api/me` | Read own username and role | Read own username and role |
| `/api/services` | Browse and filter services | Also create, update and delete services |
| `/api/appointments` | Book for self and manage own appointments | Book for a customer and manage all appointments |

For example, if one customer books a haircut at 10:00, another customer's request for a beard trim at 10:00 returns **400 Bad Request**. Trying to cancel the first customer's booking returns **403 Forbidden** instead.

[Booking rules](src/main/java/com/gpapak01/barbershop/service/AppointmentManager.java) · [Access control](src/main/java/com/gpapak01/barbershop/security/SecurityConfiguration.java) · [Database schema](schema.sql)

## Run locally

Use a JDK 21, Maven and a local MariaDB instance on port 3306. The API listens only on `127.0.0.1:8080`. The demo uses HTTP Basic authentication and public test accounts. Do not expose it to the internet or use real customer data.

1. From the project root, open a MariaDB client with permission to create a database and a local user. Use a fresh `barbershop_demo` database. Run these commands once, replacing the password placeholder with a new local database password:

   ```sql
   SOURCE schema.sql;
   SOURCE seed.sql;
   CREATE USER 'barbershop_demo'@'127.0.0.1' IDENTIFIED BY 'YOUR_LOCAL_PASSWORD';
   GRANT SELECT, INSERT, UPDATE, DELETE ON barbershop_demo.* TO 'barbershop_demo'@'127.0.0.1';
   ```

2. Copy [application-local.properties.example](application-local.properties.example) to `application-local.properties` in the project root. Set the same database password there. This local file is ignored by Git.
3. In a terminal at the project root, build and start the API:

   ```sh
   mvn package
   java -jar target/barbershop-0.0.1-SNAPSHOT.jar
   ```

4. In a second terminal, check the identity of a demo customer:

   ```sh
   curl -u demo-guest1:demo-guest-one-only http://127.0.0.1:8080/api/me
   ```

   The response contains the username `demo-guest1` and role `GUEST`. The API logins in the [local Postman environment](postman/local.postman_environment.json) are separate from the MariaDB account.

## Automated API tests

The local demo passed **223 assertions across 73 requests** using Newman, the Postman command-line runner. The tests cover authentication, customer and administrator permissions, booking conflicts, input validation, filtering and cleanup.

To repeat the checks, import the [collection](postman/api.postman_collection.json) and [local environment](postman/local.postman_environment.json) into Postman. Select **Barbershop - local demo** and run the entire collection in order against the running demo. The collection creates temporary bookings and services, removes them, then checks the original records.

## Development note

I used ChatGPT and Codex to help implement and test the API. I reviewed the booking and access rules and verified the behaviour through manual requests and automated Postman runs.
