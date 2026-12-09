import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Pattern;

class VerificarHttps {
    private static final URI BASE = URI.create("https://localhost:8443");
    private static final Pattern CSRF = Pattern.compile("<input\\s+type=\"hidden\"\\s+name=\"_csrf\"\\s+value=\"([^\"]+)\"");
    private static String encode(String s) { return URLEncoder.encode(s, StandardCharsets.UTF_8); }
    private static String token(String html) {
        var match = CSRF.matcher(html);
        if (!match.find()) throw new IllegalStateException("No se encontro el token CSRF");
        return match.group(1);
    }
    private static HttpResponse<String> get(HttpClient client, String path) throws Exception {
        return client.send(HttpRequest.newBuilder(BASE.resolve(path)).timeout(Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }
    private static HttpResponse<String> post(HttpClient client, String path, String form) throws Exception {
        return client.send(HttpRequest.newBuilder(BASE.resolve(path)).timeout(Duration.ofSeconds(10))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form)).build(), HttpResponse.BodyHandlers.ofString());
    }
    private static void requireRedirect(HttpResponse<String> response, String path) {
        var location = response.headers().firstValue("Location").orElse("");
        URI destination = BASE.resolve(location);
        if (response.statusCode() != 302 || !path.equals(destination.getPath()) || (path.equals("/inicio") && destination.getQuery() != null))
            throw new IllegalStateException("Redireccion inesperada (HTTP " + response.statusCode() + ", " + destination.getPath() + ")");
    }
    public static void main(String[] args) throws Exception {
        var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4))
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ORIGINAL_SERVER))
            .followRedirects(HttpClient.Redirect.NEVER).build();
        var response = get(client, "/verificar");
        if (response.statusCode() != 200) throw new IllegalStateException("HTTP " + response.statusCode());
        for (String key : new String[]{"postgresql", "flyway", "ldaps", "https"}) {
            if (!response.body().contains("\"" + key + "\":true")) throw new IllegalStateException("Falta " + key);
        }
        System.out.println("HTTPS, PostgreSQL, Flyway y LDAPS: OK");
        if (args.length == 0) return;
        if (!"--login".equals(args[0])) throw new IllegalArgumentException("Argumento no reconocido");
        String password = System.getenv("LDAP_TEST_PASSWORD");
        if (password == null || password.isEmpty() || password.length() > 20) throw new IllegalStateException("Clave de demostracion incompatible");
        var login = get(client, "/login");
        if (login.statusCode() != 200) throw new IllegalStateException("No se pudo abrir login");
        var result = post(client, "/login", "usuario=CONSULTOR&contrasenia=" + encode(password) + "&_csrf=" + encode(token(login.body())));
        requireRedirect(result, "/inicio");
        var home = get(client, "/inicio");
        if (home.statusCode() != 200 || !home.body().contains("Perfil Consultor")) throw new IllegalStateException("El menu autenticado no esta disponible");
        requireRedirect(post(client, "/logout", "_csrf=" + encode(token(home.body()))), "/login");
        requireRedirect(get(client, "/inicio"), "/login");
        System.out.println("Inicio y cierre de sesion CONSULTOR: OK");
    }
}
