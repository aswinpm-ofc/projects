import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

/** Browsable/filterable grid of all movies (Now Showing / Coming Soon, by language). */
public class MoviesPanel extends JPanel {
    private final AppState state;
    private final CineTixApp app;
    private final JPanel content;

    private String statusFilter = "all"; // all | now | coming
    private String langFilter = "All";
    private String searchText = "";

    private final UIStyle.Pill allPill = new UIStyle.Pill("All");
    private final UIStyle.Pill nowPill = new UIStyle.Pill("Now Showing");
    private final UIStyle.Pill comingPill = new UIStyle.Pill("Coming Soon");

    public MoviesPanel(AppState state, CineTixApp app) {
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

    public void applySearch(String text) {
        this.searchText = text == null ? "" : text.trim();
    }

    public void refresh() {
        content.removeAll();

        JLabel title = UIStyle.label("Movies in " + state.city, UIStyle.FONT_TITLE, UIStyle.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        content.add(Box.createVerticalStrut(14));

        content.add(buildFilterBar());
        content.add(Box.createVerticalStrut(18));

        List<Movie> filtered = filteredMovies();
        if (filtered.isEmpty()) {
            JLabel empty = UIStyle.label("\uD83D\uDE15 No movies found", UIStyle.FONT_H2, UIStyle.MUTED);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            empty.setBorder(new EmptyBorder(40, 0, 0, 0));
            content.add(empty);
        } else {
            content.add(buildGrid(filtered));
        }

        content.revalidate();
        content.repaint();
    }

    private List<Movie> filteredMovies() {
        return AppState.MOVIES.stream()
                .filter(m -> statusFilter.equals("all")
                        || (statusFilter.equals("now") && !m.comingSoon)
                        || (statusFilter.equals("coming") && m.comingSoon))
                .filter(m -> langFilter.equals("All") || m.language.equals(langFilter))
                .filter(m -> searchText.isEmpty()
                        || m.title.toLowerCase().contains(searchText.toLowerCase())
                        || m.genres.stream().anyMatch(g -> g.toLowerCase().contains(searchText.toLowerCase())))
                .collect(Collectors.toList());
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(allPill); statusGroup.add(nowPill); statusGroup.add(comingPill);
        allPill.setSelected(statusFilter.equals("all"));
        nowPill.setSelected(statusFilter.equals("now"));
        comingPill.setSelected(statusFilter.equals("coming"));
        allPill.addActionListener(e -> { statusFilter = "all"; refresh(); });
        nowPill.addActionListener(e -> { statusFilter = "now"; refresh(); });
        comingPill.addActionListener(e -> { statusFilter = "coming"; refresh(); });
        bar.add(allPill); bar.add(nowPill); bar.add(comingPill);

        bar.add(Box.createHorizontalStrut(10));

        Set<String> langs = new TreeSet<>();
        langs.add("All");
        AppState.MOVIES.forEach(m -> langs.add(m.language));
        ButtonGroup langGroup = new ButtonGroup();
        for (String lang : langs) {
            UIStyle.Pill p = new UIStyle.Pill(lang);
            p.setSelected(lang.equals(langFilter));
            p.addActionListener(e -> { langFilter = lang; refresh(); });
            langGroup.add(p);
            bar.add(p);
        }
        return bar;
    }

    private JPanel buildGrid(List<Movie> movies) {
        JPanel grid = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 14));
        grid.setOpaque(false);
        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (Movie m : movies) {
            grid.add(new MovieCard(m, app::openMovie));
        }
        return grid;
    }
}
