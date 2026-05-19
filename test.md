# Plan de Pruebas - ISDCM Lab 3 (Entrega 3)

Este documento detalla paso a paso cómo probar y verificar las funcionalidades requeridas para la Entrega 3 (Aplicaciones Web Seguras), según los criterios de la rúbrica y las especificaciones del proyecto.

## 1. Prerrequisitos

- **Servidor Tomcat (HTTPS):** Asegúrate de que Tomcat está configurado con HTTPS en el puerto `8443` utilizando el certificado generado con `keytool`, tal y como se detalla en el documento del proyecto.
- **Despliegue:** Ambos proyectos (`LAB3-REST` y `LAB3-Frontend`) deben estar compilados (usando el comando *Clean and Build* en tu IDE) y desplegados en tu servidor local Tomcat integrado.
- **Contexto de la URL:** Las rutas de las pruebas asumen que la API REST está desplegada en el contexto `/LAB3_REST_war_exploded`. Si tu IDE lo despliega bajo `/LAB3-REST`, simplemente ajusta la URL en los comandos.

---

## 2. Prueba de HTTPS (Primera Parte)

**Objetivo:** Verificar que el servidor se comunica de manera segura mediante HTTPS y que el certificado ha sido correctamente instalado.

**Pasos:**
1. Abre tu navegador web de preferencia.
2. Navega hacia la URL segura del Frontend o Backend, por ejemplo:
   `https://localhost:8443/LAB3-Frontend/`
3. **Resultado esperado:**
   - El navegador mostrará una página de advertencia (Ej. "La conexión no es privada" o `ERR_CERT_AUTHORITY_INVALID`) porque el certificado es autofirmado.
   - Haz clic en **Configuración avanzada** y luego en **Continuar a localhost (no seguro)**.
   - La aplicación debe cargar correctamente.

---

## 3. Prueba de Creación de JWT (Tercera Parte)

**Objetivo:** Verificar que la operación de login genera correctamente un JSON Web Token y que éste es válido.

**Pasos:**
1. Abre tu terminal y ejecuta la petición al endpoint de login mediante `curl` (usando la bandera `-k` para ignorar la verificación del certificado autofirmado en línea de comandos):

   ```bash
   curl -k -X POST https://localhost:8443/LAB3_REST_war_exploded/api/videos/login \
        -H "Content-Type: application/x-www-form-urlencoded" \
        -d "username=admin&password=1234"
   ```
   *(Asegúrate de cambiar `admin` y `1234` por un usuario y contraseña válidos en tu base de datos).*

2. **Resultado esperado:**
   - Una respuesta HTTP exitosa (200 OK) que devuelve un JSON de la siguiente forma:
     `{"JWT":"eyJhbGciOiJIUzUx..."}`

3. **Verificación en jwt.io:**
   - Copia la cadena del token generado (el valor asociado a `"JWT"`).
   - Ve a [https://jwt.io/](https://jwt.io/).
   - Pega el token en el apartado *Encoded*.
   - El sistema debe poder decodificarlo correctamente mostrando el *Payload* (con el nombre de usuario) y el *Header* verificando que es válido.

---

## 4. Prueba de Cifrado y Descifrado XML (Segunda Parte)

**Objetivo:** Validar que los metadatos de los Digital Items (ficheros XML) pueden cifrarse y descifrarse usando la librería Apache XML Security (`xmlsec`).

### A. Prueba de Cifrado (XML Encrypt)
1. Ejecuta el siguiente comando para invocar la encriptación de prueba del archivo `didlFilm1.xml`:

   ```bash
   curl -k -X GET https://localhost:8443/LAB3_REST_war_exploded/api/crypto/encrypt-xml > encrypted.xml
   ```

2. **Resultado esperado:**
   - Se creará un archivo local `encrypted.xml`.
   - Si lo abres, observarás que la etiqueta `<metadata>` y su contenido han sido reemplazados por una estructura ilegible de cifrado como `<xenc:EncryptedData>...`.

### B. Prueba de Descifrado (XML Decrypt)
1. Ahora que tienes el archivo `encrypted.xml`, envíalo de vuelta para comprobar el proceso inverso:

   ```bash
   curl -k -X POST https://localhost:8443/LAB3_REST_war_exploded/api/crypto/decrypt-xml \
        -H "Content-Type: application/xml" \
        -d @encrypted.xml
   ```

2. **Resultado esperado:**
   - La respuesta mostrará el fichero XML original, donde el bloque `<metadata>` (y los datos como `<titulo>`, `<autor>`, etc.) vuelve a ser legible en texto claro.

---

## 5. Prueba de Protección de Contenidos / Vídeos (Segunda Parte)

**Objetivo:** Comprobar que el método de cifrado para el contenido digital (usando el paquete `javax.crypto`) funciona de manera correcta.

**Pasos:**
1. Ejecuta una petición GET al endpoint de prueba de cifrado de contenido:

   ```bash
   curl -k -X GET https://localhost:8443/LAB3_REST_war_exploded/api/crypto/encrypt-video
   ```

2. **Resultado esperado:**
   - El servidor generará un archivo temporal, lo cifrará, y devolverá un texto de confirmación similar a:
     `File encrypted successfully at: /tmp/test_video...mp4.enc` (o la ruta temporal que corresponda en el sistema).
   - Esto valida que la lógica de cifrado a nivel de streams de archivos o `Cipher` con AES funciona sin problemas.
