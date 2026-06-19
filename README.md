# CineTix — Java Swing Movie Ticket Booking App

A desktop clone of a movie-ticket-booking app (BookMyShow-style), built
entirely in **plain Java Swing** — no React, no external libraries, no
internet connection needed.

## Screens / flow

```
Home  →  Movies  →  Movie Detail  →  Cinemas  →  Seat Selection  →  Confirmation
```

- **Home** — hero banner, "Now Showing" and "Coming Soon" horizontal movie
  rows, and a "Cinemas Near You" preview.
- **Movies** — full browsable grid with filters for Now Showing / Coming
  Soon and language, plus a live search box in the top nav.
- **Movie Detail** — synopsis, cast & crew, rating, and format picker
  (2D / 3D / IMAX / 4DX) before booking.
- **Cinemas** — every theater in the city with amenities and clickable
  showtime buttons.
- **Seat Selection** — a full A–H × 10 seat map with a curved "screen,"
  tiered pricing (Premium / Standard / Economy), live running total, and
  a Pay button.
- **Confirmation** — a stylized ticket receipt with booking ID, seat list,
  and a generated barcode.
- A **city picker** dialog (top-left) lets you switch between 10 cities.
- Seats you book are remembered per movie/theater/showtime for the rest
  of the session, so re-opening the same show shows them as taken.

## Project layout

```
src/
  CineTixApp.java         – main window, CardLayout navigation, nav bar
  AppState.java            – in-memory "database" (movies, theaters) + session state
  Movie.java, Theater.java, Booking.java   – data classes
  HomePanel.java, MoviesPanel.java, MovieDetailPanel.java,
  CinemasPanel.java, SeatSelectionPanel.java, ConfirmationPanel.java – screens
  MovieCard.java, TheaterRow.java, PosterPanel.java,
  SeatButton.java, UIStyle.java, CityPickerDialog.java – reusable widgets
```

## How to run

You need a JDK (8+) installed — get one free at https://adoptium.net if
you don't already have one (check with `java -version` in a terminal).

**Easiest — run the prebuilt jar:**
```
java -jar CineTix.jar
```

**Or compile from source:**
```
cd src
javac -d ../build *.java
cd ../build
java CineTixApp
```

## Customizing it

Everything is driven from `AppState.java` at the top of the class —
edit the `buildMovies()` and `buildTheaters()` methods to add your own
movies/cinemas, or `SeatSelectionPanel.java` to change the seat layout
and pricing tiers.
