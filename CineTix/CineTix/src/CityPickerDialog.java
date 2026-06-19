import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** A simple modal dialog that lets the user pick a city from the catalog list. */
public class CityPickerDialog {

    public static String pick(Frame owner, String current) {
        JDialog dialog = new JDialog(owner, "Select City", true);
        dialog.getContentPane().setBackground(UIStyle.BG2);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.setSize(360, 320);
        dialog.setLocationRelativeTo(owner);

        JLabel title = UIStyle.label("Select your city", UIStyle.FONT_H2, UIStyle.TEXT);
        title.setBorder(new EmptyBorder(16, 16, 0, 16));
        dialog.add(title, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 2, 8, 8));
        grid.setBackground(UIStyle.BG2);
        grid.setBorder(new EmptyBorder(8, 16, 16, 16));

        final String[] result = {null};
        for (String city : AppState.CITIES) {
            JButton b = new JButton(city);
            b.setBackground(city.equals(current) ? UIStyle.RED : UIStyle.BG3);
            b.setForeground(Color.WHITE);
            b.setFocusPainted(false);
            b.setBorder(new EmptyBorder(8, 6, 8, 6));
            b.addActionListener(e -> {
                result[0] = city;
                dialog.dispose();
            });
            grid.add(b);
        }

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        dialog.add(scroll, BorderLayout.CENTER);

        dialog.setVisible(true);
        return result[0];
    }
}
