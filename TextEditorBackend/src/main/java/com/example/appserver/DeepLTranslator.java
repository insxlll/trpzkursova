package com.example.appserver;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


@Component
public class DeepLTranslator {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    
    @Value("${deepl.api.key:}")
    private String apiKey;
    
    @Value("${deepl.api.url:https://api-free.deepl.com/v2/translate}")
    private String apiUrl;

    public DeepLTranslator() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public String translate(String text, String targetLanguage) throws Exception {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException("DeepL API ключ не налаштований. " +
                "Додайте deepl.api.key у application.properties");
        }

        
        String requestBody = String.format(
            "auth_key=%s&text=%s&target_lang=%s",
            URLEncoder.encode(apiKey, StandardCharsets.UTF_8),
            URLEncoder.encode(text, StandardCharsets.UTF_8),
            URLEncoder.encode(targetLanguage.toUpperCase(), StandardCharsets.UTF_8)
        );

        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        
        if (response.statusCode() == 200) {
            
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode translations = root.get("translations");
            
            if (translations != null && translations.isArray() && translations.size() > 0) {
                return translations.get(0).get("text").asText();
            } else {
                throw new Exception("Неочікуваний формат відповіді від DeepL API");
            }
        } else if (response.statusCode() == 403) {
            throw new Exception("Невірний API ключ DeepL або вичерпано ліміт");
        } else if (response.statusCode() == 456) {
            throw new Exception("Досягнуто ліміт символів DeepL API");
        } else {
            throw new Exception("DeepL API помилка (код " + response.statusCode() + "): " + response.body());
        }
    }

    public String[] translateLines(String[] lines, String targetLanguage) throws Exception {
        if (lines == null || lines.length == 0) {
            return lines;
        }

        List<String> translatedLines = new ArrayList<>();
        
        
        for (String line : lines) {
            if (line == null || line.trim().isEmpty()) {
                translatedLines.add(line);
            } else {
                String translated = translate(line, targetLanguage);
                translatedLines.add(translated);
            }
        }

        return translatedLines.toArray(new String[0]);
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.trim().isEmpty();
    }

    public static String[] getSupportedLanguages() {
        return new String[]{
            "BG", "CS", "DA", "DE", "EL", "EN", "ES", "ET", "FI", "FR",
            "HU", "ID", "IT", "JA", "KO", "LT", "LV", "NB", "NL", "PL",
            "PT", "RO", "SK", "SL", "SV", "TR", "UK", "ZH"
        };
    }


    public static String getLanguageName(String code) {
        switch (code.toUpperCase()) {
            case "BG": return "Болгарська";
            case "CS": return "Чеська";
            case "DA": return "Данська";
            case "DE": return "Німецька";
            case "EL": return "Грецька";
            case "EN": return "Англійська";
            case "ES": return "Іспанська";
            case "ET": return "Естонська";
            case "FI": return "Фінська";
            case "FR": return "Французька";
            case "HU": return "Угорська";
            case "ID": return "Індонезійська";
            case "IT": return "Італійська";
            case "JA": return "Японська";
            case "KO": return "Корейська";
            case "LT": return "Литовська";
            case "LV": return "Латвійська";
            case "NB": return "Норвезька";
            case "NL": return "Голландська";
            case "PL": return "Польська";
            case "PT": return "Португальська";
            case "RO": return "Румунська";
            case "SK": return "Словацька";
            case "SL": return "Словенська";
            case "SV": return "Шведська";
            case "TR": return "Турецька";
            case "UK": return "Українська";
            case "ZH": return "Китайська";
            default: return code;
        }
    }
}