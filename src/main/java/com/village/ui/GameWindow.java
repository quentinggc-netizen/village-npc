package com.village.ui;

import com.village.game.GameEngine;
import com.village.game.Message;
import com.village.game.World;
import com.village.npc.Npc;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.WindowConstants;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;

public class GameWindow extends JFrame {
    private static final int CELL = 30;

    private final GameEngine engine;
    private final MapPanel mapPanel;
    private final JTextArea logArea;
    private final JTextField inputField;
    private final JLabel statusLabel;

    public GameWindow(GameEngine engine) {
        super("Village des PNJ — cerveau : " + engine.getBrain().getClass().getSimpleName());
        this.engine = engine;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        mapPanel = new MapPanel();
        logArea = new JTextArea(9, 46);
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        inputField = new JTextField();
        inputField.addActionListener(e -> send());
        statusLabel = new JLabel(" ");

        bindKeys();

        JPanel south = new JPanel(new BorderLayout(4, 4));
        south.setBorder(BorderFactory.createEmptyBorder(4, 6, 6, 6));
        south.add(inputField, BorderLayout.NORTH);
        south.add(new JScrollPane(logArea), BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(statusLabel, BorderLayout.NORTH);
        getContentPane().add(mapPanel, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        refresh();
    }

    private void bindKeys() {
        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();
        bind(im, am, "moveUp", () -> tryMove(0, -1), "UP", "Z", "W");
        bind(im, am, "moveDown", () -> tryMove(0, 1), "DOWN", "S");
        bind(im, am, "moveLeft", () -> tryMove(-1, 0), "LEFT", "Q", "A");
        bind(im, am, "moveRight", () -> tryMove(1, 0), "RIGHT", "D");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_E, 0), "focusInput");
        am.put("focusInput", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                inputField.requestFocusInWindow();
            }
        });
    }

    private void bind(InputMap im, ActionMap am, String name, Runnable action, String... keys) {
        for (String k : keys) {
            im.put(KeyStroke.getKeyStroke(k), name);
        }
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    private void tryMove(int dx, int dy) {
        if (inputField.hasFocus()) {
            return;
        }
        engine.movePlayer(dx, dy);
        refresh();
    }

    private void send() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            return;
        }
        inputField.setText("");
        engine.talk(text);
        refresh();
    }

    private void refresh() {
        StringBuilder sb = new StringBuilder();
        for (Message m : engine.getLog()) {
            sb.append(m).append('\n');
        }
        logArea.setText(sb.toString());
        logArea.setCaretPosition(logArea.getDocument().getLength());
        Npc near = engine.nearestNpc();
        statusLabel.setText(near != null
                ? "PNJ à portée : " + near.getName()
                  + " — écris ton message ci-dessous, Entrée pour envoyer (E pour écrire)"
                : "Aucun PNJ à portée — déplace-toi avec ZQSD / WASD / flèches");
        mapPanel.repaint();
    }

    private class MapPanel extends JPanel {
        MapPanel() {
            setPreferredSize(new Dimension(
                    engine.getWorld().width() * CELL,
                    engine.getWorld().height() * CELL));
            setBackground(Color.BLACK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            World w = engine.getWorld();
            for (int y = 0; y < w.height(); y++) {
                for (int x = 0; x < w.width(); x++) {
                    char t = w.tileAt(x, y);
                    g.setColor(colorFor(t));
                    g.fillRect(x * CELL, y * CELL, CELL, CELL);
                    g.setColor(new Color(0, 0, 0, 40));
                    g.drawRect(x * CELL, y * CELL, CELL - 1, CELL - 1);
                    if (t == World.TREE || t == World.WATER || t == World.HOUSE) {
                        g.setColor(Color.WHITE);
                        g.setFont(getFont().deriveFont(Font.BOLD, 18f));
                        String glyph = t == World.TREE ? "♣" : (t == World.WATER ? "≈" : "H");
                        g.drawString(glyph, x * CELL + 9, y * CELL + 21);
                    }
                }
            }
            Npc near = engine.nearestNpc();
            for (Npc n : engine.getNpcs()) {
                int px = n.getX() * CELL;
                int py = n.getY() * CELL;
                g.setColor(new Color(n.getColor()));
                g.fillOval(px + 3, py + 3, CELL - 6, CELL - 6);
                g.setColor(Color.WHITE);
                g.setFont(getFont().deriveFont(Font.BOLD, 16f));
                g.drawString(String.valueOf(n.getGlyph()), px + 10, py + 21);
                if (n == near) {
                    g.setColor(Color.YELLOW);
                    g.drawRect(px + 1, py + 1, CELL - 3, CELL - 3);
                    g.drawRect(px + 2, py + 2, CELL - 5, CELL - 5);
                }
            }
            int px = engine.getPlayer().getX() * CELL;
            int py = engine.getPlayer().getY() * CELL;
            g.setColor(new Color(0xFFD700));
            g.fillOval(px + 3, py + 3, CELL - 6, CELL - 6);
            g.setColor(Color.BLACK);
            g.setFont(getFont().deriveFont(Font.BOLD, 16f));
            g.drawString("@", px + 9, py + 21);
        }

        private Color colorFor(char t) {
            if (t == World.WATER) return new Color(70, 130, 200);
            if (t == World.TREE) return new Color(34, 100, 40);
            if (t == World.HOUSE) return new Color(150, 80, 40);
            if (t == World.PATH) return new Color(210, 190, 140);
            return new Color(120, 190, 100);
        }
    }
}
