package com.expensemanager.view.PlanningView;

import com.expensemanager.model.Category;
import com.expensemanager.model.PlannedTransaction;
import com.expensemanager.util.CurrencyUtil;
import com.expensemanager.util.MonthKeyUtil;
import com.expensemanager.view.CommonComponents.MainFrame;
import com.expensemanager.view.CommonComponents.StyledComponents;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.util.List;

public class PlannedTransactionDialog extends JDialog {

    public enum Mode {
        ADD, EDIT
    }

    private static final int CARD_ARC = 30;
    private static final int CONTROL_HEIGHT = 48;

    private final YearMonth month;
    private final Mode mode;
    private final PlannedTransaction existing;
    private final PlanningController controller;

    private JComboBox<String> typeCombo;
    private JComboBox<Category> categoryCombo;
    private JTextField amountField;
    private JTextField noteField;

    public PlannedTransactionDialog(MainFrame main, YearMonth month, Mode mode, PlannedTransaction existing,
            PlanningController controller) {
        super(main, mode == Mode.ADD ? "Add Planned Item" : "Edit Planned Item", true);
        this.month = month;
        this.mode = mode;
        this.existing = existing;
        this.controller = controller;

        setSize(460, 480);
        setLocationRelativeTo(main);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new MigLayout("ins 20 20 16 20, wrap 1, gapy 12",
                "[grow]", "[]"));
        form.setBackground(Color.WHITE);

        // Type
        form.add(createLabel("Type *"), "alignx left");
        typeCombo = StyledComponents.createStyledComboBox(CONTROL_HEIGHT, CARD_ARC);
        typeCombo.addItem("Expense");
        typeCombo.addItem("Income");
        if (existing != null && "income".equalsIgnoreCase(existing.getType())) {
            typeCombo.setSelectedItem("Income");
        }
        form.add(typeCombo, "growx, h 48!");

        // Category
        form.add(createLabel("Category *"), "alignx left");
        categoryCombo = createStyledCategoryCombo();
        refillCategories();
        if (existing != null && existing.getCategoryId() != null) {
            setSelectedCategory(existing.getCategoryId());
        }
        form.add(categoryCombo, "growx, h 48!");

        // Amount
        form.add(createLabel("Amount *"), "alignx left");
        amountField = StyledComponents.createStyledTextField();
        CurrencyUtil.applyThousandSeparator(amountField);
        if (existing != null) {
            amountField.setText(CurrencyUtil.formatNoSymbol(existing.getAmount()));
        }
        form.add(amountField, "growx, h 48!");

        // Note
        form.add(createLabel("Note"), "alignx left");
        noteField = StyledComponents.createStyledTextField();
        if (existing != null) {
            noteField.setText(existing.getNote());
        }
        form.add(noteField, "growx, h 48!");

        add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new MigLayout("ins 0 20 20 20, gap 10", "[grow][grow]", "[]"));
        footer.setBackground(Color.WHITE);

        JButton cancel = StyledComponents.createSecondaryFunctionButton("Cancel", 0);
        cancel.addActionListener(e -> dispose());
        footer.add(cancel, "growx, h 48!");

        String saveText = mode == Mode.ADD ? "Add Item" : "Update Item";
        JButton save = StyledComponents.createPrimaryFunctionButton(saveText, 0);
        save.addActionListener(e -> onSave());
        footer.add(save, "growx, h 48!");

        add(footer, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.PLAIN, 14f));
        return label;
    }

    private JComboBox<Category> createStyledCategoryCombo() {
        JComboBox<Category> combo = StyledComponents.createStyledComboBox(CONTROL_HEIGHT, CARD_ARC);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Category) {
                    setText(((Category) value).getName());
                }
                if (isSelected) {
                    c.setBackground(new Color(0x155DFC));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        });
        return combo;
    }

    private void refillCategories() {
        categoryCombo.removeAllItems();
        List<Category> available = controller.getAllCategories();
        for (Category c : available) {
            categoryCombo.addItem(c);
        }
    }

    private void setSelectedCategory(String catId) {
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            Category c = categoryCombo.getItemAt(i);
            if (c.getId().equals(catId)) {
                categoryCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onSave() {
        String rawAmount = CurrencyUtil.parseRawNumber(amountField.getText());
        if (rawAmount.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Amount is required.");
            return;
        }
        long amount;
        try {
            amount = Long.parseLong(rawAmount);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount.");
            return;
        }

        Category c = (Category) categoryCombo.getSelectedItem();
        if (c == null) {
            JOptionPane.showMessageDialog(this, "Select a category.");
            return;
        }

        String typeStr = (String) typeCombo.getSelectedItem();
        String type = "expense";
        if ("Income".equalsIgnoreCase(typeStr)) {
            type = "income";
        }

        try {
            PlannedTransaction pt = existing != null ? existing : new PlannedTransaction();
            pt.setAmount(amount);
            pt.setCategoryId(c.getId());
            pt.setType(type);
            pt.setNote(noteField.getText());
            pt.setMonthKey(MonthKeyUtil.of(month));

            if (mode == Mode.ADD) {
                controller.createPlannedTransaction(pt);
            } else {
                controller.updatePlannedTransaction(pt);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage());
        }
    }
}
