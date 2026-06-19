import java.awt.Color;
import java.util.List;

/** Simple immutable data holder for a movie. */
public class Movie {
    public final int id;
    public final String title;
    public final List<String> genres;
    public final double rating;
    public final String votes;
    public final String language;
    public final String duration;
    public final List<String> formats;
    public final Color posterColor;
    public final String description;
    public final List<String> cast;
    public final String director;
    public final String certificate;
    public final boolean comingSoon;

    public Movie(int id, String title, List<String> genres, double rating, String votes,
                 String language, String duration, List<String> formats, Color posterColor,
                 String description, List<String> cast, String director, String certificate,
                 boolean comingSoon) {
        this.id = id;
        this.title = title;
        this.genres = genres;
        this.rating = rating;
        this.votes = votes;
        this.language = language;
        this.duration = duration;
        this.formats = formats;
        this.posterColor = posterColor;
        this.description = description;
        this.cast = cast;
        this.director = director;
        this.certificate = certificate;
        this.comingSoon = comingSoon;
    }

    public String genreLine() {
        return String.join(" / ", genres);
    }
}
