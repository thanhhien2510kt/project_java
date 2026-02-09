package com.expensemanager.view.PlanningView;

import com.expensemanager.model.Category;
import com.expensemanager.model.PlannedTransaction;
import com.expensemanager.service.CategoryService;
import com.expensemanager.service.PlannedTransactionService;
import com.expensemanager.util.CurrencyUtil;
import com.expensemanager.util.MonthKeyUtil;

import com.expensemanager.view.CommonComponents.StyledComponents;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public class PlanningController {
    private final PlanningView view;
    private final JPanel contentPanel;
    private YearMonth currentMonth = YearMonth.now();

    private final PlannedTransactionService planningService;
    private final CategoryService categoryService;

    public PlanningController(PlanningView view) {
        this.view = view;
        this.planningService = new PlannedTransactionService();
        this.categoryService = new CategoryService();

        contentPanel = new JPanel(new MigLayout("wrap 1, fillx, insets 20 20 20 20, gapy 14",
                "[grow]", "[pref!][pref!][grow]"));
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setOpaque(true);
    }

    public JPanel getContentPanel() {
        return contentPanel;
    }

    public YearMonth getCurrentMonth() {
        return currentMonth;
    }

    public void setCurrentMonth(YearMonth month) {
        this.currentMonth = month;
        refresh();
    }

    public void openAddDialog() {
        new PlannedTransactionDialog(view.getMain(), currentMonth, PlannedTransactionDialog.Mode.ADD, null, this)
                .setVisible(true);
    }

    public void openEditDialog(PlannedTransaction pt) {
        new PlannedTransactionDialog(view.getMain(), currentMonth, PlannedTransactionDialog.Mode.EDIT, pt, this)
                .setVisible(true);
    }

    public void deletePlannedTransaction(PlannedTransaction pt) {
        int confirm = JOptionPane.showConfirmDialog(view.getMain(), "Delete this planned item?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                planningService.delete(pt.getId());
                refresh();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(view.getMain(), "Failed to delete: " + e.getMessage());
            }
        }
    }

    public List<Category> getAllCategories() {
        return categoryService.getAllCategories();
    }

    public void createPlannedTransaction(PlannedTransaction pt) throws Exception {
        planningService.create(pt);
        refresh();
    }

    public void updatePlannedTransaction(PlannedTransaction pt) throws Exception {
        planningService.update(pt);
        refresh();
    }

    public void refresh() {
        contentPanel.removeAll();
        String monthKey = MonthKeyUtil.of(currentMonth);

        try {
            List<PlannedTransaction> list = planningService.findAllByMonth(monthKey);
            long totalIncome = 0;
            long totalExpense = 0;

            for (PlannedTransaction pt : list) {
                if ("income".equalsIgnoreCase(pt.getType())) {
                    totalIncome += pt.getAmount();
                } else {
                    totalExpense += pt.getAmount();
                }
            }
            long balance = totalIncome - totalExpense;

            // Summary Cards
            JPanel summaryRow = new JPanel(
                    new MigLayout("ins 0, gap 20 0", "[grow,fill][grow,fill][grow,fill]", "[]"));
            summaryRow.setBackground(Color.WHITE);
            summaryRow.setOpaque(true);
            summaryRow.add(createSummaryCard("Planned Income", totalIncome, new Color(0x16A34A)), "grow");
            summaryRow.add(createSummaryCard("Planned Expense", totalExpense, new Color(0xB91C1C)), "grow");
            summaryRow.add(createSummaryCard("Projected Balance", balance, new Color(0x2563EB)), "grow");
            contentPanel.add(summaryRow, "growx");

            // List of items
            JPanel listContainer = new JPanel(new MigLayout("wrap 1, fillx, insets 0, gapy 12", "[grow]", "[]"));
            listContainer.setOpaque(false);

            JLabel title = new JLabel("Planned Items");
            title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
            listContainer.add(title);

            Map<String, Category> catMap = categoryService.getCategoryMap();

            for (PlannedTransaction pt : list) {
                Category cat = catMap.get(pt.getCategoryId());
                String catName = cat != null ? cat.getName() : "Unknown";
                listContainer.add(createItemRow(pt, catName), "growx");
            }

            JScrollPane scroll = new JScrollPane(listContainer);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            scroll.getViewport().setBackground(Color.WHITE);
            scroll.setOpaque(false);
            scroll.getVerticalScrollBar().setUnitIncrement(16);

            contentPanel.add(scroll, "grow, push");

        } catch (Exception ex) {
            contentPanel.add(new JLabel("Error: " + ex.getMessage()), "growx");
            ex.printStackTrace();
        }
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createSummaryCard(String title, long amount, Color color) {
        JPanel card = new JPanel(new MigLayout("wrap 1, ins 20", "[grow]", "[][grow]"));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        // Add border/shadow style manually or via paintComponent if needed.
        // For now using simple border.
        card.setBorder(BorderFactory.createLineBorder(new Color(0xE5E7EB), 1));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setForeground(new Color(0x6B7280));
        card.add(titleLbl);

        JLabel amountLbl = new JLabel(CurrencyUtil.format(amount));
        amountLbl.setFont(amountLbl.getFont().deriveFont(Font.BOLD, 20f));
        amountLbl.setForeground(color);
        card.add(amountLbl);

        return card;
    }

    private JPanel createItemRow(PlannedTransaction pt, String categoryName) {
        JPanel row = new JPanel(new MigLayout("ins 12, fillx", "[][grow][right]", "[]"));
        row.setBackground(new Color(0xF9FAFB));
        row.setOpaque(true);
        row.setBorder(BorderFactory.createLineBorder(new Color(0xE5E7EB), 1));

        // Icon/Color strip could be added here

        JPanel info = new JPanel(new MigLayout("ins 0, wrap 1", "[grow]", "[][]"));
        info.setOpaque(false);
        JLabel catLbl = new JLabel(categoryName);
        catLbl.setFont(catLbl.getFont().deriveFont(Font.BOLD, 14f));
        info.add(catLbl);
        if (pt.getNote() != null && !pt.getNote().isEmpty()) {
            JLabel noteLbl = new JLabel(pt.getNote());
            noteLbl.setForeground(Color.GRAY);
            info.add(noteLbl);
        }
        row.add(info, "growx");

        JPanel amountPanel = new JPanel(new MigLayout("ins 0, wrap 1", "[right]", "[][]"));
        amountPanel.setOpaque(false);
        boolean isIncome = "income".equalsIgnoreCase(pt.getType());
        JLabel amountLbl = new JLabel((isIncome ? "+ " : "- ") + CurrencyUtil.formatNoSymbol(pt.getAmount()) + " đ");
        amountLbl.setForeground(isIncome ? new Color(0x16A34A) : new Color(0xB91C1C));
        amountLbl.setFont(amountLbl.getFont().deriveFont(Font.BOLD, 14f));
        amountPanel.add(amountLbl);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        actions.setOpaque(false);

        JButton editBtn = new JButton(StyledComponents.createEditIcon(new Color(0x3B82F6)));
        editBtn.setPreferredSize(new Dimension(28, 28));
        editBtn.setContentAreaFilled(false);
        editBtn.setBorderPainted(false);
        editBtn.addActionListener(e -> openEditDialog(pt));
        actions.add(editBtn);

        JButton delBtn = new JButton("X");
        delBtn.setForeground(Color.RED);
        delBtn.setPreferredSize(new Dimension(28, 28));
        delBtn.setContentAreaFilled(false);
        delBtn.setBorderPainted(false);
        delBtn.addActionListener(e -> deletePlannedTransaction(pt));
        actions.add(delBtn);

        amountPanel.add(actions);
        row.add(amountPanel, "right");

        return row;
    }
}
