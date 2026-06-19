import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.List;
import java.util.stream.Collectors;

/** The landing screen: hero banner + horizontally scrolling movie rows + nearby cinemas. */
public class HomePanel extends JPanel {
    private final AppState state;
    private final CineTixApp app;
    private final JPanel content;

    public HomePanel(AppState state, CineTixApp app) {
        this.state = state;
        this.app = app;
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG);

        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(UIStyle.BG);
        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        content.removeAll();
        content.add(buildHero());
        content.add(sectionHeader("\uD83C\uDF7F Now Showing", () -> { app.showMovies(); }));
        content.add(buildRow(AppState.MOVIES.stream().filter(m -> !m.comingSoon).collect(Collectors.toList())));
        content.add(sectionHeader("\uD83D\uDD1C Coming Soon", () -> { app.showMovies(); }));
        content.add(buildRow(AppState.MOVIES.stream().filter(m -> m.comingSoon).collect(Collectors.toList())));
        content.add(sectionHeader("\uD83D\uDCCD Cinemas Near You in " + state.city, null));
        content.add(buildCinemasPreview());
        content.add(Box.createVerticalStrut(30));
        content.revalidate();
        content.repaint();
    }

    private JPanel buildHero() {
        JPanel hero = new JPanel();
        hero.setLayout(new BoxLayout(hero, BoxLayout.Y_AXIS));
        hero.setBackground(new Color(8, 5, 25));
        hero.setBorder(new EmptyBorder(40, 20, 36, 20));
        hero.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel emoji = UIStyle.label("\uD83C\uDFAD", new Font("SansSerif", Font.PLAIN, 52), UIStyle.TEXT);
        emoji.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel title = UIStyle.label("Your Cinema Experience", UIStyle.FONT_TITLE, UIStyle.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = UIStyle.label("Movies, Showtimes & Seat Booking in " + state.city,
                UIStyle.FONT_BODY, UIStyle.MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton showingBtn = UIStyle.primaryButton("\uD83C\uDFAC Now Showing");
        showingBtn.addActionListener(e -> app.showMovies());
        JButton cinemasBtn = UIStyle.outlineButton("\uD83C\uDFDB Cinemas Near You");
        cinemasBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.RED, 2, true), new EmptyBorder(8, 20, 8, 20)));
        cinemasBtn.addActionListener(e -> { state.selectedMovie = null; app.showCinemas(); });
        btnRow.add(showingBtn);
        btnRow.add(cinemasBtn);

        hero.add(emoji);
        hero.add(Box.createVerticalStrut(10));
        hero.add(title);
        hero.add(Box.createVerticalStrut(4));
        hero.add(sub);
        hero.add(Box.createVerticalStrut(20));
        hero.add(btnRow);
        return hero;
    }

    private JPanel sectionHeader(String text, Runnable onSeeAll) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(UIStyle.BG);
        p.setBorder(new EmptyBorder(22, 24, 12, 24));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        p.add(UIStyle.label(text, UIStyle.FONT_H2, UIStyle.TEXT), BorderLayout.WEST);
        if (onSeeAll != null) {
            JButton see = UIStyle.flatNavButton("See All \u203A");
            see.setForeground(UIStyle.RED);
            see.addActionListener(e -> onSeeAll.run());
            p.add(see, BorderLayout.EAST);
        }
        return p;
    }

    private JScrollPane buildRow(List<Movie> movies) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setBackground(UIStyle.BG);
        row.setBorder(new EmptyBorder(0, 24, 0, 24));
        for (Movie m : movies) {
            row.add(new MovieCard(m, app::openMovie));
            row.add(Box.createHorizontalStrut(14));
        }
        JScrollPane scroll = new JScrollPane(row, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setBorder(null);
        scroll.setPreferredSize(new Dimension(100, 295));
        scroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 295));
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        scroll.getViewport().setBackground(UIStyle.BG);
        return scroll;
    }

    private JPanel buildCinemasPreview() {
        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setBackground(UIStyle.BG);
        wrap.setBorder(new EmptyBorder(0, 24, 0, 24));
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);

        for (Theater t : AppState.THEATERS.subList(0, 3)) {
            wrap.add(TheaterRow.preview(t, () -> { state.selectedMovie = null; app.showCinemas(); }));
            wrap.add(Box.createVerticalStrut(10));
        }
        return wrap;
    }
}
