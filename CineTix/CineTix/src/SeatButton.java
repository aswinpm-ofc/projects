import java.awt.*;
import javax.swing.*;

enum SeatStatus { AVAILABLE, SELECTED, BOOKED }

/** A small square button representing one seat; color reflects tier/selection/booked state. */
public class SeatButton extends JButton {
    final char row;
    final int col;
    final double price;
    final Color tierColor;
    SeatStatus status = SeatStatus.AVAILABLE;

    public SeatButton(char row, int col, double price, Color tierColor) {
        this.row = row;
        this.col = col;
        this.price = price;
        this.tierColor = tierColor;
        setText(String.valueOf(col));
        setFont(new Font("SansSerif", Font.PLAIN, 9));
        setMargin(new Insets(0, 0, 0, 0));
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        setForeground(new Color(0, 0, 0, 160));
        setPreferredSize(new Dimension(26, 24));
        setToolTipText(seatId() + " \u2014 $" + (int) price);
        updateAppearance();
    }

    String seatId() {
        return "" + row + col;
    }

    void setStatus(SeatStatus s) {
        this.status = s;
        updateAppearance();
    }

    private void updateAppearance() {
        switch (status) {
            case AVAILABLE:
                setBackground(tierColor);
                setEnabled(true);
                break;
            case SELECTED:
                setBackground(UIStyle.GOLD);
                setEnabled(true);
                break;
            case BOOKED:
                setBackground(new Color(60, 65, 75));
                setEnabled(false);
                break;
        }
    }
}
