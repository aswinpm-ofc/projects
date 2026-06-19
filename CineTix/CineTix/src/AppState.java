import java.awt.Color;
import java.util.*;
import java.util.List;

/** Holds the static demo catalog plus the mutable state of the "current session". */
public class AppState {

    // ---- Selection state (mutated as the user navigates) ----
    public String city = "Mumbai";
    public Movie selectedMovie;
    public String selectedFormat;
    public Theater selectedTheater;
    public String selectedShowtime;
    public final LinkedHashSet<String> selectedSeats = new LinkedHashSet<>();
    public Booking lastBooking;

    // key = movieId|theaterId|showtime -> booked seat ids
    public final Map<String, Set<String>> bookedSeats = new HashMap<>();

    public static final String[] CITIES = {
            "Mumbai", "Delhi", "Bangalore", "Chennai", "Hyderabad",
            "Kolkata", "Pune", "Ahmedabad", "Jaipur", "Kochi"
    };

    public static final List<Movie> MOVIES = buildMovies();
    public static final List<Theater> THEATERS = buildTheaters();

    private static List<Movie> buildMovies() {
        List<Movie> list = new ArrayList<>();
        list.add(new Movie(1, "The Last Horizon", List.of("Sci-Fi", "Adventure"), 8.2, "45K",
                "English", "2h 28m", List.of("2D", "IMAX", "4DX"), new Color(40, 30, 90),
                "An epic space odyssey pushing the limits of exploration. When Earth faces extinction, "
                        + "astronauts venture beyond our galaxy to find humanity's new home.",
                List.of("Chris Kane", "Sofia Ramos", "James Liu"), "Elena Vasquez", "UA", false));

        list.add(new Movie(2, "Midnight Echoes", List.of("Thriller", "Mystery"), 7.8, "32K",
                "English", "2h 05m", List.of("2D", "3D"), new Color(35, 15, 50),
                "A detective uncovers dark secrets in a quiet coastal town where nothing is what it "
                        + "seems and everyone has something to hide.",
                List.of("Maya Stone", "David Park", "Anna Cruz"), "Marcus Webb", "A", false));

        list.add(new Movie(3, "Coral Tide", List.of("Drama", "Romance"), 7.5, "28K",
                "English", "1h 58m", List.of("2D"), new Color(10, 60, 50),
                "Two marine scientists fall in love while fighting to save a coral reef. A heartfelt "
                        + "love story against a beautiful, threatened backdrop.",
                List.of("Lily Chen", "Omar Hassan"), "Priya Nair", "U", false));

        list.add(new Movie(4, "Quantum Drift", List.of("Action", "Sci-Fi"), 7.9, "51K",
                "English", "2h 15m", List.of("2D", "IMAX"), new Color(90, 35, 10),
                "A physicist accidentally rewrites reality and a deadly enemy hunts her across every "
                        + "timeline simultaneously.",
                List.of("Jake Storm", "Nadia Volkov", "Ken Watanabe"), "Alex Chen", "UA", false));

        list.add(new Movie(5, "Shadow Protocol", List.of("Action", "Espionage"), 8.0, "38K",
                "English", "2h 20m", List.of("2D", "3D", "IMAX"), new Color(10, 25, 55),
                "An elite spy discovers her own agency may be the greatest threat while retrieving "
                        + "stolen nuclear codes.",
                List.of("Ava Steele", "Remy DuPont"), "Sam Carter", "A", false));

        list.add(new Movie(6, "Kalki Rising", List.of("Action", "Mythological"), 8.7, "120K",
                "Hindi", "2h 50m", List.of("2D", "3D", "IMAX", "4DX"), new Color(80, 45, 5),
                "The final avatar rises to restore balance in a dystopian future ruled by a corrupt "
                        + "empire. India's most anticipated epic.",
                List.of("Prabhas", "Deepika P.", "Amitabh B."), "Nag Ashwin", "UA", false));

        list.add(new Movie(7, "Stardust Chronicles", List.of("Fantasy", "Family"), 8.5, "62K",
                "English", "1h 48m", List.of("2D", "3D"), new Color(45, 15, 80),
                "A young girl discovers a magical library where every book opens a doorway to another "
                        + "world. A family adventure for all ages.",
                List.of("Luna Park", "Tom Rivers", "Elara Moon"), "Diana Fairy", "U", true));

        list.add(new Movie(8, "Iron Rebellion", List.of("Action", "Superhero"), 7.7, "44K",
                "English", "2h 35m", List.of("2D", "IMAX", "4DX"), new Color(85, 30, 0),
                "A scrappy mechanic builds a power suit from scrap and becomes the unlikely defender "
                        + "of her city against corporate mercenaries.",
                List.of("Rita Chen", "Marcus Stone"), "Jordan Blake", "UA", true));

        return Collections.unmodifiableList(list);
    }

    private static List<Theater> buildTheaters() {
        List<String> times = List.of("10:30 AM", "1:15 PM", "4:00 PM", "7:30 PM", "10:45 PM");
        List<Theater> list = new ArrayList<>();
        list.add(new Theater(1, "PVR Cinemas", "City Centre Mall", "1.2 km", 4.3,
                List.of("Food Court", "Parking", "M-Ticket"), times));
        list.add(new Theater(2, "INOX Megaplex", "Mall Road", "2.8 km", 4.5,
                List.of("Food Court", "Parking", "Premium Lounge"), times));
        list.add(new Theater(3, "Cinepolis Gold", "IT Park", "4.1 km", 4.2,
                List.of("Food Court", "Recliner Seats"), times));
        list.add(new Theater(4, "SPI Cinemas", "Beach Road", "5.3 km", 4.0,
                List.of("Food Court", "Parking"), times));
        list.add(new Theater(5, "Miraj Cinemas", "West Avenue", "6.7 km", 4.1,
                List.of("Food Court", "Wheelchair", "Parking"), times));
        return Collections.unmodifiableList(list);
    }

    public String bookingKey() {
        return selectedMovie.id + "|" + selectedTheater.id + "|" + selectedShowtime;
    }

    public Set<String> bookedForCurrentShow() {
        return bookedSeats.getOrDefault(bookingKey(), Collections.emptySet());
    }

    public void resetSeatSelection() {
        selectedSeats.clear();
    }
}
