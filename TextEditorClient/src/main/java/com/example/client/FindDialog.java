package com.example.client;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultHighlighter;
import javax.swing.text.Highlighter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.text.JTextComponent;

public class FindDialog extends JDialog {
    private final JTextField searchField;
    private final JCheckBox caseSensitiveCheckBox;
    private final JCheckBox wholeWordCheckBox;
    private final JLabel resultsLabel;
    private final JButton findNextButton;
    private final JButton findPreviousButton;
    private final JButton findAllButton;
    private final JTextComponent textComponent;
    
    private List<Integer> foundPositions;
    private int currentPosition = -1;
    private Highlighter.HighlightPainter highlightPainter;
    private Highlighter.HighlightPainter currentHighlightPainter;

    public FindDialog(Frame parent, JTextComponent textComponent) {
        super(parent, "Пошук", false); 
        this.textComponent = textComponent;
        this.searchField = new JTextField(25);
        this.caseSensitiveCheckBox = new JCheckBox("Враховувати регістр");
        this.wholeWordCheckBox = new JCheckBox("Тільки цілі слова");
        this.resultsLabel = new JLabel("Введіть текст для пошуку");
        this.findNextButton = new JButton("Наступне");
        this.findPreviousButton = new JButton("Попереднє");
        this.findAllButton = new JButton("Знайти всі");
        this.foundPositions = new ArrayList<>();
        
        
        this.highlightPainter = new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 255, 0, 100)); 
        this.currentHighlightPainter = new DefaultHighlighter.DefaultHighlightPainter(new Color(255, 165, 0, 150)); 
        
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        ((JPanel)getContentPane()).setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        JLabel searchLabel = new JLabel("Знайти:");
        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        
        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        optionsPanel.add(caseSensitiveCheckBox);
        optionsPanel.add(wholeWordCheckBox);

        
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(optionsPanel, BorderLayout.CENTER);

        
        JPanel resultsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        resultsLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        resultsLabel.setForeground(Color.DARK_GRAY);
        resultsPanel.add(resultsLabel);

        
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        findPreviousButton.setEnabled(false);
        findNextButton.setEnabled(false);
        
        JButton closeButton = new JButton("Закрити");

        buttonsPanel.add(findAllButton);
        buttonsPanel.add(findPreviousButton);
        buttonsPanel.add(findNextButton);
        buttonsPanel.add(closeButton);

        
        searchField.addActionListener(e -> findAll());
        findAllButton.addActionListener(e -> findAll());
        findNextButton.addActionListener(e -> findNext());
        findPreviousButton.addActionListener(e -> findPrevious());
        closeButton.addActionListener(e -> {
            clearHighlights();
            dispose();
        });

        
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void changedUpdate(javax.swing.event.DocumentEvent e) { findAll(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { findAll(); }
            public void insertUpdate(javax.swing.event.DocumentEvent e) { findAll(); }
        });

        
        caseSensitiveCheckBox.addActionListener(e -> findAll());
        wholeWordCheckBox.addActionListener(e -> findAll());

        
        add(topPanel, BorderLayout.NORTH);
        add(resultsPanel, BorderLayout.CENTER);
        add(buttonsPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(findNextButton);
        
        
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                clearHighlights();
            }
        });
    }

    private void findAll() {
        clearHighlights();
        foundPositions.clear();
        currentPosition = -1;

        String searchText = searchField.getText();
        if (searchText.isEmpty()) {
            resultsLabel.setText("Введіть текст для пошуку");
            findNextButton.setEnabled(false);
            findPreviousButton.setEnabled(false);
            return;
        }

        String text = textComponent.getText();
        boolean caseSensitive = caseSensitiveCheckBox.isSelected();
        boolean wholeWord = wholeWordCheckBox.isSelected();

        if (!caseSensitive) {
            text = text.toLowerCase();
            searchText = searchText.toLowerCase();
        }

        int index = 0;
        while ((index = text.indexOf(searchText, index)) >= 0) {
            
            if (wholeWord) {
                boolean isWholeWord = true;
                if (index > 0 && Character.isLetterOrDigit(text.charAt(index - 1))) {
                    isWholeWord = false;
                }
                if (index + searchText.length() < text.length() && 
                    Character.isLetterOrDigit(text.charAt(index + searchText.length()))) {
                    isWholeWord = false;
                }
                if (!isWholeWord) {
                    index++;
                    continue;
                }
            }

            foundPositions.add(index);
            highlightText(index, index + searchText.length(), highlightPainter);
            index += searchText.length();
        }

        if (foundPositions.isEmpty()) {
            resultsLabel.setText("Нічого не знайдено");
            resultsLabel.setForeground(Color.RED);
            findNextButton.setEnabled(false);
            findPreviousButton.setEnabled(false);
        } else {
            resultsLabel.setText("Знайдено: " + foundPositions.size() + " збіг(ів)");
            resultsLabel.setForeground(new Color(0, 128, 0));
            findNextButton.setEnabled(true);
            findPreviousButton.setEnabled(foundPositions.size() > 1);
            
            
            if (!foundPositions.isEmpty()) {
                currentPosition = 0;
                highlightCurrent();
            }
        }
    }

    private void findNext() {
        if (foundPositions.isEmpty()) return;
        
        currentPosition = (currentPosition + 1) % foundPositions.size();
        highlightCurrent();
    }

    private void findPrevious() {
        if (foundPositions.isEmpty()) return;
        
        currentPosition--;
        if (currentPosition < 0) {
            currentPosition = foundPositions.size() - 1;
        }
        highlightCurrent();
    }

    private void highlightCurrent() {
        if (currentPosition < 0 || currentPosition >= foundPositions.size()) return;

        
        removeCurrentHighlight();

        int pos = foundPositions.get(currentPosition);
        String searchText = searchField.getText();
        
        
        highlightText(pos, pos + searchText.length(), currentHighlightPainter);

        
        try {
            textComponent.setCaretPosition(pos);
            Rectangle viewRect = textComponent.modelToView(pos);
            if (viewRect != null) {
                textComponent.scrollRectToVisible(viewRect);
            }
        } catch (BadLocationException e) {
            e.printStackTrace();
        }

        
        resultsLabel.setText("Результат " + (currentPosition + 1) + " з " + foundPositions.size());
        resultsLabel.setForeground(new Color(0, 100, 200));
    }

    private void highlightText(int start, int end, Highlighter.HighlightPainter painter) {
        try {
            textComponent.getHighlighter().addHighlight(start, end, painter);
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void removeCurrentHighlight() {
        
        Highlighter highlighter = textComponent.getHighlighter();
        Highlighter.Highlight[] highlights = highlighter.getHighlights();
        for (Highlighter.Highlight highlight : highlights) {
            if (highlight.getPainter() == currentHighlightPainter) {
                highlighter.removeHighlight(highlight);
            }
        }
    }

    private void clearHighlights() {
        textComponent.getHighlighter().removeAllHighlights();
    }

    @Override
    public void dispose() {
        clearHighlights();
        super.dispose();
    }
}