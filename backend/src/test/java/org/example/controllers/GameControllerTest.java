package org.example.controllers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.example.daos.GameDao;
import org.example.models.Game;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class GameControllerTest {
    @Mock
    private GameDao gameDao;
    @InjectMocks
    private GameController gameController;

    @Test
    public void testGetPublicGame() {
        Game game = new Game(1, "Halo 3", "FPS", "Xbox 360", 2007, 14000000, "admin", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));

        when(gameDao.getGameById(1)).thenReturn(game);
        Game result = gameController.getGame(1, authentication);
        assertEquals(game, result);
    }

    @Test
    public void testGetOwnPrivateGame() {
        Game game = new Game(2, "Elden Ring", "RPG", "PS5", 
                    2022, 25000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(2)).thenReturn(game);
        Game result = gameController.getGame(2, authentication);   
        assertEquals(game, result);
    }

    @Test 
    public void testGetOtherUsersPrivateGame() {
        Game game = new Game(3, "Red Dead Redemption 2", "Action", "PS4", 2018, 65000000, "admin", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(3)).thenReturn(game);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        gameController.getGame(3, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testAdminGetPrivateGame() {
        Game game = new Game(4, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(gameDao.getGameById(4)).thenReturn(game);
        Game result = gameController.getGame(4, authentication);   
        assertEquals(game, result);
    }

    @Test 
    public void testGetGameNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(gameDao.getGameById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                            gameController.getGame(999, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testCreateGame() {
        Game game = new Game(0, "Fallout 4", "RPG", "PC", 2015, 25000000, "admin", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.createGame(game)).thenReturn(game);
        Game result = gameController.create(game, authentication);
        assertEquals(game, result);
        assertEquals("user", result.getUsername());
        verify(gameDao).createGame(game);
    }

    @Test 
    public void testUpdateOwnGame() {
        Game existingGame = new Game(1, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", true);
        Game updatedGame = new Game(0, "Skyrim Special Edition", "RPG", "PC", 
                    2016, 65000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(1)).thenReturn(existingGame);
        when(gameDao.updateGame(updatedGame)).thenReturn(updatedGame);
        Game result = gameController.updateGame(1, updatedGame, authentication);
        assertEquals(updatedGame, result);
        assertEquals(1, result.getId());
        assertEquals("Skyrim Special Edition", result.getTitle());
        assertEquals(false, result.isPublic());
        verify(gameDao).updateGame(updatedGame);
    }

    @Test 
    public void testUpdateOtherUsersGame() {
        Game existingGame = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "admin", true);
        Game updatedGame = new Game(0, "Skyrim Special Edition", "RPG", "PC", 2016, 65000000, "admin", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(1)).thenReturn(existingGame);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        gameController.updateGame(1, updatedGame, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testUpdateGameNotFound() {
        Game updatedGame = new Game(0, "Skyrim Special Edition", "RPG", "PC", 2016, 65000000, "admin", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                            gameController.updateGame(999, updatedGame, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testDeleteOwnGame() {
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(1)).thenReturn(game);
        gameController.deleteGame(1, authentication);
        verify(gameDao).deleteGame(1);
    }

    @Test 
    public void testAdminDeleteGame() {
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(gameDao.getGameById(1)).thenReturn(game);
        gameController.deleteGame(1, authentication);
        verify(gameDao).deleteGame(1);
    }

    @Test 
    public void testDeleteOtherUsersGame() {
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "admin", true);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.getGameById(1)).thenReturn(game);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        gameController.deleteGame(1, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testAdminUpdateGame() {
        Game existingGame = new Game(1, "Skyrim", "RPG", "PC", 
                    2011, 65000000, "user", true);
        Game updatedGame = new Game(0, "Skyrim Special Edition", "RPG", "PC", 
                    2016, 65000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(gameDao.getGameById(1)).thenReturn(existingGame);
        when(gameDao.updateGame(updatedGame)).thenReturn(updatedGame);
        Game result = gameController.updateGame(1, updatedGame, authentication);
        assertEquals(updatedGame, result);
        assertEquals(1, result.getId());
        assertEquals("Skyrim Special Edition", result.getTitle());
        assertEquals(false, result.isPublic());
        verify(gameDao).updateGame(updatedGame);
    }

    @Test 
    public void testDeleteGameNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(gameDao.getGameById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                            gameController.deleteGame(999, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testGetGamesAsUser() {
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(gameDao.searchGames("Skyrim", "RPG", "title", "asc",  "user", false)).thenReturn(expectedGames);
        List<Game> result = gameController.getGames("Skyrim", "RPG", "title", "asc", authentication);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testGetGamesAsAdmin() {
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(gameDao.searchGames("Skyrim", "RPG", "title", "asc",  "admin", true)).thenReturn(expectedGames);
        List<Game> result = gameController.getGames("Skyrim", "RPG", "title", "asc", authentication);
        assertEquals(expectedGames, result);
    }
}
