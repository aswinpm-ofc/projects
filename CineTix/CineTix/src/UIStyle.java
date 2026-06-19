import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Central place for the dark "cinema" theme colors, fonts and small UI helpers. */
public final class UIStyle {
    private UIStyle() {}

    public static final Color BG = new Color(13, 13, 20);
    public static final Color BG2 = new Color(22, 33, 62);
    public static final Color BG3 = new Color(30, 45, 78);
    public static final Color RED = new Color(229, 9, 20);
    public static final Color TEXT = new Color(240, 240, 240);
    public static final Color MUTED = new Color(150, 156, 176);
    public static final Color BORDER = new Color(42, 42, 62);
    public static final Color GOLD = new Color(245, 197, 24);
    public static final Color GREEN = new Color(74, 222, 128);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_H2 = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_H3 = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JPanel panel() {
        JPanel p = new JPanel();
        p.setBackground(BG);
        return p;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG2);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));
        return p;
    }

    /** A button with rounded corners and a custom fill/hover color, painted manually. */
    public static class RoundButton extends JButton {
        private Color fill;
        private final Color hoverFill;
        private final Color textColor;

        public RoundButton(String text, Color fill, Color hoverFill, Color textColor) {
            super(text);
            this.fill = fill;
            this.hoverFill = hoverFill;
            this.textColor = textColor;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(textColor);
            setFont(FONT_H3);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 22, 10, 22));
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (isEnabled()) repaint();
                }
                public void mouseExited(java.awt.event.MouseEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? new Color(70, 70, 80)
                    : (getModel().isRollover() ? hoverFill : fill);
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static RoundButton primaryButton(String text) {
        return new RoundButton(text, RED, new Color(255, 30, 40), Color.WHITE);
    }

    public static RoundButton outlineButton(String text) {
        RoundButton b = new RoundButton(text, new Color(0, 0, 0, 0), new Color(255, 255, 255, 20), TEXT);
        return b;
    }

    public static JButton flatNavButton(String text) {
        JButton b = new JButton(text);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(MUTED);
        b.setFont(FONT_BODY);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Small rounded chip/pill, togglable look (used for filters, format selectors). */
    public static class Pill extends JToggleButton {
        public Pill(String text) {
            super(text);
            setFont(FONT_SMALL);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(6, 14, 6, 14));
            setForeground(MUTED);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (isSelected()) {
                g2.setColor(RED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                setForeground(Color.WHITE);
            } else {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                setForeground(MUTED);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
