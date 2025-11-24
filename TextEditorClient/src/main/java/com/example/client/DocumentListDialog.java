package com.example.client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class DocumentListDialog extends JDialog {
    private JTable documentTable;
    private DefaultTableModel tableModel;
    private Long selectedDocumentId;
    private boolean documentSelected = false;

    public DocumentListDialog(Frame parent, List<Document> documents) {
        super(parent, "Всі документи", true);
        initUI(documents);
    }

    private void initUI(List<Document> documents) {
        setLayout(new BorderLayout(10, 10));
        setSize(700, 400);
        setLocationRelativeTo(getParent());

        
        String[] columnNames = {"ID", "Назва документа", "Кількість рядків"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; 
            }
        };

        documentTable = new JTable(tableModel);
        documentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        documentTable.getTableHeader().setReorderingAllowed(false);
        
        
        documentTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        documentTable.getColumnModel().getColumn(1).setPreferredWidth(400);
        documentTable.getColumnModel().getColumn(2).setPreferredWidth(150);

        
        for (Document doc : documents) {
            Object[] row = {
                doc.getId(),
                doc.getTitle(),
                doc.getContent() != null ? doc.getContent().length : 0
            };
            tableModel.addRow(row);
        }

        
        documentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedDocument();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(documentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        JButton openButton = new JButton("Відкрити");
        JButton closeButton = new JButton("Закрити");

        openButton.addActionListener(e -> openSelectedDocument());
        closeButton.addActionListener(e -> dispose());

        buttonPanel.add(openButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JLabel infoLabel = new JLabel("Всього документів: " + documents.size());
        infoLabel.setFont(new Font("Arial", Font.BOLD, 12));
        infoPanel.add(infoLabel);
        add(infoPanel, BorderLayout.NORTH);
    }

    private void openSelectedDocument() {
        int selectedRow = documentTable.getSelectedRow();
        if (selectedRow != -1) {
            selectedDocumentId = (Long) tableModel.getValueAt(selectedRow, 0);
            documentSelected = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Будь ласка, оберіть документ зі списку",
                    "Документ не обрано",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    public Long getSelectedDocumentId() {
        return selectedDocumentId;
    }

    public boolean isDocumentSelected() {
        return documentSelected;
    }
}