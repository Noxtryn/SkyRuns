package dev.skyruns;

import com.google.gson.*;
import dev.skyruns.config.GlassConfig;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public final class Cloud {
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static long next;
    public static String status = "Offline", answer = "";
    private static int generation;

    public static void refresh() {
        next = 0;
        generation++;
        status = "Offline";
        answer = "";
    }
    static void tick() {
        if (System.currentTimeMillis() < next || !GlassConfig.get().online) return;
        next = System.currentTimeMillis() + 60000;
        send("", false);
    }
    static void send(String question, boolean chat) {
        var c = GlassConfig.get();
        if (!c.online || !(c.endpoint.startsWith("https://") || c.endpoint.matches("http://127[.]0[.]0[.]1:[0-9]+"))) {
            if (chat) answer = "Cloud nicht eingerichtet";
            else status = "Server fehlt";
            return;
        }
        int id = generation;
        if (chat) answer = "…";
        String json = new Gson().toJson(chat ? Map.of("question", question) : Map.of("install", c.install, "name", c.name));
        CompletableFuture.supplyAsync(() -> {
            try {
                var req = HttpRequest.newBuilder(URI.create(c.endpoint + (chat ? "/v1/chat" : "/v1/status")))
                    .timeout(Duration.ofSeconds(25)).header("Content-Type","application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)).build();
                var res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
                if (res.statusCode() != 200) return "Dienst nicht verfügbar";
                var data = JsonParser.parseString(res.body()).getAsJsonObject();
                return chat ? data.get("answer").getAsString() : data.get("online").getAsInt() + " online";
            } catch (Exception e) { return "Verbindung fehlgeschlagen"; }
        }).thenAccept(result -> net.minecraft.client.Minecraft.getInstance().execute(() -> {
            if (generation != id) return;
            if (chat) answer = result;
            else status = result;
        }));
    }
}
