package com.village.npc;

import com.village.game.Message;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class LlmBrain implements NpcBrain {
    private final String endpoint;
    private final String apiKey;
    private final String model;
    private final HttpClient client;
    private final NpcBrain fallback;

    public LlmBrain(NpcBrain fallback) {
        this.endpoint = env("NPC_AI_ENDPOINT", "https://api.openai.com/v1/chat/completions");
        this.apiKey = System.getenv("NPC_AI_API_KEY");
        this.model = env("NPC_AI_MODEL", "gpt-4o-mini");
        this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.fallback = fallback;
    }

    public static boolean isConfigured() {
        String key = System.getenv("NPC_AI_API_KEY");
        return key != null && !key.trim().isEmpty();
    }

    @Override
    public String reply(Npc npc, List<Message> history, String playerMessage) {
        if (!isConfigured()) {
            return fallback.reply(npc, history, playerMessage);
        }
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(buildBody(npc, history)))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / 100 != 2) {
                return fallback.reply(npc, history, playerMessage);
            }
            String content = extractContent(response.body());
            if (content == null || content.trim().isEmpty()) {
                return fallback.reply(npc, history, playerMessage);
            }
            return content.trim();
        } catch (Exception e) {
            return fallback.reply(npc, history, playerMessage);
        }
    }

    private String buildBody(Npc npc, List<Message> history) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"model\":\"").append(escape(model))
          .append("\",\"max_tokens\":150,\"temperature\":0.8,\"messages\":[");
        sb.append("{\"role\":\"system\",\"content\":\"")
          .append(escape(npc.getPersonality()
                  + " Tu dois répondre en français, en restant strictement dans ton personnage,"
                  + " en 1 à 3 phrases courtes."))
          .append("\"}");
        for (Message msg : history) {
            String role = msg.speaker().equals(npc.getName()) ? "assistant" : "user";
            sb.append(",{\"role\":\"").append(role)
              .append("\",\"content\":\"").append(escape(msg.text())).append("\"}");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String env(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.trim().isEmpty()) ? def : v.trim();
    }

    static String escape(String s) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    static String extractContent(String json) {
        int idx = json.indexOf("\"content\"");
        if (idx < 0) {
            return null;
        }
        int colon = json.indexOf(':', idx);
        int q1 = json.indexOf('"', colon);
        if (q1 < 0) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = q1 + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char n = json.charAt(++i);
                switch (n) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            try {
                                sb.append((char) Integer.parseInt(json.substring(i + 1, i + 5), 16));
                                i += 4;
                            } catch (NumberFormatException e) {
                                sb.append('u');
                            }
                        }
                        break;
                    default: sb.append(n);
                }
            } else if (c == '"') {
                return sb.toString();
            } else {
                sb.append(c);
            }
        }
        return null;
    }
}
