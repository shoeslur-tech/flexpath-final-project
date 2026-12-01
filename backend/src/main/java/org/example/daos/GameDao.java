package org.example.daos;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import javax.sql.DataSource;

import org.example.exceptions.DaoException;
import org.example.models.Game;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

@Component
public class GameDao {
    private final JdbcTemplate jdbcTemplate;

    public GameDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<Game> getGames() {
        return jdbcTemplate.query("SELECT * FROM games ORDER BY title;", this::mapToGame);
    }

    public Game getGameById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM games WHERE id = ?",
                    this::mapToGame,
                    id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Game createGame(Game game) {
        String sql = "INSERT INTO games (title, genre, platform, release_year, copies_sold, username, is_public) VALUES (?, ?, ?, ?, ?, ?, ?);";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, game.getTitle());
            ps.setString(2, game.getGenre());
            ps.setString(3, game.getPlatform());
            ps.setInt(4, game.getReleaseYear());
            ps.setObject(5, game.getCopiesSold());
            ps.setString(6, game.getUsername());
            ps.setBoolean(7, game.isPublic());

            return ps;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DaoException("Game ID could not be generated");
        }
        int id = generatedId.intValue();
        game.setId(id);
        return game;
    }

    public Game updateGame(Game game) {
        String sql = "UPDATE games SET title = ?, genre = ?, platform = ?, release_year = ?, copies_sold = ?, is_public = ? WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, game.getTitle(), game.getGenre(), game.getPlatform(),
                game.getReleaseYear(),
                game.getCopiesSold(), game.isPublic(), game.getId());
        if (rowsAffected == 0) {
            throw new DaoException("Zero rows affected, expected at least one.");
        } else {
            return getGameById(game.getId());
        }
    }

    public int deleteGame(int id) {
        String sql = "DELETE FROM games WHERE id = ? ";
        return jdbcTemplate.update(sql, id);
    }

    public List<Game> searchGames(String title, String genre, String sortBy, String sortDirection, String username,
            boolean isAdmin) {
        if (title == null) {
            title = "";
        }
        if (genre == null) {
            genre = "";
        }
        String sortColumn = "title";
        String direction = "ASC";
        if ("releaseYear".equals(sortBy)) {
            sortColumn = "release_year";
        }
        if ("desc".equalsIgnoreCase(sortDirection)) {
            direction = "DESC";
        }
        String titlePattern = "%" + title + "%";
        String genrePattern = "%" + genre + "%";
        if (isAdmin) {
            String sql = "SELECT * FROM games WHERE title LIKE ? AND genre LIKE ? ORDER BY " + sortColumn + " "
                    + direction;
            return jdbcTemplate.query(sql, this::mapToGame, titlePattern, genrePattern);
        }
        String sql = "SELECT * FROM games WHERE title LIKE ? AND genre LIKE ? AND (is_public = true or username = ?) ORDER BY " + sortColumn + " "
                    + direction;
            return jdbcTemplate.query(sql, this::mapToGame, titlePattern, genrePattern, username);
    }

    private Game mapToGame(ResultSet resultSet, int rowNumber) throws SQLException {
        int id = resultSet.getInt("id");
        String title = resultSet.getString("title");
        String genre = resultSet.getString("genre");
        String platform = resultSet.getString("platform");
        int releaseYear = resultSet.getInt("release_year");
        Integer copiesSold = resultSet.getObject("copies_sold", Integer.class);
        String username = resultSet.getString("username");
        boolean isPublic = resultSet.getBoolean("is_public");
        return new Game(
                id,
                title,
                genre,
                platform,
                releaseYear,
                copiesSold,
                username,
                isPublic);
    }
}
