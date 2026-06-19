import java.awt.*;
import javax.swing.*;

/** Paints a stylized "poster" using a gradient + the movie's initial, so we don't depend
 *  on emoji font support being present on every platform. */
public class PosterPanel extends JPanel {
    private final Movie movie;
    private final int arc;

    public PosterPanel(Movie movie, Dimension size, int arc) {
        this.movie = movie;
        this.arc = arc;
        setPreferredSize(size);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();

        Color base = movie.posterColor;
        Color light = base.brighter().brighter();
        GradientPaint gp = new GradientPaint(0, 0, light, w, h, base.darker());
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w, h, arc, arc);

        // Monogram
        String letter = movie.title.substring(0, 1).toUpperCase();
        g2.setColor(new Color(255, 255, 255, 60));
        g2.setFont(new Font("SansSerif", Font.BOLD, h / 2));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (w - fm.stringWidth(letter)) / 2;
        int ty = h / 2 + fm.getAscent() / 2 - 6;
        g2.drawString(letter, tx, ty);

        // Certificate badge
        g2.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2.setColor(new Color(0, 0, 0, 140));
        FontMetrics bf = g2.getFontMetrics();
        int bw = bf.stringWidth(movie.certificate) + 10;
        g2.fillRoundRect(w - bw - 8, 8, bw, 18, 6, 6);
        g2.setColor(Color.WHITE);
        g2.drawString(movie.certificate, w - bw - 3, 21);

        if (movie.comingSoon) {
            g2.setColor(UIStyle.RED);
            g2.fillRoundRect(8, h - 26, 56, 18, 6, 6);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 9));
            g2.drawString("SOON", 16, h - 13);
        }

        g2.dispose();
    }
}
