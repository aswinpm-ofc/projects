import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Shows full info for a single movie, lets the user pick a format and book tickets. */
public class MovieDetailPanel extends JPanel {
    private final AppState state;
    private final CineTixApp app;
    private final JPanel content;

    public MovieDetailPanel(AppState state, CineTixApp app) {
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
        Movie m = state.selectedMovie;
        if (m == null) return;

        content.add(buildHeader(m));
        content.add(buildBody(m));
        content.revalidate();
        content.repaint();
    }

    private JPanel buildHeader(Movie m) {
        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(m.posterColor.darker());
        header.setBorder(new EmptyBorder(36, 28, 32, 28));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JButton back = UIStyle.flatNavButton("\u2190 Back");
        back.setForeground(Color.WHITE);
        back.addActionListener(e -> app.showMovies());

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        PosterPanel poster = new PosterPanel(m, new Dimension(160, 220), 12);
        left.add(poster, BorderLayout.NORTH);

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);

        JPanel tagRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        tagRow.setOpaque(false);
        for (String g : m.genres) {
            tagRow.add(tag(g));
        }
        tagRow.add(tag(m.certificate));
        right.add(tagRow);

        right.add(Box.createVerticalStrut(8));
        JLabel title = UIStyle.label(m.title, new Font("SansSerif", Font.BOLD, 26), Color.WHITE);
        right.add(title);
        right.add(Box.createVerticalStrut(6));
        right.add(UIStyle.label("\u23F1 " + m.duration + "    \uD83C\uDF10 " + m.language, UIStyle.FONT_BODY,
                new Color(210, 210, 220)));
        right.add(Box.createVerticalStrut(8));
        right.add(UIStyle.label("\u2605 " + m.rating + "   " + m.votes + " ratings", UIStyle.FONT_H3, UIStyle.GOLD));
        right.add(Box.createVerticalStrut(12));

        JTextArea desc = new JTextArea(m.description);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setForeground(new Color(220, 220, 220));
        desc.setFont(UIStyle.FONT_BODY);
        desc.setMaximumSize(new Dimension(560, 80));
        right.add(desc);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(back, BorderLayout.WEST);

        JPanel wrap = new JPanel();
        wrap.setLayout(new BoxLayout(wrap, BoxLayout.Y_AXIS));
        wrap.setOpaque(false);
        wrap.add(topRow);
        wrap.add(Box.createVerticalStrut(10));

        JPanel bodyRow = new JPanel(new BorderLayout(24, 0));
        bodyRow.setOpaque(false);
        bodyRow.add(left, BorderLayout.WEST);
        bodyRow.add(right, BorderLayout.CENTER);
        wrap.add(bodyRow);

        header.removeAll();
        header.setLayout(new BorderLayout());
        header.add(wrap, BorderLayout.CENTER);
        return header;
    }

    private JLabel tag(String text) {
        JLabel l = UIStyle.label(text, UIStyle.FONT_SMALL, new Color(230, 230, 230));
        l.setOpaque(true);
        l.setBackground(new Color(255, 255, 255, 30));
        l.setBorder(new EmptyBorder(2, 8, 2, 8));
        return l;
    }

    private JPanel buildBody(Movie m) {
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UIStyle.BG);
        body.setBorder(new EmptyBorder(24, 24, 24, 24));
        body.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel castCard = UIStyle.card();
        castCard.setLayout(new BoxLayout(castCard, BoxLayout.Y_AXIS));
        castCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        castCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        castCard.add(UIStyle.label("CAST & CREW", UIStyle.FONT_SMALL, UIStyle.MUTED));
        castCard.add(Box.createVerticalStrut(8));
        castCard.add(UIStyle.label("Director: " + m.director, UIStyle.FONT_BODY, new Color(200, 200, 200)));
        castCard.add(Box.createVerticalStrut(4));
        castCard.add(UIStyle.label("Starring: " + String.join(", ", m.cast), UIStyle.FONT_BODY, new Color(200, 200, 200)));
        body.add(castCard);
        body.add(Box.createVerticalStrut(16));

        if (m.comingSoon) {
            JPanel soon = UIStyle.card();
            soon.setLayout(new BoxLayout(soon, BoxLayout.Y_AXIS));
            JLabel icon = UIStyle.label("\uD83D\uDD1C", new Font("SansSerif", Font.PLAIN, 32), UIStyle.MUTED);
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel txt = UIStyle.label("Coming Soon \u2014 tickets not yet available", UIStyle.FONT_BODY, UIStyle.MUTED);
            txt.setAlignmentX(Component.CENTER_ALIGNMENT);
            soon.add(icon);
            soon.add(Box.createVerticalStrut(8));
            soon.add(txt);
            body.add(soon);
            return body;
        }

        JPanel bookCard = UIStyle.card();
        bookCard.setLayout(new BoxLayout(bookCard, BoxLayout.Y_AXIS));
        bookCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookCard.add(UIStyle.label("SELECT FORMAT", UIStyle.FONT_SMALL, UIStyle.MUTED));
        bookCard.add(Box.createVerticalStrut(10));

        JPanel formatRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        formatRow.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (String f : m.formats) {
            UIStyle.Pill p = new UIStyle.Pill(f);
            p.setSelected(f.equals(state.selectedFormat));
            p.addActionListener(e -> state.selectedFormat = f);
            group.add(p);
            formatRow.add(p);
        }
        bookCard.add(formatRow);
        bookCard.add(Box.createVerticalStrut(16));

        JButton bookBtn = UIStyle.primaryButton("\uD83C\uDF9F Book Tickets");
        bookBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        bookBtn.addActionListener(e -> app.showCinemas());
        bookCard.add(bookBtn);

        body.add(bookCard);
        return body;
    }
}
