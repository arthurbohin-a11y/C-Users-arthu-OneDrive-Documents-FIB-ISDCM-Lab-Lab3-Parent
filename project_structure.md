# Project Structure - ISDCM Lab 3

## Root Directory
- `pom.xml`: Parent POM defining modules and shared dependencies.
- `prd.md`: Product Requirements Document for Entrega 3.
- `GEMINI.md`: Project instructions and conventions.
- `informe.md`: (Optional) Template/Draft for the project report.

## LAB3-REST (Backend)
- `src/main/java/com/example/rest/`:
    - `VideoResource.java`: JAX-RS resource for video operations and login.
    - `RestApplication.java`: JAX-RS configuration.
    - `dao/VideoDAO.java`: Database access logic.
    - `db/DBConnection.java`: JDBC connection helper.
    - `model/Video.java`: Video entity.
    - `security/JwtUtil.java`: JWT generation and verification.
    - `test.http`: REST API test file.
- `src/main/webapp/WEB-INF/web.xml`: Web application configuration.

## LAB3-Frontend (Frontend)
- `src/main/java/controlador/`:
    - `ServletUsuarios.java`: Manages user registration and login.
    - `ServletVideos.java`: Manages video registration.
    - `servletREST.java`: REST client proxy for backend calls.
- `src/main/java/model/`:
    - `DBConnection.java`: Database connection for user-related data.
    - `Usuario.java`: User model and DB logic.
    - `Video.java`: Video model for the frontend.
- `src/main/webapp/`:
    - `index.jsp`: Welcome page.
    - `css/style.css`: Global styling.
    - `vista/`:
        - `login.jsp`: User login form.
        - `registroUsu.jsp`: User registration form.
        - `registroVid.jsp`: Video upload/registration form.
        - `listaVideos.jsp`: Search results list.
        - `reproduccion.jsp`: Video player page.
        - `resultado.jsp`: Generic response/message page.
- `src/main/webapp/WEB-INF/web.xml`: Deployment descriptor.

## Key Data Flow
1. User logs in via `login.jsp` -> `ServletUsuarios`.
2. `ServletUsuarios` authenticates via DB and sets session.
3. User searches for videos via `busqueda.jsp` -> `servletREST`.
4. `servletREST` calls `LAB3-REST` API and displays results in `listaVideos.jsp`.
5. User plays video -> `servletREST` (play action) -> `LAB3-REST` (update count) -> `reproduccion.jsp`.

## Reference Materials
- `didlFilm1.xml`: Template for DIDL-format video metadata, used for XML encryption/decryption tasks.
