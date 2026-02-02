package fr.isen.java2.db.daos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.isen.java2.db.entities.Genre;

public class GenreDaoTestCase {

	private GenreDao genreDao = new GenreDao();

	@BeforeEach
	public void initDb() throws Exception {
		Connection connection = DataSourceFactory.getDataSource().getConnection();
		Statement stmt = connection.createStatement();
		stmt.executeUpdate("DELETE FROM movie");
		stmt.executeUpdate("DELETE FROM genre");
		stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (1,'Drama')");
		stmt.executeUpdate("INSERT INTO genre(idgenre,name) VALUES (2,'Comedy')");
		stmt.close();
		connection.close();
	}

	@Test
	public void shouldListGenres() {
		// WHEN
		List<Genre> genres = genreDao.listGenres();
		// THEN
		assertThat(genres).hasSize(2);
		assertThat(genres).extracting("id", "name").containsOnly(tuple(1, "Drama"), tuple(2, "Comedy"));
	}

	@Test
	public void shouldGetGenreByName() {
		// WHEN
		Optional<Genre> genre = genreDao.getGenre("Drama");
		// THEN
		assertThat(genre).isPresent(); // Vérifie que l'Optional n'est pas vide
		assertThat(genre.get().getId()).isEqualTo(1);
		assertThat(genre.get().getName()).isEqualTo("Drama");
	}

	@Test
	public void shouldNotGetUnknownGenre() {
		// WHEN
		Optional<Genre> genre = genreDao.getGenre("Unknown");
		// THEN
		assertThat(genre).isEmpty(); // Vérifie que l'Optional est vide (remplace le check null)
	}

	@Test
	public void shouldAddGenre() throws Exception {
		// WHEN
		genreDao.addGenre("Sci-Fi");
		// THEN
		try (Connection connection = DataSourceFactory.getDataSource().getConnection();
				Statement statement = connection.createStatement();
				ResultSet resultSet = statement.executeQuery("SELECT * FROM genre WHERE name='Sci-Fi'")) {
			assertThat(resultSet.next()).isTrue();
			assertThat(resultSet.getInt("idgenre")).isNotNull();
			assertThat(resultSet.getString("name")).isEqualTo("Sci-Fi");
			assertThat(resultSet.next()).isFalse();
		}
	}
}