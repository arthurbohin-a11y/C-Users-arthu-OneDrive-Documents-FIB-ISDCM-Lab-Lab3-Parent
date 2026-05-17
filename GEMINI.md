# Project Instructions - ISDCM Lab 3

This file contains foundational mandates and architectural guidance for the ISDCM Lab 3 project.

## Technical Stack
- **Backend:** Jakarta EE 10+, JAX-RS (REST), Apache Derby.
- **Frontend:** Java Servlets, JSP, JSTL.
- **Security:** HTTPS (port 8443), JWT (HS512), XML Encryption (Apache Santuario), jose4j (JSON security).
- **Build Tool:** Maven (Compiler: 3.10.1, War: 3.3.2).

## Workspace Structure
- `LAB3-REST/`: JAX-RS backend service.
- `LAB3-Frontend/`: JSP/Servlet frontend application.
- `pom.xml` (root): Parent project managing shared versions and modules.

## Key Conventions
1. **Surgical Edits:** When modifying JSPs or Servlets, preserve existing logic and styling unless explicitly requested otherwise.
2. **REST Client:** All communication from the Frontend to the Backend must go through `servletREST.java` or a dedicated service layer. No direct DB access for video operations in the frontend.
3. **Security First:** 
   - Never commit `.keystore` files or hardcoded secrets.
   - Use `JwtUtil` for all token-related operations.
   - Use `javax.crypto` for file-level encryption.
   - Consider `jose4j` for additional JWT protection.
4. **Error Handling:** Ensure meaningful error messages are passed to `resultado.jsp` for user feedback.

## Implementation Roadmap (Lab 3)
### 1. JWT Refactoring
- Align `VideoResource.login` with the PDF spec (FormParam names, MediaTypes).
- Downgrade/Align `jjwt` version to **0.7.0** for VM compatibility.

### 2. HTTPS Integration
- Configure SSL in `server.xml` using `keytool` as specified.
- Update `API_URL` in `servletREST.java` to use `https://localhost:8443`.

### 3. Content Protection
- Add `xmlsec:1.5.8` dependency to the project.
- Implement AES encryption for video blobs/files.
- Implement XML encryption for metadata (DIDL format, see `didlFilm1.xml`).

## Testing
- Use `LAB3-REST/src/main/java/com/example/rest/test.http` for testing API endpoints.
- Verify JWTs on [jwt.io](https://jwt.io/).
