package com.example.client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;


public class TranslationDialog extends JDialog {
    
    private JComboBox<LanguageItem> languageComboBox;
    private JTextArea previewArea;
    private boolean confirmed = false;
    private String selectedLanguage;

    public TranslationDialog(Frame parent, Map<String, String> languages) {
        super(parent, "Перекласти документ", true);
        initComponents(languages);
    }

    private void initComponents(Map<String, String> languages) {
        setLayout(new BorderLayout(10, 10));
        setSize(500, 400);
        setLocationRelativeTo(getParent());

        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        topPanel.add(new JLabel("Виберіть мову перекладу:"));
        
        languageComboBox = new JComboBox<>();
        for (Map.Entry<String, String> entry : languages.entrySet()) {
            languageComboBox.addItem(new LanguageItem(entry.getKey(), entry.getValue()));
        }
        languageComboBox.setPreferredSize(new Dimension(200, 25));
        topPanel.add(languageComboBox);
        
        add(topPanel, BorderLayout.NORTH);

        
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Інформація"));
        
        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setText(
            "Переклад документа використовує DeepL API.\n\n" +
            "Після перекладу буде створено НОВИЙ документ з перекладеним текстом.\n" +
            "Оригінальний документ залишиться незмінним.\n\n" +
            "Підтримувані мови:\n" +
            "• Англійська, Німецька, Французька, Іспанська\n" +
            "• Українська, Польська\n" +
            "• Японська, Китайська, Корейська\n" +
            "• та багато інших...\n\n" 
        );
        
        JScrollPane scrollPane = new JScrollPane(previewArea);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(centerPanel, BorderLayout.CENTER);

        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JButton translateButton = new JButton("Перекласти");
        translateButton.addActionListener(e -> {
            LanguageItem selected = (LanguageItem) languageComboBox.getSelectedItem();
            if (selected != null) {
                selectedLanguage = selected.getCode();
                confirmed = true;
                dispose();
            }
        });
        
        JButton cancelButton = new JButton("Скасувати");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(translateButton);
        buttonPanel.add(cancelButton);
        
        add(buttonPanel, BorderLayout.SOUTH);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String getSelectedLanguage() {
        return selectedLanguage;
    }

    
    private static class LanguageItem {
        private String code;
        private String name;

        public LanguageItem(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() {
            return code;
        }

        @Override
        public String toString() {
            return name + " (" + code + ")";
        }
    }
}