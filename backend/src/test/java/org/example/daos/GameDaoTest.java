package org.example.daos;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import org.example.models.Game;
import org.springframework.jdbc.core.RowMapper;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import org.springframework.dao.EmptyResultDataAccessException;
import static org.junit.jupiter.api.Assertions.assertNull;
import org.example.exceptions.DaoException;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class GameDaoTest {
    @Mock 
    private  DataSource dataSource;
    @Mock 
    private JdbcTemplate jdbcTemplate;
    
    private GameDao gameDao;

    @BeforeEach 
    public void setUp() {
        gameDao = new GameDao(dataSource);
        ReflectionTestUtils.setField(gameDao, "jdbcTemplate", jdbcTemplate);
    }

    @Test 
    public void testSearchGamesAsAdmin() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        String sql = "SELECT * FROM games WHERE title LIKE ? AND genre LIKE ? ORDER BY title ASC";
        when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq("%Skyrim%"), eq("%RPG%"))).thenReturn(expectedGames);
        List<Game> result = gameDao.searchGames("Skyrim", "RPG", 
                                                "title", "asc", "admin", true);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testSearchGamesAsRegularUser() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        String sql = "SELECT * FROM games WHERE title LIKE ? AND genre LIKE ? AND (is_public = true or username = ?) ORDER BY release_year DESC";
        when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq("%Skyrim%"), eq("%RPG%"), eq("user"))).thenReturn(expectedGames);
        List<Game> result = gameDao.searchGames("Skyrim", "RPG", 
                                                "releaseYear", "desc", "user", false);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testSearchGamesWithNullFilters() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        String sql = "SELECT * FROM games WHERE title LIKE ? AND genre LIKE ? ORDER BY title ASC";
        when(jdbcTemplate.query(eq(sql), any(RowMapper.class), eq("%%"), eq("%%"))).thenReturn(expectedGames);
        List<Game> result = gameDao.searchGames(null, null, 
                                                "title", "asc", "admin", true);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testGetGameById() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        String sql = "SELECT * FROM games WHERE id = ?";
        when(jdbcTemplate.queryForObject(eq(sql), any(RowMapper.class), eq(4))).thenReturn(game);
        Game result = gameDao.getGameById(4);
        assertEquals(game, result);
    }

    @Test 
    public void testGetGameByIdNotFound() {
        String sql = "SELECT * FROM games WHERE id = ?";
        when(jdbcTemplate.queryForObject(eq(sql), any(RowMapper.class), eq(999))).thenThrow(new EmptyResultDataAccessException(1));
        Game result = gameDao.getGameById(999);
        assertNull(result);
    }

    @Test 
    public void testDeleteGame() {
        String sql = "DELETE FROM games WHERE id = ? ";
        when(jdbcTemplate.update(sql, 4)).thenReturn(1);
        int result = gameDao.deleteGame(4);
        assertEquals(1, result);
    }

    @Test 
    public void testUpdateGame() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        String sql = "UPDATE games SET title = ?, genre = ?, platform = ?, release_year = ?, copies_sold = ?, is_public = ? WHERE id = ?";
        when(jdbcTemplate.update(sql, game.getTitle(), game.getGenre(), game.getPlatform(), game.getReleaseYear(),
                                   game.getCopiesSold(), game.isPublic(), game.getId())).thenReturn(1);
        when(jdbcTemplate.queryForObject(eq("SELECT * FROM games WHERE id = ?"), any(RowMapper.class), eq(4))).thenReturn(game);
        Game result = gameDao.updateGame(game);
        assertEquals(game, result);
    }

    @Test 
    public void testUpdateGameNotFound() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        String sql = "UPDATE games SET title = ?, genre = ?, platform = ?, release_year = ?, copies_sold = ?, is_public = ? WHERE id = ?";
        when(jdbcTemplate.update(sql, game.getTitle(), game.getGenre(), game.getPlatform(), game.getReleaseYear(),
                                   game.getCopiesSold(), game.isPublic(), game.getId())).thenReturn(0);
        DaoException exception = assertThrows(DaoException.class, () -> 
                        gameDao.updateGame(game));
    }
}
