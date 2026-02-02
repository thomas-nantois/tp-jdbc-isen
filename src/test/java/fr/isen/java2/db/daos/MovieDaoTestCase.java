package fr.isen.java2.db.daos;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.isen.java2.db.entities.Genre;
import fr.isen.java2.db.entities.Movie;

public class MovieDaoTestCase {

	private MovieDao movieDao = new MovieDao();

	@BeforeEach
	public void initDb() throws Exception {
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
			 Statement stmt = connection.createStatement()) {
			stmt.executeUpdate("DELETE FROM movie");
			stmt.executeUpdate("DELETE FROM genre");
			stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
			stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");
			stmt.executeUpdate("INSERT INTO movie (idmovie, title, release_date, genre_id, duration, director, summary) "
					+ "VALUES (1, 'Title 1', '2015-11-26 12:00:00.000', 1, 120, 'director 1', 'summary 1')");
			stmt.executeUpdate("INSERT INTO movie (idmovie, title, release_date, genre_id, duration, director, summary) "
					+ "VALUES (2, 'Title 2', '2015-11-26 12:00:00.000', 2, 110, 'director 2', 'summary 2')");
			stmt.executeUpdate("INSERT INTO movie (idmovie, title, release_date, genre_id, duration, director, summary) "
					+ "VALUES (3, 'Title 3', '2015-11-26 12:00:00.000', 1, 100, 'director 3', 'summary 3')");
		}
	}

	@Test
	public void shouldListMovies() {
		// WHEN
		List<Movie> movies = movieDao.listMovies();
		// THEN
		assertThat(movies).hasSize(3); // On attend les 3 films insérés dans initDb
		assertThat(movies).extracting("title").containsExactlyInAnyOrder("Title 1", "Title 2", "Title 3");
	}

	@Test
	public void shouldListMoviesByGenre() {
		// WHEN
		List<Movie> movies = movieDao.listMoviesByGenre("Drama");
		// THEN
		assertThat(movies).hasSize(2); // Seuls Title 1 et Title 3 sont en 'Drama'
		assertThat(movies).extracting("title").containsExactlyInAnyOrder("Title 1", "Title 3");
	}

	@Test
	public void shouldAddMovie() {
		// GIVEN
		Genre genre = new Genre(1, "Drama");
		Movie movie = new Movie("My New Movie", LocalDateTime.of(2024, 2, 1, 10, 0), genre, 140, "Director", "Summary");
		
		// WHEN
		Movie result = movieDao.addMovie(movie);
		
		// THEN
		assertThat(result.getId()).isNotNull(); // L'ID doit être généré par la DB
		
		List<Movie> allMovies = movieDao.listMovies();
		assertThat(allMovies).hasSize(4); // 3 initiaux + le nouveau
		assertThat(allMovies).extracting("title").contains("My New Movie");
	}
}