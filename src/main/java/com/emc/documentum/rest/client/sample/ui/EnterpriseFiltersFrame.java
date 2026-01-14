/*
 * Copyright (c) 2026.
 */
package com.emc.documentum.rest.client.sample.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border;

/**
 * Enterprise-style filter screen (Compliance-style).
 *
 * Features:
 * - Show Filters toggle button
 * - Phone numbers input with "+" to add multiple
 * - Date range (From – To)
 */
public final class EnterpriseFiltersFrame extends JFrame {

    private JToggleButton showFiltersToggle;
    private final JPanel filtersPanel;
    private final PhoneNumbersPanel phoneNumbersPanel;
    private final DateRangePanel dateRangePanel;

    public EnterpriseFiltersFrame() {
        super("Enterprise Filters");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(920, 640));
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.setBackground(Colors.PAGE_BG);

        JPanel header = buildHeader();
        filtersPanel = buildFiltersPanel();

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.add(filtersPanel, BorderLayout.NORTH);
        content.add(buildResultsPlaceholder(), BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);

        phoneNumbersPanel = new PhoneNumbersPanel();
        dateRangePanel = new DateRangePanel();

        // Populate the filters panel body after we create dependent components.
        rebuildFiltersBody();

        // default state: show filters
        showFiltersToggle.setSelected(true);
        setFiltersVisible(true);
        pack();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(true);
        header.setBackground(Colors.HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Colors.BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Compliance Search");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setForeground(Colors.TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Use filters to narrow results. Keep the panel hidden to focus on review.");
        subtitle.setFont(subtitle.getFont().deriveFont(Font.PLAIN, 12f));
        subtitle.setForeground(Colors.TEXT_MUTED);
        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(subtitle);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);

        showFiltersToggle = new JToggleButton("Show Filters");
        showFiltersToggle.setFocusable(false);
        showFiltersToggle.setFont(showFiltersToggle.getFont().deriveFont(Font.BOLD, 12f));
        showFiltersToggle.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setFiltersVisible(showFiltersToggle.isSelected());
            }
        });

        JButton reset = new JButton("Reset");
        reset.setFocusable(false);
        reset.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                phoneNumbersPanel.resetToSingleRow();
                dateRangePanel.reset();
            }
        });

        JButton apply = new JButton("Apply");
        apply.setFocusable(false);
        apply.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onApplyFilters();
            }
        });

        actions.add(showFiltersToggle);
        actions.add(reset);
        actions.add(apply);

        header.add(left, BorderLayout.CENTER);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildFiltersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(true);
        panel.setBackground(Colors.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Colors.BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        return panel;
    }

    private void rebuildFiltersBody() {
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(0, 0, 10, 0);

        body.add(buildSection("Phone Numbers", phoneNumbersPanel.getComponent()), gbc);
        gbc.gridy++;
        body.add(buildSection("Date Range", dateRangePanel.getComponent()), gbc);
        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(buildHelperNote("Tip: Keep filters hidden while reviewing results."), gbc);

        filtersPanel.removeAll();
        filtersPanel.add(body, BorderLayout.CENTER);
        filtersPanel.revalidate();
        filtersPanel.repaint();
    }

    private JComponent buildSection(String title, JComponent content) {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setOpaque(false);

        JLabel label = new JLabel(title);
        label.setForeground(Colors.TEXT_PRIMARY);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));

        section.add(label, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        return section;
    }

    private JComponent buildHelperNote(String text) {
        JLabel note = new JLabel(text);
        note.setForeground(Colors.TEXT_MUTED);
        note.setFont(note.getFont().deriveFont(Font.PLAIN, 12f));
        return note;
    }

    private JComponent buildResultsPlaceholder() {
        JPanel card = new JPanel(new BorderLayout(0, 0));
        card.setOpaque(true);
        card.setBackground(Colors.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Colors.BORDER, 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JLabel header = new JLabel("Results");
        header.setFont(header.getFont().deriveFont(Font.BOLD, 12f));
        header.setForeground(Colors.TEXT_PRIMARY);

        JLabel empty = new JLabel("<html><div style='text-align:center'>No results loaded in this UX demo.<br/>Use Apply to see the captured filter values.</div></html>");
        empty.setHorizontalAlignment(SwingConstants.CENTER);
        empty.setForeground(Colors.TEXT_MUTED);

        card.add(header, BorderLayout.NORTH);
        card.add(new JSeparator(), BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(empty, BorderLayout.CENTER);
        card.add(center, BorderLayout.SOUTH);

        return card;
    }

    private void setFiltersVisible(boolean visible) {
        showFiltersToggle.setText(visible ? "Hide Filters" : "Show Filters");
        filtersPanel.setVisible(visible);
        // Ensure layout recalculates cleanly on toggle.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                validate();
                repaint();
            }
        });
    }

    private void onApplyFilters() {
        if (!dateRangePanel.isValidRange()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date range: 'From' must be on or before 'To'.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        List<String> phones = phoneNumbersPanel.getValues();
        Date from = dateRangePanel.getFrom();
        Date to = dateRangePanel.getTo();

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
        String fromStr = from == null ? "" : fmt.format(from);
        String toStr = to == null ? "" : fmt.format(to);

        StringBuilder sb = new StringBuilder();
        sb.append("Captured filters:\n\n");
        sb.append("Phone Numbers: ").append(phones.isEmpty() ? "(none)" : phones.toString()).append("\n");
        sb.append("Date Range: ").append(fromStr).append(" \u2013 ").append(toStr).append("\n");

        JOptionPane.showMessageDialog(this, sb.toString(), "Apply Filters", JOptionPane.INFORMATION_MESSAGE);
    }

    private static final class PhoneNumbersPanel {
        private final JPanel root;
        private final JPanel rows;
        private final JButton addButton;
        private final Border normalFieldBorder;
        private final Border errorFieldBorder;

        private PhoneNumbersPanel() {
            root = new JPanel(new BorderLayout(0, 8));
            root.setOpaque(false);

            JPanel toolbar = new JPanel(new BorderLayout(0, 0));
            toolbar.setOpaque(false);

            JLabel hint = new JLabel("Enter one or more phone numbers.");
            hint.setForeground(Colors.TEXT_MUTED);
            hint.setFont(hint.getFont().deriveFont(Font.PLAIN, 12f));

            addButton = new JButton("+");
            addButton.setToolTipText("Add phone number");
            addButton.setFocusable(false);
            addButton.setPreferredSize(new Dimension(44, 28));
            addButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    addRow("");
                }
            });

            toolbar.add(hint, BorderLayout.WEST);
            toolbar.add(addButton, BorderLayout.EAST);

            rows = new JPanel();
            rows.setOpaque(false);
            rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

            normalFieldBorder = UIManager.getBorder("TextField.border");
            errorFieldBorder = BorderFactory.createLineBorder(Colors.DANGER, 1);

            root.add(toolbar, BorderLayout.NORTH);
            root.add(rows, BorderLayout.CENTER);

            resetToSingleRow();
        }

        JComponent getComponent() {
            return root;
        }

        void resetToSingleRow() {
            rows.removeAll();
            addRow("");
            rows.revalidate();
            rows.repaint();
        }

        void addRow(String value) {
            final JPanel row = new JPanel(new GridBagLayout());
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1.0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(0, 0, 0, 8);

            final JTextField field = new JTextField(value);
            field.setPreferredSize(new Dimension(320, 28));
            field.setBorder(normalFieldBorder);

            JButton remove = new JButton("\u2013");
            remove.setToolTipText("Remove phone number");
            remove.setFocusable(false);
            remove.setPreferredSize(new Dimension(44, 28));
            remove.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    rows.remove(row);
                    if (rows.getComponentCount() == 0) {
                        addRow("");
                    }
                    rows.revalidate();
                    rows.repaint();
                }
            });

            row.add(field, gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.0;
            gbc.fill = GridBagConstraints.NONE;
            gbc.insets = new Insets(0, 0, 0, 0);
            row.add(remove, gbc);

            // spacing between rows
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setOpaque(false);
            wrap.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            wrap.add(row, BorderLayout.NORTH);

            rows.add(wrap);
        }

        List<String> getValues() {
            List<String> out = new ArrayList<String>();
            for (int i = 0; i < rows.getComponentCount(); i++) {
                Component wrap = rows.getComponent(i);
                if (!(wrap instanceof Container)) {
                    continue;
                }
                JTextField field = findFirstTextField((Container) wrap);
                if (field == null) {
                    continue;
                }
                String v = field.getText() == null ? "" : field.getText().trim();
                if (!"".equals(v)) {
                    out.add(v);
                }
            }
            return out;
        }

        private JTextField findFirstTextField(Container container) {
            for (int i = 0; i < container.getComponentCount(); i++) {
                Component c = container.getComponent(i);
                if (c instanceof JTextField) {
                    return (JTextField) c;
                }
                if (c instanceof Container) {
                    JTextField nested = findFirstTextField((Container) c);
                    if (nested != null) {
                        return nested;
                    }
                }
            }
            return null;
        }
    }

    private static final class DateRangePanel {
        private final JPanel root;
        private final JSpinner from;
        private final JSpinner to;
        private final Border normalBorder;
        private final Border errorBorder;

        private DateRangePanel() {
            root = new JPanel(new GridBagLayout());
            root.setOpaque(false);

            normalBorder = BorderFactory.createLineBorder(Colors.BORDER, 1);
            errorBorder = BorderFactory.createLineBorder(Colors.DANGER, 1);

            from = createDateSpinner();
            to = createDateSpinner();

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(0, 0, 0, 8);
            root.add(new JLabel("From"), gbc);

            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 0.5;
            root.add(from, gbc);

            gbc.gridx = 2;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0.0;
            gbc.insets = new Insets(0, 12, 0, 8);
            root.add(new JLabel("To"), gbc);

            gbc.gridx = 3;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 0.5;
            gbc.insets = new Insets(0, 0, 0, 0);
            root.add(to, gbc);

            root.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
            reset();
        }

        JComponent getComponent() {
            return root;
        }

        void reset() {
            from.setValue(new Date());
            to.setValue(new Date());
            setSpinnerBorder(from, normalBorder);
            setSpinnerBorder(to, normalBorder);
        }

        Date getFrom() {
            return (Date) from.getValue();
        }

        Date getTo() {
            return (Date) to.getValue();
        }

        boolean isValidRange() {
            Date f = getFrom();
            Date t = getTo();
            boolean ok = (f == null || t == null || !f.after(t));
            setSpinnerBorder(from, ok ? normalBorder : errorBorder);
            setSpinnerBorder(to, ok ? normalBorder : errorBorder);
            return ok;
        }

        private JSpinner createDateSpinner() {
            SpinnerDateModel model = new SpinnerDateModel();
            JSpinner s = new JSpinner(model);
            s.setPreferredSize(new Dimension(180, 28));
            s.setEditor(new JSpinner.DateEditor(s, "yyyy-MM-dd"));
            // Ensure a consistent, enterprise look on platforms with no field border.
            setSpinnerBorder(s, normalBorder);
            return s;
        }

        private void setSpinnerBorder(JSpinner spinner, Border border) {
            JComponent editor = spinner.getEditor() instanceof JComponent ? (JComponent) spinner.getEditor() : null;
            if (editor != null) {
                editor.setBorder(border);
            }
        }
    }

    private static final class Colors {
        static final Color PAGE_BG = new Color(0xF5F7FA);
        static final Color CARD_BG = Color.WHITE;
        static final Color HEADER_BG = new Color(0xFDFDFE);
        static final Color BORDER = new Color(0xD7DEE7);
        static final Color TEXT_PRIMARY = new Color(0x1F2A37);
        static final Color TEXT_MUTED = new Color(0x6B7280);
        static final Color DANGER = new Color(0xB91C1C);
    }
}

