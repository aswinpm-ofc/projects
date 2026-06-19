import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** A clickable card showing a movie poster, title, genres and rating. */
public class MovieCard extends JPanel {

    public interface OnClick {
        void open(Movie movie);
    }

    public MovieCard(Movie movie, OnClick onClick) {
        setLayout(new BorderLayout());
        setBackground(UIStyle.BG2);
        setBorder(new EmptyBorder(0, 0, 10, 0));
        setPreferredSize(new Dimension(160, 280));
        setMaximumSize(new Dimension(160, 280));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        PosterPanel poster = new PosterPanel(movie, new Dimension(160, 210), 10);
        add(poster, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(UIStyle.BG2);
        info.setBorder(new EmptyBorder(8, 6, 8, 6));

        JLabel title = new JLabel(movie.title);
        title.setFont(UIStyle.FONT_H3);
        title.setForeground(UIStyle.TEXT);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(title);

        JLabel genre = new JLabel(movie.genreLine());
        genre.setFont(UIStyle.FONT_SMALL);
        genre.setForeground(UIStyle.MUTED);
        genre.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(Box.createVerticalStrut(3));
        info.add(genre);

        JLabel rating = new JLabel("\u2605 " + movie.rating + "   " + movie.votes + " votes");
        rating.setFont(UIStyle.FONT_SMALL);
        rating.setForeground(UIStyle.GOLD);
        rating.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(Box.createVerticalStrut(4));
        info.add(rating);

        add(info, BorderLayout.CENTER);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.open(movie);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(UIStyle.BG3);
                info.setBackground(UIStyle.BG3);
                genre.setForeground(UIStyle.MUTED);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setBackground(UIStyle.BG2);
                info.setBackground(UIStyle.BG2);
            }
        });
    }
}
