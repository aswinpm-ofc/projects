import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Renders a theater as a card. Two flavors: a clickable summary "preview" row for the
 *  Home screen, and a full row with showtime buttons for the Cinemas screen. */
public class TheaterRow {

    public interface OnTime {
        void pick(Theater t, String time);
    }

    /** Compact clickable summary card (used on the Home screen). */
    public static JPanel preview(Theater t, Runnable onClick) {
        JPanel card = UIStyle.card();
        card.setLayout(new BorderLayout());
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        JLabel name = UIStyle.label("\uD83C\uDFDB " + t.name, UIStyle.FONT_H3, UIStyle.TEXT);
        JLabel meta = UIStyle.label("\uD83D\uDCCD " + t.area + "  \u2022  " + t.distance + "  \u2022  \u2B50 " + t.rating,
                UIStyle.FONT_SMALL, UIStyle.MUTED);
        left.add(name);
        left.add(Box.createVerticalStrut(4));
        left.add(meta);
        card.add(left, BorderLayout.WEST);

        JLabel chevron = UIStyle.label("\u203A", new Font("SansSerif", Font.BOLD, 22), UIStyle.RED);
        card.add(chevron, BorderLayout.EAST);

        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { onClick.run(); }
            public void mouseEntered(MouseEvent e) { card.setBackground(UIStyle.BG3); left.setOpaque(true); left.setBackground(UIStyle.BG3); }
            public void mouseExited(MouseEvent e) { card.setBackground(UIStyle.BG2); left.setOpaque(false); }
        });
        return card;
    }

    /** Full card with amenities + a row of clickable showtime buttons (used on Cinemas screen). */
    public static JPanel full(Theater t, OnTime onTime) {
        JPanel card = UIStyle.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        left.add(UIStyle.label("\uD83C\uDFDB " + t.name, UIStyle.FONT_H3, UIStyle.TEXT));
        left.add(Box.createVerticalStrut(3));
        left.add(UIStyle.label("\uD83D\uDCCD " + t.area + "  \u2022  " + t.distance + "  \u2022  \u2B50 " + t.rating,
                UIStyle.FONT_SMALL, UIStyle.MUTED));
        headerRow.add(left, BorderLayout.WEST);

        JPanel amenities = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        amenities.setOpaque(false);
        for (String a : t.amenities) {
            JLabel chip = UIStyle.label(a, UIStyle.FONT_SMALL, new Color(122, 144, 187));
            chip.setOpaque(true);
            chip.setBackground(new Color(15, 52, 96));
            chip.setBorder(new EmptyBorder(2, 6, 2, 6));
            amenities.add(chip);
        }
        headerRow.add(amenities, BorderLayout.EAST);

        card.add(headerRow);
        card.add(Box.createVerticalStrut(10));

        JPanel times = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        times.setOpaque(false);
        for (String time : t.showtimes) {
            JButton tb = new JButton(time);
            tb.setForeground(UIStyle.RED);
            tb.setBackground(UIStyle.BG2);
            tb.setFont(UIStyle.FONT_H3);
            tb.setFocusPainted(false);
            tb.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UIStyle.RED, 1, true), new EmptyBorder(6, 12, 6, 12)));
            tb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            tb.addActionListener(e -> onTime.pick(t, time));
            tb.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { tb.setBackground(UIStyle.RED); tb.setForeground(Color.WHITE); }
                public void mouseExited(MouseEvent e) { tb.setBackground(UIStyle.BG2); tb.setForeground(UIStyle.RED); }
            });
            times.add(tb);
        }
        card.add(times);
        return card;
    }
}
