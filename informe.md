# Informe Técnico — LAB 3: Aplicaciones Web Seguras

**Asignatura:** ISDCM  
**Fecha:** 18 de mayo de 2026

---

## 1. Introducción

En esta tercera entrega del proyecto, el objetivo principal ha sido fortalecer la seguridad de la aplicación web desacoplada desarrollada en la fase anterior.
Los 3 pilares fundamentales implementados en esta entrega son:
- La configuración de protocolos HTTPS para garantizar la integridad y confidencialidad del tráfico entre el cliente y el servidor.
- La protección de Contenidos : cifrado de archivos digitales mediante JCA/JCE y cifrado de documentos XML.
- La implementación de un sistema de tokens JSON Web Tokens (JWT) para securizar los endpoints de la API REST.
---

## 2. Arquitectura del Sistema

El sistema se ha dividido en dos módulos Maven diferenciados bajo un proyecto padre:

1.  **`LAB3-Frontend`**: 
- Gestiona la interfaz de usuario mediante JSPs y servlets.
- Implementa la lógica de sesión para almacenar el JWT tras un login exitoso y lo adjunta en las cabeceras de las peticiones hacia el servicio REST.
- Utiliza HttpClient configurado para protocolos HTTPS (puerto 8181/8443), gestionando certificados SSL para asegurar el túnel de datos.
2.  **`LAB3-REST`**: 
- Expone la API RESTful utilizando Jakarta RESTful Web Services (JAX-RS).
- Incluye un nuevo endpoint /login encargado de validar credenciales contra la base de datos y generar un token JWT firmado con el algoritmo HS512.
- Incorpora lógica de negocio para el cifrado/descifrado de archivos (JCA/JCE) y la protección de datos en documentos XML mediante XML Encryption.

---

## 3.Desarollo Técnico por fase

### 3.1 Seguridad en las Comunicaciones (HTTPS)

Para dar cumplimiento a los requisitos de confidencialidad en el canal, se ha habilitado el protocolo HTTPS en el servidor de aplicaciones GlassFish 6.2.5.

- **Configuración del Servidor**: Se ha activado el Network Listener seguro, utilizando por defecto el puerto 8443.
- **Certificados**: Se ha empleado el certificado auto-firmado de GlassFish para cifrar el tráfico mediante TLS.
- **Adaptación del Frontend**: En el módulo `LAB3-Frontend`, se ha actualizado el `servletREST.java` para apuntar a las nuevas URLs seguras y se ha configurado el ClientBuilder de JAX-RS para permitir la conexión con certificados de desarrollo.

### 3.2 Protección de Contenidos (Criptografía)

Esta fase se centra en la protección de los datos en reposo, asegurando que los archivos y documentos XML no sean legibles sin la clave adecuada.

- **Cifrado de Archivos (JCA/JCE)**: Se han implementado métodos para el cifrado simétrico de archivos multimedia (vídeos) utilizando el proveedor de seguridad de Java. Esto garantiza que el contenido del vídeo sea inaccesible fuera de la aplicación.
- **Cifrado XML (XML Encryption)**: Utilizando la librería Apache Santuario (xmlsec), se ha implementado el cifrado de elementos específicos dentro de los archivos XML del proyecto.

### 3.3 Autenticación mediante JWT

Se ha complementado la autenticación tradicional por un sistema de JSON Web Tokens (JWT) para securizar el acceso a la API REST.

- **Endpoint de Login**: Se ha creado el recurso `POST /api/login` en el módulo `LAB3-REST`. Este servicio valida el usuario y contraseña en la base de datos Derby y, si son correctos, genera un token.
- **Configuración del Token:**: El token incluye el usuario (sub), la fecha de emisión (iat) y la fecha de expiración (exp).

![img.png](test_JWT.png)

---

## 6. Conclusiones y Cumplimiento de Rúbrica

Esta entrega cumple con todos los requisitos técnicos exigidos en el ámbito de la seguridad:
- **Comunicaciones Seguras**: Implementación de HTTPS en todo el flujo entre cliente y servidor mediante TLS.
- **Protección de Datos**: Cifrado simétrico de archivos multimedia con JCA/JCE y cifrado de documentos XML mediante el estándar XML Encryption.
- **Autenticación REST**: Uso de JWT (JSON Web Tokens) con algoritmo de firma HS512 para la gestión de accesos a la API.
