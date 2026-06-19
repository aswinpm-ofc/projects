import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * CineTix — a desktop clone of a movie-ticket-booking app (BookMyShow-style),
 * built entirely with Java Swing. Screens are switched with a CardLayout:
 *   Home -> Movies -> Movie Detail -> Cinemas -> Seat Selection -> Confirmation
 */
public class CineTixApp extends JFrame {

    public static final String HOME = "HOME";
    public static final String MOVIES = "MOVIES";
    public static final String DETAIL = "DETAIL";
    public static final String CINEMAS = "CINEMAS";
    public static final String SEATS = "SEATS";
    public static final String CONFIRM = "CONFIRM";

    private final AppState state = new AppState();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel();

    private HomePanel homePanel;
    private MoviesPanel moviesPanel;
    private MovieDetailPanel detailPanel;
    private CinemasPanel cinemasPanel;
    private SeatSelectionPanel seatPanel;
    private ConfirmationPanel confirmPanel;

    private JLabel cityLabel;
    private JTextField searchField;

    public CineTixApp() {
        super("CineTix \u2014 Movie Ticket Booking");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(UIStyle.BG);
        setLayout(new BorderLayout());

        add(buildNavBar(), BorderLayout.NORTH);
        add(buildCardArea(), BorderLayout.CENTER);

        setMinimumSize(new Dimension(1080, 740));
        pack();
        setLocationRelativeTo(null);
        showHome();
    }

    // ---------------- Nav bar ----------------

    private JPanel buildNavBar() {
        JPanel nav = new JPanel(new BorderLayout(12, 0));
        nav.setBackground(new Color(8, 8, 15));
        nav.setBorder(new EmptyBorder(10, 18, 10, 18));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("\uD83C\uDFAC CineTix");
        logo.setFont(new Font("SansSerif", Font.BOLD, 20));
        logo.setForeground(UIStyle.RED);
        logo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { showHome(); }
        });
        left.add(logo);

        JButton cityBtn = UIStyle.outlineButton("\uD83D\uDCCD " + state.city + " \u25BE");
        cityBtn.setBorder(new EmptyBorder(5, 12, 5, 12));
        cityLabel = new JLabel();
        cityBtn.addActionListener(e -> {
            String chosen = CityPickerDialog.pick(this, state.city);
            if (chosen != null) {
                state.city = chosen;
                cityBtn.setText("\uD83D\uDCCD " + state.city + " \u25BE");
                refreshAll();
            }
        });
        left.add(cityBtn);
        nav.add(left, BorderLayout.WEST);

        searchField = new JTextField();
        searchField.setBackground(UIStyle.BG2);
        searchField.setForeground(UIStyle.TEXT);
        searchField.setCaretColor(UIStyle.TEXT);
        searchField.setBorder(new EmptyBorder(7, 12, 7, 12));
        searchField.addActionListener(e -> {
            moviesPanel.applySearch(searchField.getText());
            showMovies();
        });
        nav.add(searchField, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        JButton moviesBtn = UIStyle.flatNavButton("Movies");
        moviesBtn.addActionListener(e -> showMovies());
        JButton cinemasBtn = UIStyle.flatNavButton("Cinemas");
        cinemasBtn.addActionListener(e -> { state.selectedMovie = null; showCinemas(); });
        right.add(moviesBtn);
        right.add(cinemasBtn);
        nav.add(right, BorderLayout.EAST);

        return nav;
    }

    private JScrollPane buildCardArea() {
        cards.setLayout(cardLayout);
        cards.setBackground(UIStyle.BG);

        homePanel = new HomePanel(state, this);
        moviesPanel = new MoviesPanel(state, this);
        detailPanel = new MovieDetailPanel(state, this);
        cinemasPanel = new CinemasPanel(state, this);
        seatPanel = new SeatSelectionPanel(state, this);
        confirmPanel = new ConfirmationPanel(state, this);

        cards.add(wrapScroll(homePanel), HOME);
        cards.add(wrapScroll(moviesPanel), MOVIES);
        cards.add(wrapScroll(detailPanel), DETAIL);
        cards.add(wrapScroll(cinemasPanel), CINEMAS);
        cards.add(wrapScroll(seatPanel), SEATS);
        cards.add(wrapScroll(confirmPanel), CONFIRM);

        JScrollPane outer = new JScrollPane(cards);
        outer.setBorder(null);
        outer.getVerticalScrollBar().setUnitIncrement(16);
        return outer;
    }

    private JComponent wrapScroll(JPanel p) {
        return p; // each panel manages its own scroll region if needed
    }

    // ---------------- Navigation methods ----------------

    public void showHome() {
        homePanel.refresh();
        cardLayout.show(cards, HOME);
        scrollToTop();
    }

    public void showMovies() {
        moviesPanel.refresh();
        cardLayout.show(cards, MOVIES);
        scrollToTop();
    }

    public void openMovie(Movie m) {
        state.selectedMovie = m;
        state.selectedFormat = m.formats.get(0);
        detailPanel.refresh();
        cardLayout.show(cards, DETAIL);
        scrollToTop();
    }

    public void showCinemas() {
        cinemasPanel.refresh();
        cardLayout.show(cards, CINEMAS);
        scrollToTop();
    }

    public void openSeats(Theater t, String showtime) {
        state.selectedTheater = t;
        state.selectedShowtime = showtime;
        state.resetSeatSelection();
        seatPanel.refresh();
        cardLayout.show(cards, SEATS);
        scrollToTop();
    }

    public void showConfirmation(Booking b) {
        state.lastBooking = b;
        confirmPanel.refresh();
        cardLayout.show(cards, CONFIRM);
        scrollToTop();
    }

    private void scrollToTop() {
        SwingUtilities.invokeLater(() -> cards.scrollRectToVisible(new Rectangle(0, 0, 1, 1)));
    }

    private void refreshAll() {
        homePanel.refresh();
        moviesPanel.refresh();
    }

    public AppState state() {
        return state;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new CineTixApp().setVisible(true);
        });
    }
}
