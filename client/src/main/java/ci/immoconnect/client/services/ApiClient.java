package ci.immoconnect.client.services;

import ci.immoconnect.commun.erreurs.CodeErreur;
import ci.immoconnect.commun.erreurs.ErreurApi;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public final class ApiClient {
    private static final Jsonb JSON = JsonbBuilder.create();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private ApiClient() { }

    public static <T> T get(String chemin, Class<T> type) { return lire(envoyer("GET", chemin, null), type); }
    public static <T> List<T> getListe(String chemin, Class<T> element) { return lireListe(envoyer("GET", chemin, null), element); }
    public static <T> T post(String chemin, Object corps, Class<T> type) { return lire(envoyer("POST", chemin, corps), type); }
    public static <T> T put(String chemin, Object corps, Class<T> type) { return lire(envoyer("PUT", chemin, corps), type); }
    public static void post(String chemin, Object corps) { envoyer("POST", chemin, corps); }
    public static void put(String chemin, Object corps) { envoyer("PUT", chemin, corps); }
    public static <T> List<T> postListe(String chemin, Object corps, Class<T> element) { return lireListe(envoyer("POST", chemin, corps), element); }
    public static <T> List<T> putListe(String chemin, Object corps, Class<T> element) { return lireListe(envoyer("PUT", chemin, corps), element); }
    public static <T> T deleteObjet(String chemin, Class<T> type) { return lire(envoyer("DELETE", chemin, null), type); }
    public static void delete(String chemin) { envoyer("DELETE", chemin, null); }

    private static String envoyer(String methode, String chemin, Object corps) {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(Config.adresseBackend() + chemin))
                .timeout(Duration.ofSeconds(60))
                .header("Accept", "application/json")
                .header("User-Agent", "IMMOConnect/1.0");
        String jeton = Session.jeton();
        if (jeton != null) b.header("Authorization", "Bearer " + jeton);
        if (corps != null) {
            b.header("Content-Type", "application/json; charset=utf-8");
            b.method(methode, HttpRequest.BodyPublishers.ofString(JSON.toJson(corps), StandardCharsets.UTF_8));
        } else if ("POST".equals(methode) || "PUT".equals(methode)) {
            b.header("Content-Type", "application/json; charset=utf-8");
            b.method(methode, HttpRequest.BodyPublishers.ofString("{}"));
        } else {
            b.method(methode, HttpRequest.BodyPublishers.noBody());
        }
        HttpResponse<String> r;
        try {
            r = HTTP.send(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw ServiceException.de(CodeErreur.CONNEXION_IMPOSSIBLE);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw ServiceException.de(CodeErreur.CONNEXION_IMPOSSIBLE);
        }
        if (r.statusCode() >= 400) throw erreur(r);
        return r.body();
    }

    private static ServiceException erreur(HttpResponse<String> r) {
        try {
            ErreurApi e = JSON.fromJson(r.body(), ErreurApi.class);
            if (e != null && e.code() != null) {
                if (CodeErreur.NON_CONNECTE.name().equals(e.code())) Session.fermer();
                return new ServiceException(e.code(), e.message(), e.champ());
            }
        } catch (RuntimeException ignoree) { }
        if (r.statusCode() == 404) return ServiceException.de(CodeErreur.CONNEXION_IMPOSSIBLE);
        return ServiceException.de(CodeErreur.ERREUR_SERVEUR);
    }

    private static <T> T lire(String corps, Class<T> type) {
        if (type == Void.class || corps == null || corps.isBlank()) return null;
        return JSON.fromJson(normaliser(corps, type), type);
    }

    private static <T> List<T> lireListe(String corps, Class<T> element) {
        if (corps == null || corps.isBlank()) return List.of();
        Type t = new ParameterizedType() {
            public Type[] getActualTypeArguments() { return new Type[] {element}; }
            public Type getRawType() { return List.class; }
            public Type getOwnerType() { return null; }
        };
        return JSON.fromJson(normaliser(corps, t), t);
    }

    private static String normaliser(String corps, Type type) {
        String c = corps.trim();
        if (!(c.startsWith("{") || c.startsWith("["))) return corps;
        try {
            Object arbre = JSON.fromJson(c, Object.class);
            return JSON.toJson(DatesJson.normaliser(arbre, type));
        } catch (RuntimeException e) {
            return corps;
        }
    }
}
