package com.expensemanager.view.PlanningView;

import com.expensemanager.view.CommonComponents.MainFrame;
import com.expensemanager.view.CommonComponents.StyledComponents;

import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public class PlanningView extends JPanel {

    private final MainFrame main;
    private final PlanningController controller;

    public PlanningView(MainFrame main) {
        this.main = main;
        this.controller = new PlanningController(this);

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);

        // Scrollable content
        JScrollPane scroll = new JScrollPane(controller.getContentPanel());
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // Initial load
        controller.refresh();
    }

    public MainFrame getMain() {
        return main;
    }

    public void refresh() {
        controller.refresh();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new MigLayout("insets 20 20 10 20, fillx", "[grow][right]", "[]"));
        header.setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel(new MigLayout("insets 0, gap 0, wrap 1"));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Planned Transactions");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(0x111827));
        titlePanel.add(title);

        JLabel subtitle = new JLabel("Manage your planned income and expenses");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(0x6B7280));
        titlePanel.add(subtitle);

        header.add(titlePanel);

        // Month Navigation + Add Button
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        JButton prevMonth = StyledComponents.createSecondaryFunctionButton("<", 40);
        prevMonth.addActionListener(e -> controller.setCurrentMonth(controller.getCurrentMonth().minusMonths(1)));

        JLabel monthLabel = new JLabel(controller.getCurrentMonth().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        monthLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        monthLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JButton nextMonth = StyledComponents.createSecondaryFunctionButton(">", 40);
        nextMonth.addActionListener(e -> controller.setCurrentMonth(controller.getCurrentMonth().plusMonths(1)));

        actions.add(prevMonth);
        actions.add(monthLabel);
        actions.add(nextMonth);

        JButton addButton = StyledComponents.createPrimaryFunctionButton("+ Add Item", 0);
        addButton.addActionListener(e -> controller.openAddDialog());
        actions.add(addButton);

        header.add(actions);

        return header;
    }
}
