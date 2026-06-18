package com.nutriallin.util;

import com.nutriallin.dao.ConexionBD;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Properties;
import java.util.prefs.Preferences;

// Gestiona la copia manual en Supabase 
public class SincronizacionSupabase {

    private static final Preferences preferencias = Preferences.userNodeForPackage(SincronizacionSupabase.class);

    private static final String claveUrl = "supabase_url";
    private static final String claveApi = "supabase_api_key";
    private static final String archivoConfiguracionSupabase = "config/supabase.properties";
    private static final String propiedadUrl = "supabase.url";
    private static final String propiedadApi = "supabase.anonKey";
    private static final String tablaCopias = "copias_nutriallin";

    private final HttpClient cliente = HttpClient.newHttpClient();
    private SesionSupabase sesion;

    public static String obtenerUrl() {
        String url = preferencias.get(claveUrl, "");
        if (url == null || url.isBlank()) {
            return leerConfiguracion(propiedadUrl);
        }

        return url;
    }

    public static void establecerUrl(String url) {
        preferencias.put(claveUrl, textoSeguro(url));
    }

    public static String obtenerApi() {
        String api = preferencias.get(claveApi, "");
        if (api == null || api.isBlank()) {
            return leerConfiguracion(propiedadApi);
        }

        return api;
    }

    public static void establecerApi(String api) {
        preferencias.put(claveApi, textoSeguro(api));
    }

    public static boolean estaConfigurado() {
        return !obtenerUrl().isBlank() && !obtenerApi().isBlank();
    }

    private static String leerConfiguracion(String clave) {
        Path rutaConfiguracion = buscarArchivoConfiguracion();

        Properties propiedades = new Properties();

        try {
            propiedades.load(Files.newBufferedReader(rutaConfiguracion, StandardCharsets.UTF_8));
            return textoSeguro(propiedades.getProperty(clave));
        } catch (IOException e) {
            return "";
        }
    }

    private static Path buscarArchivoConfiguracion() {
        Path rutaConfiguracion = Path.of(archivoConfiguracionSupabase);
        if (Files.exists(rutaConfiguracion)) {
            return rutaConfiguracion;
        }

        Path rutaJava = Path.of(System.getProperty("java.home"));
        Path rutaAplicacion = rutaJava.getParent();
        if (rutaAplicacion != null) {
            Path rutaConfigAplicacion = rutaAplicacion.resolve(archivoConfiguracionSupabase);
            if (Files.exists(rutaConfigAplicacion)) {
                return rutaConfigAplicacion;
            }
        }

        return rutaConfiguracion;
    }

    public boolean haySesionIniciada() {
        return sesion != null && !sesion.obtenerTokenAcceso().isBlank() && !sesion.obtenerIdUsuario().isBlank();
    }

    // Valida el correo y la contrasena contra Supabase Auth
    public void iniciarSesion(String email, String password) throws IOException, InterruptedException {
        validarConfiguracion();
        intentarIniciarSesion(email, password);
    }

    // Intenta iniciar sesion y crea la cuenta remota si aun no existe
    public void iniciarSesionOCrearCuenta(String email, String password) throws IOException, InterruptedException {
        validarConfiguracion();

        try {
            intentarIniciarSesion(email, password);
        } catch (IOException e) {
            registrarCuenta(email, password);
            intentarIniciarSesion(email, password);
        }
    }

    // Aqui se autentica con la contraseña real a supabase
    private void intentarIniciarSesion(String email, String password) throws IOException, InterruptedException {
        String json = "{"
                + "\"email\":\"" + escaparJson(email) + "\","
                + "\"password\":\"" + escaparJson(password) + "\""
                + "}";

            // Esto envia email y contraseña a supabase Auth, si responde pues guarda el token de sesion         
        URI uri = URI.create(urlAutenticacion() + "/token?grant_type=password");
        HttpRequest peticion = HttpRequest.newBuilder(uri)
                .header("apikey", obtenerApi())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() >= 400) {
            throw new IOException("Correo o contrasena incorrectos. " + mensajeSupabase(respuesta.body()));
        }

        String tokenAcceso = extraerCampoJson(respuesta.body(), "access_token");
        String idUsuario = extraerCampoJson(respuesta.body(), "id");

        if (tokenAcceso.isBlank() || idUsuario.isBlank()) {
            throw new IOException("Supabase no devolvio una sesion valida");
        }

        sesion = new SesionSupabase(tokenAcceso, idUsuario, email);
    }

    // Crea la cuenta remota para poder sincronizar si hay internet
    public void registrarCuenta(String email, String password) throws IOException, InterruptedException {
        validarConfiguracion();

        String json = "{"
                + "\"email\":\"" + escaparJson(email) + "\","
                + "\"password\":\"" + escaparJson(password) + "\""
                + "}";

        URI uri = URI.create(urlAutenticacion() + "/signup");
        HttpRequest peticion = HttpRequest.newBuilder(uri)
                .header("apikey", obtenerApi())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        int codigo = respuesta.statusCode();

        if (codigo >= 200 && codigo < 300) {
            return;
        }

        String cuerpo = respuesta.body().toLowerCase();
        if (cuerpo.contains("already") || cuerpo.contains("user_already_exists")) {
            return;
        }

        String mensaje = mensajeSupabase(respuesta.body());
        if (mensaje.isBlank()) {
            mensaje = "Codigo: " + codigo;
        }

        throw new IOException("No se pudo registrar la cuenta en Supabase. " + mensaje);
    }

    // Solicita a Supabase el correo oficial para recuperar la contrasena remota
    public void solicitarRecuperacionPassword(String email) throws IOException, InterruptedException {
        solicitarRecuperacionPassword(email, "");
    }

    // Solicita a Supabase el correo oficial indicando a donde debe volver el enlace
    public void solicitarRecuperacionPassword(String email, String urlRedireccion)
            throws IOException, InterruptedException {
        validarConfiguracion();

        String json = "{"
                + "\"email\":\"" + escaparJson(email) + "\""
                + "}";

        String url = urlAutenticacion() + "/recover";
        if (urlRedireccion != null && !urlRedireccion.isBlank()) {
            String redireccionCodificada = URLEncoder.encode(urlRedireccion, StandardCharsets.UTF_8).replace("+",
                    "%20");
            url = url + "?redirect_to=" + redireccionCodificada;
        }

        URI uri = URI.create(url);
        HttpRequest peticion = HttpRequest.newBuilder(uri)
                .header("apikey", obtenerApi())
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        comprobarRespuesta(respuesta, "No se pudo solicitar la recuperacion en Supabase");
    }

    // Cambia la contrasena remota usando el token recibido desde el enlace de recuperacion
    public void actualizarPasswordConToken(String tokenAcceso, String nuevaPassword)
            throws IOException, InterruptedException {

        validarConfiguracion();

        String json = "{"
                + "\"password\":\"" + escaparJson(nuevaPassword) + "\""
                + "}";

        URI uri = URI.create(urlAutenticacion() + "/user");
        HttpRequest peticion = HttpRequest.newBuilder(uri)
                .header("apikey", obtenerApi())
                .header("Authorization", "Bearer " + tokenAcceso)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        comprobarRespuesta(respuesta, "No se pudo actualizar la contrasena en Supabase");
    }

    // Sube la base SQLite actual como copia en la nube
    public void subirCopiaActual() throws IOException, InterruptedException {
        validarConfiguracion();
        validarSesion();

        Path rutaBaseDatos = Path.of(ConexionBD.getRutaArchivo());
        byte[] datos = Files.readAllBytes(rutaBaseDatos);
        String contenidoBase64 = Base64.getEncoder().encodeToString(datos);

        String json = "{"
                + "\"user_id\":\"" + escaparJson(sesion.obtenerIdUsuario()) + "\","
                + "\"email\":\"" + escaparJson(sesion.obtenerEmail()) + "\","
                + "\"nombre_usuario\":\"" + escaparJson(nombreUsuarioActual()) + "\","
                + "\"nombre_archivo\":\"nutriallin.db\","
                + "\"contenido_base64\":\"" + contenidoBase64 + "\","
                + "\"fecha_subida\":\"" + LocalDateTime.now() + "\""
                + "}";

        URI uri = URI.create(urlBase() + "/" + tablaCopias + "?on_conflict=user_id");
        HttpRequest peticion = peticionBase(uri)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        comprobarRespuesta(respuesta, "No se pudo subir la copia a Supabase");
    }

    // Descarga la copia guardada en Supabase y devuelve su contenido.
    public byte[] descargarCopia() throws IOException, InterruptedException {
        validarConfiguracion();
        validarSesion();

        String idUsuario = URLEncoder.encode(sesion.obtenerIdUsuario(), StandardCharsets.UTF_8).replace("+", "%20");
        URI uri = URI.create(urlBase()
                + "/" + tablaCopias
                + "?select=contenido_base64"
                + "&user_id=eq." + idUsuario
                + "&limit=1");

        HttpRequest peticion = peticionBase(uri).GET().build();
        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        comprobarRespuesta(respuesta, "No se pudo descargar la copia de Supabase");

        String contenidoBase64 = extraerCampoJson(respuesta.body(), "contenido_base64");
        if (contenidoBase64.isBlank()) {
            throw new IOException("No hay una copia en Supabase para este usuario");
        }

        return Base64.getDecoder().decode(contenidoBase64);
    }

    // Comprueba que la tabla responde con la configuracion
    public void probarConexion() throws IOException, InterruptedException {
        validarConfiguracion();

        URI uri = URI.create(urlBase() + "/" + tablaCopias + "?select=id&limit=1");
        HttpRequest peticion = peticionAnonima(uri).GET().build();
        HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        comprobarRespuesta(respuesta, "No se pudo conectar con Supabase");
    }

    private HttpRequest.Builder peticionBase(URI uri) {
        return HttpRequest.newBuilder(uri)
                .header("apikey", obtenerApi())
                .header("Authorization", "Bearer " + sesion.obtenerTokenAcceso())
                .header("Accept", "application/json");
    }

    private HttpRequest.Builder peticionAnonima(URI uri) {
        return HttpRequest.newBuilder(uri)
                .header("apikey", obtenerApi())
                .header("Accept", "application/json");
    }

    private void validarConfiguracion() throws IOException {
        if (!estaConfigurado()) {
            throw new IOException("Faltan la URL o la clave de Supabase");
        }
    }

    private void validarSesion() throws IOException {
        if (!haySesionIniciada()) {
            throw new IOException("Inicia sesion para sincronizar con Supabase");
        }
    }

    private String urlBase() {
        String url = obtenerUrl().trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }

        if (url.endsWith("/rest/v1")) {
            return url;
        }

        return url + "/rest/v1";
    }

    private String urlAutenticacion() {
        String url = obtenerUrl().trim();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }

        if (url.endsWith("/auth/v1")) {
            return url;
        }

        return url + "/auth/v1";
    }

    private static String nombreUsuarioActual() {
        String nombre = SesionUsuario.getNombreUsuario();
        if (nombre == null || nombre.isBlank()) {
            return "usuario-" + SesionUsuario.getUsuarioId();
        }

        return nombre;
    }

    private static String textoSeguro(String texto) {
        if (texto == null) {
            return "";
        }

        return texto.trim();
    }

    private static String escaparJson(String texto) {
        return texto.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private static String extraerCampoJson(String json, String campo) {
        String patron = "\"" + campo + "\":\"";
        int inicio = json.indexOf(patron);
        if (inicio < 0) {
            return "";
        }

        inicio += patron.length();
        StringBuilder valor = new StringBuilder();
        boolean escapado = false;

        for (int i = inicio; i < json.length(); i++) {
            char caracter = json.charAt(i);

            if (escapado) {
                valor.append(caracter);
                escapado = false;
            } else if (caracter == '\\') {
                escapado = true;
            } else if (caracter == '"') {
                break;
            } else {
                valor.append(caracter);
            }
        }

        return valor.toString();
    }

    private static void comprobarRespuesta(HttpResponse<String> respuesta, String mensaje) throws IOException {
        int codigo = respuesta.statusCode();
        if (codigo >= 200 && codigo < 300) {
            return;
        }

        throw new IOException(mensaje + ". Codigo: " + codigo);
    }

    private static String mensajeSupabase(String json) {
        String mensaje = extraerCampoJson(json, "msg");
        if (mensaje.isBlank()) {
            mensaje = extraerCampoJson(json, "message");
        }

        return mensaje;
    }

    private static class SesionSupabase {
        private final String tokenAcceso;
        private final String idUsuario;
        private final String email;

        SesionSupabase(String tokenAcceso, String idUsuario, String email) {
            this.tokenAcceso = tokenAcceso;
            this.idUsuario = idUsuario;
            this.email = email;
        }

        String obtenerTokenAcceso() {
            return tokenAcceso;
        }

        String obtenerIdUsuario() {
            return idUsuario;
        }

        String obtenerEmail() {
            return email;
        }
    }
}
