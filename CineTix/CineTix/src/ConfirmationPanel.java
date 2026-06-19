import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Shows a "ticket receipt" after a successful booking. */
public class ConfirmationPanel extends JPanel {
    private final AppState state;
    private final CineTixApp app;
    private final JPanel content;

    public ConfirmationPanel(AppState state, CineTixApp app) {
        this.state = state;
        this.app = app;
        setLayout(new GridBagLayout());
        setBackground(UIStyle.BG);

        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIStyle.BG);
        content.setBorder(new EmptyBorder(30, 24, 30, 24));
        content.setMaximumSize(new Dimension(460, 700));
        content.setPreferredSize(new Dimension(460, 640));
        add(content);
    }

    public void refresh() {
        content.removeAll();
        Booking b = state.lastBooking;
        if (b == null) return;

        JLabel icon = UIStyle.label("\uD83C\uDF89", new Font("SansSerif", Font.PLAIN, 56), UIStyle.TEXT);
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = UIStyle.label("Booking Confirmed!", new Font("SansSerif", Font.BOLD, 22), UIStyle.GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = UIStyle.label("Your tickets are ready", UIStyle.FONT_BODY, UIStyle.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(icon);
        content.add(Box.createVerticalStrut(8));
        content.add(title);
        content.add(Box.createVerticalStrut(4));
        content.add(sub);
        content.add(Box.createVerticalStrut(24));

        content.add(buildTicketCard(b));
        content.add(Box.createVerticalStrut(24));

        JButton home = UIStyle.primaryButton("\uD83C\uDFE0 Back to Home");
        home.setAlignmentX(Component.CENTER_ALIGNMENT);
        home.addActionListener(e -> {
            state.lastBooking = null;
            state.selectedMovie = null;
            state.selectedTheater = null;
            app.showHome();
        });
        content.add(home);

        content.revalidate();
        content.repaint();
    }

    private JPanel buildTicketCard(Booking b) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(UIStyle.BG2);
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(420, 500));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(b.movie.posterColor.darker());
        header.setBorder(new EmptyBorder(16, 18, 16, 18));
        PosterPanel poster = new PosterPanel(b.movie, new Dimension(48, 48), 8);
        header.add(poster, BorderLayout.WEST);
        JPanel hInfo = new JPanel();
        hInfo.setLayout(new BoxLayout(hInfo, BoxLayout.Y_AXIS));
        hInfo.setOpaque(false);
        hInfo.add(UIStyle.label(b.movie.title, UIStyle.FONT_H3, Color.WHITE));
        hInfo.add(UIStyle.label(b.format + " \u2022 " + b.movie.language, UIStyle.FONT_SMALL, new Color(210, 210, 220)));
        header.add(hInfo, BorderLayout.CENTER);
        card.add(header);

        JPanel rows = new JPanel();
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
        rows.setBackground(UIStyle.BG2);
        rows.setBorder(new EmptyBorder(6, 20, 6, 20));

        rows.add(ticketRow("Booking ID", b.bookingId, false));
        rows.add(ticketRow("Cinema", b.theater.name, false));
        rows.add(ticketRow("Location", b.theater.area, false));
        rows.add(ticketRow("Date", b.dateLabel, false));
        rows.add(ticketRow("Showtime", b.showtime, false));
        rows.add(ticketRow("Seats", String.join(", ", b.seats), false));
        rows.add(ticketRow("Amount Paid", "$" + (int) b.total, true));
        card.add(rows);

        JPanel barcode = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(60, 60, 70));
                int x = 20;
                java.util.Random r = new java.util.Random(b.bookingId.hashCode());
                for (int i = 0; i < 50; i++) {
                    int w = 1 + r.nextInt(3);
                    int h = 30 + r.nextInt(10);
                    g2.fillRect(x, 8, w, h);
                    x += w + 2;
                }
                g2.dispose();
            }
        };
        barcode.setOpaque(false);
        barcode.setPreferredSize(new Dimension(380, 46));
        barcode.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, new Color(40, 40, 56)));
        JLabel codeText = UIStyle.label(b.bookingId, UIStyle.FONT_SMALL, new Color(80, 80, 95));
        codeText.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel barcodeWrap = new JPanel();
        barcodeWrap.setLayout(new BoxLayout(barcodeWrap, BoxLayout.Y_AXIS));
        barcodeWrap.setBackground(UIStyle.BG2);
        barcodeWrap.setBorder(new EmptyBorder(8, 0, 16, 0));
        barcode.setAlignmentX(Component.CENTER_ALIGNMENT);
        codeText.setAlignmentX(Component.CENTER_ALIGNMENT);
        barcodeWrap.add(barcode);
        barcodeWrap.add(codeText);
        card.add(barcodeWrap);

        return card;
    }

    private JPanel ticketRow(String label, String value, boolean highlight) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 30, 44)),
                new EmptyBorder(9, 0, 9, 0)));
        row.add(UIStyle.label(label, UIStyle.FONT_SMALL, UIStyle.MUTED), BorderLayout.WEST);
        JLabel val = UIStyle.label(value, UIStyle.FONT_BODY, highlight ? UIStyle.GREEN : UIStyle.TEXT);
        if (highlight) val.setFont(new Font("SansSerif", Font.BOLD, 15));
        row.add(val, BorderLayout.EAST);
        return row;
    }
}
