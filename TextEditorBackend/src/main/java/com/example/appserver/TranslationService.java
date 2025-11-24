package com.example.appserver;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TranslationService implements IAutoTranslation {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DeepLTranslator deepLTranslator;

    @Override
    public Document translateDocument(Integer documentId, String targetLanguage) {
        if (documentId == null) {
            throw new IllegalArgumentException("ID документа не може бути null");
        }

        
        Document document = documentRepository.findById(documentId.longValue())
                .orElseThrow(() -> new IllegalArgumentException("Документ з ID " + documentId + " не знайдено"));

        try {
            
            if (!deepLTranslator.isConfigured()) {
                throw new IllegalStateException("DeepL API не налаштований");
            }

            
            String[] originalContent = document.getContent();
            String[] translatedContent = deepLTranslator.translateLines(originalContent, targetLanguage);

            
            String translatedTitle = deepLTranslator.translate(document.getTitle(), targetLanguage);

            
            Document translatedDocument = new Document();
            translatedDocument.setTitle(translatedTitle + " (" + DeepLTranslator.getLanguageName(targetLanguage) + ")");
            translatedDocument.setContent(translatedContent);

            
            return documentRepository.save(translatedDocument);

        } catch (Exception e) {
            throw new RuntimeException("Помилка при перекладі документа: " + e.getMessage(), e);
        }
    }

    public String translateText(String text, String targetLanguage) throws Exception {
        return deepLTranslator.translate(text, targetLanguage);
    }

    public boolean isAvailable() {
        return deepLTranslator.isConfigured();
    }
}