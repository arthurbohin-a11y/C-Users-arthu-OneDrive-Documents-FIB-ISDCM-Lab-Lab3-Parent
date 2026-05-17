# Product Requirements Document (PRD) - ISDCM Entrega 3: Aplicaciones Web Seguras

## 1. Overview
This document outlines the requirements for "Entrega 3" of the ISDCM Lab. The primary objective is to secure the existing video management application (from Entrega 2) using standard security protocols and cryptographic techniques.

## 2. Core Security Pillars

### 2.1. Transport Security (HTTPS)
*   **Goal:** Secure all communication between the client (browser) and the server (Tomcat/Glassfish).
*   **Requirement:** Configure an SSL/TLS connector on port **8443**.
*   **Certificate:** Generate a self-signed certificate using Java `keytool` (alias: `isdcm`).
*   **Integration:** Update the Frontend application to communicate with the REST service over HTTPS.

### 2.2. Content Protection (Encryption)
*   **Multimedia Encryption:**
    *   Implement methods to **encrypt** and **decrypt** video files (or any digital content) stored on the server.
    *   Use the `javax.crypto` package (e.g., `AES` algorithm).
*   **XML Security (Metadata):**
    *   Protect Digital Item XML files (containing video metadata).
    *   Use **XML Encryption** (Apache Santuario / `xmlsec` library) to encrypt specific elements or the entire document.
    *   Support both encryption and decryption of metadata.

### 2.3. Identity & Authentication (JSON Web Token - JWT)
*   **Goal:** Implement stateless authentication for the REST service.
*   **Login Operation:**
    *   Add a `POST /api/videos/login` endpoint.
    *   Consumes: `application/x-www-form-urlencoded` (parameters: `username`, `password`).
    *   Produces: `application/json` containing the JWT.
*   **JWT Specification:**
    *   Must include standard claims (`sub`, `iat`, `exp`).
    *   Suggested library: `jjwt` (version 0.7.0 recommended by PDF for VM compatibility).
    *   Verification: The generated token should be verifiable via tools like [jwt.io](https://jwt.io/).
*   **Advanced Protection (Optional):**
    *   Use the `jose4j` library for JWS, JWE, JWA, or JWK operations.
    *   Usage must be explained in the project report.

## 3. Technical Requirements & Dependencies

### 3.1. Libraries
*   **XML Security:** `org.apache.santuario:xmlsec:1.5.8`.
*   **JWT:** `io.jsonwebtoken:jjwt:0.7.0`.
*   **JOSE:** `org.bitbucket.b_c:jose4j`.
*   **J2EE:** Jakarta EE 9+ / Java 17.

### 3.2. Configuration
*   **Tomcat `server.xml`:** Must be updated for port 8443.
*   **Maven Plugins (Mandatory for VM):**
    *   `maven-compiler-plugin`: **3.10.1**
    *   `maven-war-plugin`: **3.3.2**
*   **Maven:** `pom.xml` files must include the new security dependencies.

## 4. Implementation Strategy

### Phase 1: Transport & Authentication
1. Generate keystore and configure Tomcat SSL.
2. Update `LAB3-REST` login endpoint to meet PDF specs and issue JWTs.
3. Update `LAB3-Frontend` to use HTTPS for API calls.

### Phase 2: Cryptographic Services
1. Implement `CryptoUtils` for AES file encryption.
2. Implement `XmlCryptoUtils` using Apache Santuario for XML encryption.
3. Integrate these services into the Video management workflow using `didlFilm1.xml` as a metadata template.

### Phase 3: Validation
1. Verify HTTPS connection in browser (handling self-signed warnings).
2. Validate JWT structure and signature.
3. Verify that encrypted files/XMLs are unreadable without the correct decryption key.
