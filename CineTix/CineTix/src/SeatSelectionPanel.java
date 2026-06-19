import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.*;
import java.util.List;

/** Seat-map screen: pick seats for the chosen movie/theater/showtime, then confirm payment. */
public class SeatSelectionPanel extends JPanel {
    private final AppState state;
    private final CineTixApp app;
    private final JPanel content;

    private static final char[] ROWS = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'};
    private static final int COLS = 10;

    private JLabel totalLabel;
    private JLabel selectionLabel;
    private JButton payButton;
    private final Map<String, SeatButton> seatButtons = new HashMap<>();

    public SeatSelectionPanel(AppState state, CineTixApp app) {
        this.state = state;
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG);

        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIStyle.BG);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));
        add(content, BorderLayout.CENTER);
    }

    private double priceForRow(char row) {
        if (row == 'A' || row == 'B') return 350;
        if (row == 'G' || row == 'H') return 150;
        return 250;
    }

    private String tierForRow(char row) {
        if (row == 'A' || row == 'B') return "Premium";
        if (row == 'G' || row == 'H') return "Economy";
        return "Standard";
    }

    private Color tierColor(String tier) {
        switch (tier) {
            case "Premium": return new Color(124, 58, 237);
            case "Economy": return new Color(3, 105, 161);
            default: return new Color(21, 128, 61);
        }
    }

    public void refresh() {
        content.removeAll();
        seatButtons.clear();
        if (state.selectedTheater == null || state.selectedMovie == null) return;

        content.add(buildInfoBar());
        content.add(Box.createVerticalStrut(20));
        content.add(buildScreen());
        content.add(Box.createVerticalStrut(16));
        content.add(buildLegend());
        content.add(Box.createVerticalStrut(10));
        content.add(buildSeatGrid());
        content.add(Box.createVerticalStrut(20));
        content.add(buildPayBar());

        content.revalidate();
        content.repaint();
        updateTotals();
    }

    private JPanel buildInfoBar() {
        JPanel bar = UIStyle.card();
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, 28, 4));
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        bar.add(infoField("MOVIE", state.selectedMovie.title));
        bar.add(infoField("CINEMA", state.selectedTheater.name));
        bar.add(infoField("SHOWTIME", state.selectedShowtime));
        bar.add(infoField("FORMAT", state.selectedFormat));

        JButton change = UIStyle.flatNavButton("\u2190 Change Time");
        change.addActionListener(e -> app.showCinemas());
        bar.add(change);
        return bar;
    }

    private JPanel infoField(String label, String value) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.add(UIStyle.label(label, UIStyle.FONT_SMALL, UIStyle.MUTED));
        p.add(UIStyle.label(value, UIStyle.FONT_H3, UIStyle.TEXT));
        return p;
    }

    private JPanel buildScreen() {
        JPanel wrap = new JPanel();
        wrap.setOpaque(false);
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel curve = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, new Color(216, 216, 240), 0, h, new Color(112, 128, 160));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 60, 60);
                g2.dispose();
            }
        };
        curve.setPreferredSize(new Dimension(520, 10));
        curve.setMaximumSize(new Dimension(520, 10));
        curve.setOpaque(false);
        curve.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel screenLabel = UIStyle.label("S  C  R  E  E  N", UIStyle.FONT_SMALL, new Color(90, 90, 120));
        screenLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        wrap.add(curve);
        wrap.add(Box.createVerticalStrut(6));
        wrap.add(screenLabel);
        return wrap;
    }

    private JPanel buildLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 4));
        legend.setOpaque(false);
        legend.setAlignmentX(Component.CENTER_ALIGNMENT);
        legend.add(legendItem(tierColor("Premium"), "Premium $350"));
        legend.add(legendItem(tierColor("Standard"), "Standard $250"));
        legend.add(legendItem(tierColor("Economy"), "Economy $150"));
        legend.add(legendItem(UIStyle.GOLD, "Selected"));
        legend.add(legendItem(new Color(60, 65, 75), "Booked"));
        return legend;
    }

    private JPanel legendItem(Color c, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        JPanel sw = new JPanel();
        sw.setBackground(c);
        sw.setPreferredSize(new Dimension(13, 13));
        p.add(sw);
        p.add(UIStyle.label(text, UIStyle.FONT_SMALL, UIStyle.MUTED));
        return p;
    }

    private JPanel buildSeatGrid() {
        JPanel grid = new JPanel();
        grid.setLayout(new BoxLayout(grid, BoxLayout.Y_AXIS));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.CENTER_ALIGNMENT);

        Set<String> booked = state.bookedForCurrentShow();

        for (char row : ROWS) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 3));
            rowPanel.setOpaque(false);
            rowPanel.add(rowLabel(row));

            for (int col = 1; col <= COLS; col++) {
                SeatButton seat = new SeatButton(row, col, priceForRow(row), tierColor(tierForRow(row)));
                if (booked.contains(seat.seatId())) {
                    seat.setStatus(SeatStatus.BOOKED);
                } else if (state.selectedSeats.contains(seat.seatId())) {
                    seat.setStatus(SeatStatus.SELECTED);
                }
                seat.addActionListener(e -> toggleSeat(seat));
                seatButtons.put(seat.seatId(), seat);
                rowPanel.add(seat);
                if (col == COLS / 2) rowPanel.add(Box.createHorizontalStrut(14));
            }
            rowPanel.add(rowLabel(row));
            grid.add(rowPanel);
        }
        return grid;
    }

    private JLabel rowLabel(char row) {
        JLabel l = UIStyle.label(String.valueOf(row), UIStyle.FONT_SMALL, UIStyle.MUTED);
        l.setPreferredSize(new Dimension(18, 20));
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private void toggleSeat(SeatButton seat) {
        if (seat.status == SeatStatus.BOOKED) return;
        if (seat.status == SeatStatus.SELECTED) {
            seat.setStatus(SeatStatus.AVAILABLE);
            state.selectedSeats.remove(seat.seatId());
        } else {
            seat.setStatus(SeatStatus.SELECTED);
            state.selectedSeats.add(seat.seatId());
        }
        updateTotals();
    }

    private JPanel buildPayBar() {
        JPanel bar = UIStyle.card();
        bar.setLayout(new BorderLayout());
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setOpaque(false);
        selectionLabel = UIStyle.label("No seats selected", UIStyle.FONT_BODY, UIStyle.MUTED);
        totalLabel = UIStyle.label("$0", new Font("SansSerif", Font.BOLD, 22), UIStyle.GREEN);
        left.add(selectionLabel);
        left.add(totalLabel);
        bar.add(left, BorderLayout.WEST);

        payButton = UIStyle.primaryButton("Pay $0 \u2192");
        payButton.setEnabled(false);
        payButton.addActionListener(e -> confirmBooking());
        bar.add(payButton, BorderLayout.EAST);
        return bar;
    }

    private void updateTotals() {
        List<String> sorted = new ArrayList<>(state.selectedSeats);
        Collections.sort(sorted);
        double total = sorted.stream().mapToDouble(id -> priceForRow(id.charAt(0))).sum();

        if (sorted.isEmpty()) {
            selectionLabel.setText("No seats selected");
        } else {
            selectionLabel.setText(sorted.size() + " seat(s): " + String.join(", ", sorted));
        }
        totalLabel.setText("$" + (int) total);
        payButton.setText("Pay $" + (int) total + " \u2192");
        payButton.setEnabled(!sorted.isEmpty());
    }

    private void confirmBooking() {
        if (state.selectedSeats.isEmpty()) return;

        Set<String> bookedSet = state.bookedSeats.computeIfAbsent(state.bookingKey(), k -> new HashSet<>());
        List<String> sorted = new ArrayList<>(state.selectedSeats);
        Collections.sort(sorted);
        double total = sorted.stream().mapToDouble(id -> priceForRow(id.charAt(0))).sum();
        bookedSet.addAll(sorted);

        String bookingId = "CTX" + String.format("%06d", new java.util.Random().nextInt(1000000));
        String dateLabel = new java.text.SimpleDateFormat("EEEE, d MMMM yyyy").format(new java.util.Date());

        Booking booking = new Booking(bookingId, state.selectedMovie, state.selectedTheater,
                state.selectedShowtime, state.selectedFormat, sorted, total, dateLabel);

        state.resetSeatSelection();
        app.showConfirmation(booking);
    }
}
