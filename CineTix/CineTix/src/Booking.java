import java.util.List;

/** A confirmed booking, shown on the confirmation screen / printed receipt. */
public class Booking {
    public final String bookingId;
    public final Movie movie;
    public final Theater theater;
    public final String showtime;
    public final String format;
    public final List<String> seats;
    public final double total;
    public final String dateLabel;

    public Booking(String bookingId, Movie movie, Theater theater, String showtime, String format,
                    List<String> seats, double total, String dateLabel) {
        this.bookingId = bookingId;
        this.movie = movie;
        this.theater = theater;
        this.showtime = showtime;
        this.format = format;
        this.seats = seats;
        this.total = total;
        this.dateLabel = dateLabel;
    }
}
