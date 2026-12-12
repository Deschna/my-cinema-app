# 🎥 My Cinema App 🎬
## Description
Welcome to My Cinema App! This project is an imitation of a cinema application.
This project is intended for local demonstration only.
<br>With this app, you can easily manage various movie-related tasks as a user or administrator using the following endpoints:
- `POST: /register` - for all users, to register a new account with the USER role (requires a CSRF token)
- `GET: /csrf` - for all users, to get a CSRF token for the current session
- `GET: /me` - for authenticated users, to get their account details and roles
- `GET: /cinema-halls`  - for USER and ADMIN, to get all available cinema halls
- `POST: /cinema-halls` - for ADMIN, to create a cinema hall
- `GET: /movies` - for USER and ADMIN, to get all available movies
- `POST: /movies` - for ADMIN, to create a movie
- `GET: /movie-sessions` - for ADMIN, to list all movie sessions
- `GET: /movie-sessions/available` - for USER and ADMIN, to find sessions available for purchase
  by movie and date (today by default)
- `POST: /movie-sessions` - for ADMIN, to create a movie session based on the movie, the cinema hall and the showtime
- `PUT,DELETE: /movie-sessions/{id}` - for ADMIN, to update or delete a movie session by its ID
- `POST: /shopping-carts/movie-sessions` - for USER, to add a ticket for a movie session to the user's cart
- `DELETE: /shopping-carts/tickets/{ticketId}` - for USER, to remove a ticket from the user's cart
- `GET: /shopping-carts/by-user` - for USER, to get tickets in the user's shopping cart
- `POST: /orders/complete` - for USER, to buy tickets in the shopping cart
- `GET: /orders` - for USER, to get order history by user
- `GET: /users/by-email` - for ADMIN, to find a user by email

REST controller request and response bodies use JSON. MVC error bodies share
a consistent format without exposing internal exception details.

This project focuses on backend development. The demo UI was generated entirely
by OpenAI Codex using Swagger UI.

## Getting Started
- Clone this repository: `git clone https://github.com/Deschna/my-cinema-app.git`
- Create an empty MySQL database and configure `config/db.properties`; to use another file, set
  `CINEMA_DB_PROPERTIES_FILE` to its absolute path in Tomcat's environment or IDE run configuration.
  By default, `config/db.properties` is resolved relative to Tomcat's working directory. For the
  first startup, set `hibernate.hbm2ddl.auto` to `create`; this recreates the application tables
  and initializes the USER and ADMIN roles and the local administrator `admin@i.ua` / `admin123`.
  To preserve data, change `hibernate.hbm2ddl.auto` from `create` to `validate` after the first
  successful startup
- Run the build with `mvn verify` from the repository root. The project currently has no automated tests.
- Find the packaged application at `target/my-cinema-app.war`
- Deploy the WAR file to a Servlet 4-compatible container, such as Tomcat 9
- With the default Tomcat settings and generated WAR name, open
  `http://localhost:8080/my-cinema-app`

### Using Postman or another HTTP client

1. For protected operations, use an authenticated session or HTTP Basic with
   your email and password. With Basic, `GET /me` lets you sign in before fetching a token.
2. State-changing requests require a CSRF token. Get it from `GET /csrf` and send
   it in the `X-CSRF-TOKEN` header with the same `JSESSIONID` cookie.
3. Get a fresh token after form sign-in, the first Basic sign-in in an anonymous
   session, or when the session ends.

## Used Technologies
- Java `17.0.6`
- Apache Maven `3.8.7`
- Apache Tomcat `9.0.73`
- MySQL Community Server `9.7.2 LTS`
- Spring `5.3.39`
- Spring Security `5.8.16`
- Hibernate `5.6.15.Final`
## Authors
[Déschna (Ditkovskyi Pasha)](https://github.com/Deschna)
