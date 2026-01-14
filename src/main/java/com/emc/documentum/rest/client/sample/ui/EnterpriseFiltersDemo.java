/*
 * Copyright (c) 2026.
 */
package com.emc.documentum.rest.client.sample.ui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Standalone UI demo for an enterprise-style filter panel (Compliance-style).
 */
public final class EnterpriseFiltersDemo {
    private EnterpriseFiltersDemo() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                setSystemLookAndFeel();
                EnterpriseFiltersFrame frame = new EnterpriseFiltersFrame();
                frame.setVisible(true);
            }
        });
    }

    private static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Throwable ignored) {
            // best effort only
        }
    }
}
