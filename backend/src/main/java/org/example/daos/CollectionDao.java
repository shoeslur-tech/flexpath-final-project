package org.example.daos;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.time.LocalDateTime;

import javax.sql.DataSource;

import org.example.models.Collection;
import org.example.exceptions.DaoException;
import org.example.models.Game;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

@Component
public class CollectionDao {
    private final JdbcTemplate jdbcTemplate;

    public CollectionDao(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    public List<Collection> getCollections() {
        return jdbcTemplate.query("SELECT * FROM collections ORDER BY name;", this::mapToCollection);
    }

    public Collection getCollectionById(int id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM collections WHERE id = ?",
                    this::mapToCollection,
                    id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    public Collection createCollection(Collection collection) {
        String sql = "INSERT INTO collections (name, description, username, is_public) VALUES (?, ?, ?, ?);";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, collection.getName());
            ps.setString(2, collection.getDescription());
            ps.setString(3, collection.getUsername());
            ps.setBoolean(4, collection.isPublic());
            return ps;
        }, keyHolder);
        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new DaoException("Collection ID could not be generated");
        }
        int id = generatedId.intValue();
        return getCollectionById(id);
    }

    public Collection updateCollection(Collection collection) {
        String sql = "UPDATE collections SET name = ?, description = ?, is_public = ? WHERE id = ?;";
        int rowsAffected = jdbcTemplate.update(sql, collection.getName(), collection.getDescription(), collection.isPublic(),
                collection.getId());
        if (rowsAffected == 0) {
            throw new DaoException("Zero rows affected, expected at least one.");
        } else {
            return getCollectionById(collection.getId());
        }
    }

    public int deleteCollection(int id) {
        String sql = "DELETE FROM collections WHERE id = ? ";
        return jdbcTemplate.update(sql, id);
    }

    public List<Collection> searchCollections(String name, String description, String sortBy, String sortDirection, String username,
            boolean isAdmin) {
        if (name == null) {
            name = "";
        }
        if (description == null) {
            description = "";
        }
        String sortColumn = "name";
        String direction = "ASC";
        if ("createdAt".equals(sortBy)) {
            sortColumn = "created_at";
        }
        if ("desc".equalsIgnoreCase(sortDirection)) {
            direction = "DESC";
        }
        String namePattern = "%" + name + "%";
        String descriptionPattern = "%" + description + "%";
        if (isAdmin) {
            String sql = "SELECT * FROM collections WHERE name LIKE ? AND COALESCE(description, '') LIKE ? ORDER BY " + sortColumn + " "
                    + direction;
            return jdbcTemplate.query(sql, this::mapToCollection, namePattern, descriptionPattern);
        }
        String sql = "SELECT * FROM collections WHERE name LIKE ? AND COALESCE(description, '') LIKE ? AND (is_public = true or username = ?) ORDER BY " + sortColumn + " "
                    + direction;
            return jdbcTemplate.query(sql, this::mapToCollection, namePattern, descriptionPattern, username);
    }

    public List<Game> getGamesInCollection(int collectionId, String username, boolean isAdmin) {
        String sortColumn = "games.title";
        String direction = "ASC";
        if (isAdmin) {
            String sql = "SELECT games.*\n" + //
                                "FROM games\n" + //
                                "INNER JOIN collection_games\n" + //
                                "ON games.id = collection_games.game_id\n" + //
                                "WHERE collection_games.collection_id = ?\n" + //
                                "ORDER BY " + sortColumn + " " + direction;
            return jdbcTemplate.query(sql, this::mapToGame, collectionId);
        } String sql = "SELECT games.*\n" + //
                                "FROM games\n" + //
                                "INNER JOIN collection_games\n" + //
                                "ON games.id = collection_games.game_id\n" + //
                                "WHERE collection_games.collection_id = ?\n" + //
                                "AND (games.is_public = true OR games.username = ?)\n" + //
                                "ORDER BY " + sortColumn + " " + direction;
            return jdbcTemplate.query(sql, this::mapToGame, collectionId, username);
    }

    public int addGameToCollection(int collectionId, int gameId) {
        String sql = "INSERT INTO collection_games (collection_id, game_id) VALUES (?, ?)";
        return jdbcTemplate.update(sql, collectionId, gameId);
    }

    public int removeGameFromCollection(int collectionId, int gameId) {
        String sql = "DELETE FROM collection_games WHERE collection_id = ? AND game_id = ?";
        return jdbcTemplate.update(sql, collectionId, gameId);
    }

    private Collection mapToCollection(ResultSet resultSet, int rowNumber) throws SQLException {
        int id = resultSet.getInt("id");
        String name = resultSet.getString("name");
        String description = resultSet.getString("description");
        String username = resultSet.getString("username");
        boolean isPublic = resultSet.getBoolean("is_public");
        LocalDateTime createdAt = resultSet.getObject("created_at", LocalDateTime.class);
        return new Collection(
                id,
                name,
                description,
                username,
                isPublic,
                createdAt
            );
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
