package org.example.models;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameTest {
    @Test 
    public void testGameConstructor() {
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", true);
        assertEquals(1, game.getId());
        assertEquals("Skyrim", game.getTitle());
        assertEquals("RPG", game.getGenre());
        assertEquals("PC", game.getPlatform());
        assertEquals(2011, game.getReleaseYear());
        assertEquals(65000000, game.getCopiesSold());
        assertEquals("user", game.getUsername());
        assertEquals(true, game.isPublic());
    }

    @Test
    public void testGameSetters() {
        Game game = new Game();
        game.setId(2);
        game.setTitle("Minecraft");
        game.setGenre("Sandbox");
        game.setPlatform("PC");
        game.setReleaseYear(2011);
        game.setCopiesSold(300000000);
        game.setUsername("admin");
        game.setPublic(false);
        assertEquals(2, game.getId());
        assertEquals("Minecraft", game.getTitle());
        assertEquals("Sandbox", game.getGenre());
        assertEquals("PC", game.getPlatform());
        assertEquals(2011, game.getReleaseYear());
        assertEquals(300000000, game.getCopiesSold());
        assertEquals("admin", game.getUsername());
        assertEquals(false, game.isPublic());
    }
}
