package com.example.appserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/translate")
@CrossOrigin(origins = "*")
public class TranslationController {

    @Autowired
    private TranslationService translationService;

    @PostMapping("/document/{id}")
    public ResponseEntity<?> translateDocument(
            @PathVariable Integer id,
            @RequestBody TranslationRequest request) {
        try {
            String targetLanguage = request.getTargetLanguage();
            
            if (targetLanguage == null || targetLanguage.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Цільова мова не вказана"));
            }

            Document translatedDocument = translationService.translateDocument(id, targetLanguage);
            
            return ResponseEntity.ok(translatedDocument);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Помилка при перекладі: " + e.getMessage()));
        }
    }

    @PostMapping("/text")
    public ResponseEntity<?> translateText(@RequestBody TranslationRequest request) {
        try {
            String text = request.getText();
            String targetLanguage = request.getTargetLanguage();

            if (text == null || text.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Текст для перекладу не вказано"));
            }

            if (targetLanguage == null || targetLanguage.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Цільова мова не вказана"));
            }

            String translatedText = translationService.translateText(text, targetLanguage);
            
            Map<String, String> response = new HashMap<>();
            response.put("originalText", text);
            response.put("translatedText", translatedText);
            response.put("targetLanguage", targetLanguage);
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Помилка при перекладі: " + e.getMessage()));
        }
    }

    @GetMapping("/languages")
    public ResponseEntity<?> getSupportedLanguages() {
        String[] languages = DeepLTranslator.getSupportedLanguages();
        
        Map<String, String> languageMap = new HashMap<>();
        for (String code : languages) {
            languageMap.put(code, DeepLTranslator.getLanguageName(code));
        }
        
        return ResponseEntity.ok(languageMap);
    }

    @GetMapping("/status")
    public ResponseEntity<?> getStatus() {
        boolean available = translationService.isAvailable();
        
        Map<String, Object> status = new HashMap<>();
        status.put("available", available);
        status.put("message", available 
            ? "DeepL API налаштований і готовий до роботи" 
            : "DeepL API не налаштований. Додайте API ключ у application.properties");
        
        return ResponseEntity.ok(status);
    }

    
    public static class TranslationRequest {
        private String text;
        private String targetLanguage;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getTargetLanguage() {
            return targetLanguage;
        }

        public void setTargetLanguage(String targetLanguage) {
            this.targetLanguage = targetLanguage;
        }
    }
}