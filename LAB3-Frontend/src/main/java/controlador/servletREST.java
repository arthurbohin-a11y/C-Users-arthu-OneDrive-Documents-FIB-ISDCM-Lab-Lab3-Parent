package controlador;

import com.example.frontend.model.Video;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.cert.X509Certificate;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.security.SecureRandom;

@WebServlet("/servletREST")
public class servletREST extends HttpServlet {

    private static final String API_URL = "https://localhost:8443/LAB3_REST_war_exploded/api/videos";
    private final HttpClient httpClient = createHttpClient();
    private final Jsonb jsonb = JsonbBuilder.create();

    private HttpClient createHttpClient() {
        try {
            // Disable hostname verification for development with self-signed certs
            System.setProperty("jdk.internal.httpclient.disableHostnameVerification", "true");

            TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return null; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) { }
                    public void checkServerTrusted(X509Certificate[] certs, String authType) { }
                }
            };

            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, trustAllCerts, new SecureRandom());

            return HttpClient.newBuilder()
                    .sslContext(sslContext)
                    .build();
        } catch (Exception e) {
            return HttpClient.newHttpClient();
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if ("search".equals(action)) {
            handleSearch(request, response);
        } else if ("play".equals(action)) {
            handlePlay(request, response);
        } else if ("edit".equals(action)) {
            handleEdit(request, response);
        } else if ("update".equals(action)) {
            handleUpdate(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Acción no válida");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        doGet(request, response);
    }

    private void handleSearch(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String year = request.getParameter("year");
        String month = request.getParameter("month");
        String day = request.getParameter("day");

        StringBuilder urlBuilder = new StringBuilder(API_URL);
        List<String> params = new ArrayList<>();
        if (title != null && !title.isEmpty()) params.add("title=" + URLEncoder.encode(title, StandardCharsets.UTF_8));
        if (author != null && !author.isEmpty()) params.add("author=" + URLEncoder.encode(author, StandardCharsets.UTF_8));
        if (year != null && !year.isEmpty()) params.add("year=" + year);
        if (month != null && !month.isEmpty()) params.add("month=" + month);
        if (day != null && !day.isEmpty()) params.add("day=" + day);

        if (!params.isEmpty()) {
            urlBuilder.append("?").append(String.join("&", params));
        }

        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create(urlBuilder.toString()))
                .GET()
                .build();

        try {
            HttpResponse<String> apiResponse = httpClient.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            if (apiResponse.statusCode() == 200) {
                List<Video> videos = jsonb.fromJson(apiResponse.body(), new ArrayList<Video>(){}.getClass().getGenericSuperclass());
                request.setAttribute("videos", videos);
                RequestDispatcher rd = request.getRequestDispatcher("/vista/listaVideos.jsp");
                rd.forward(request, response);
            } else {
                request.setAttribute("mensaje", "Error al llamar al servicio REST (" + apiRequest.uri() + "): " + apiResponse.statusCode());
                request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
            }
        } catch (Exception e) {
            String msg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            request.setAttribute("mensaje", "Error de conexión al API (" + apiRequest.uri() + "). ¿Está el servidor REST corriendo? Detalle: " + msg);
            e.printStackTrace();
            request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
        }
    }

    private void handlePlay(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String id = request.getParameter("id");
        if (id == null || id.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de video faltante");
            return;
        }

        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/" + id + "/play"))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        try {
            HttpResponse<String> apiResponse = httpClient.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            if (apiResponse.statusCode() == 200) {
                response.sendRedirect(request.getContextPath() + "/vista/reproduccion.jsp?id=" + id);
            } else {
                request.setAttribute("mensaje", "Error al registrar reproducción (" + apiRequest.uri() + "): " + apiResponse.statusCode());
                request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
            }
        } catch (Exception e) {
            String msg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            request.setAttribute("mensaje", "Error de conexión al API (" + apiRequest.uri() + ") en handlePlay. Detalle: " + msg);
            e.printStackTrace();
            request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
        }
    }

    private void handleEdit(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String id = request.getParameter("id");
        HttpRequest apiRequest = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/" + id))
                .GET()
                .build();

        try {
            HttpResponse<String> apiResponse = httpClient.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            if (apiResponse.statusCode() == 200) {
                Video video = jsonb.fromJson(apiResponse.body(), Video.class);
                request.setAttribute("video", video);
                request.getRequestDispatcher("/vista/editarVid.jsp").forward(request, response);
            } else {
                request.setAttribute("mensaje", "Video no encontrado (" + apiRequest.uri() + "): " + apiResponse.statusCode());
                request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
            }
        } catch (Exception e) {
            String msg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            request.setAttribute("mensaje", "Error de conexión al API (" + apiRequest.uri() + ") en handleEdit. Detalle: " + msg);
            e.printStackTrace();
            request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
        }
    }

    private void handleUpdate(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpRequest apiRequest = null;
        try {
            String id = request.getParameter("id");
            Video video = new Video();
            video.setId(Integer.parseInt(id));
            video.setTitulo(request.getParameter("titulo"));
            video.setAutor(request.getParameter("autor"));
            video.setDescripcion(request.getParameter("descripcion"));

            String json = jsonb.toJson(video);

            apiRequest = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/" + id))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> apiResponse = httpClient.send(apiRequest, HttpResponse.BodyHandlers.ofString());
            if (apiResponse.statusCode() == 200) {
                request.setAttribute("mensaje", "Vídeo actualizado correctamente");
                request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
            } else {
                request.setAttribute("mensaje", "Error al actualizar el vídeo (" + apiRequest.uri() + "): " + apiResponse.statusCode());
                request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
            }
        } catch (Exception e) {
            String msg = (e.getMessage() != null) ? e.getMessage() : e.toString();
            String uri = (apiRequest != null) ? apiRequest.uri().toString() : API_URL;
            request.setAttribute("mensaje", "Error de conexión al API (" + uri + ") en handleUpdate. Detalle: " + msg);
            e.printStackTrace();
            request.getRequestDispatcher("/vista/resultado.jsp").forward(request, response);
        }
    }
}
