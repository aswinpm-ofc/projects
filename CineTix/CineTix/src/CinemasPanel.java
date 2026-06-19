import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Lists every theater with its showtimes; clicking a time opens seat selection. */
public class CinemasPanel extends JPanel {
    private final AppState state;
    private final CineTixApp app;
    private final JPanel content;

    public CinemasPanel(AppState state, CineTixApp app) {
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

    public void refresh() {
        content.removeAll();

        if (state.selectedMovie != null) {
            content.add(buildMovieStrip());
            content.add(Box.createVerticalStrut(18));
        }

        JLabel title = UIStyle.label("\uD83C\uDFDB Cinemas in " + state.city, UIStyle.FONT_H2, UIStyle.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(title);
        JLabel sub = UIStyle.label("Tap a showtime to select your seats", UIStyle.FONT_SMALL, UIStyle.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(4, 0, 16, 0));
        content.add(sub);

        for (Theater t : AppState.THEATERS) {
            JPanel row = TheaterRow.full(t, (theater, time) -> {
                if (state.selectedMovie == null) {
                    // No movie chosen yet (came via "Cinemas" nav) -> default to first movie.
                    state.selectedMovie = AppState.MOVIES.get(0);
                    state.selectedFormat = state.selectedMovie.formats.get(0);
                }
                app.openSeats(theater, time);
            });
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(row);
            content.add(Box.createVerticalStrut(12));
        }

        content.revalidate();
        content.repaint();
    }

    private JPanel buildMovieStrip() {
        Movie m = state.selectedMovie;
        JPanel card = UIStyle.card();
        card.setLayout(new BorderLayout(14, 0));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        PosterPanel poster = new PosterPanel(m, new Dimension(50, 50), 8);
        card.add(poster, BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setOpaque(false);
        info.add(UIStyle.label(m.title, UIStyle.FONT_H3, UIStyle.TEXT));
        info.add(UIStyle.label(state.selectedFormat + " \u2022 " + m.language, UIStyle.FONT_SMALL, UIStyle.MUTED));
        card.add(info, BorderLayout.CENTER);

        JButton change = UIStyle.flatNavButton("Change");
        change.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER, 1, true), new EmptyBorder(4, 10, 4, 10)));
        change.addActionListener(e -> app.openMovie(m));
        card.add(change, BorderLayout.EAST);

        return card;
    }
}
