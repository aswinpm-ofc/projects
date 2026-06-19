import java.util.List;

/** Simple immutable data holder for a cinema/theater. */
public class Theater {
    public final int id;
    public final String name;
    public final String area;
    public final String distance;
    public final double rating;
    public final List<String> amenities;
    public final List<String> showtimes;

    public Theater(int id, String name, String area, String distance, double rating,
                    List<String> amenities, List<String> showtimes) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.distance = distance;
        this.rating = rating;
        this.amenities = amenities;
        this.showtimes = showtimes;
    }
}
