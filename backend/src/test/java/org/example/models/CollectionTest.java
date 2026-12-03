package org.example.models;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDateTime;

public class CollectionTest {
    @Test
    public void testCollectionConstructor() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 6, 15, 10, 30);
        Collection collection = new Collection(1, "Favorite RPGs", "My favorite role-playing games", "user", true, createdAt);
        assertEquals(1, collection.getId());
        assertEquals("Favorite RPGs", collection.getName());
        assertEquals("My favorite role-playing games", collection.getDescription());
        assertEquals("user", collection.getUsername());
        assertEquals(true, collection.isPublic());
        assertEquals(createdAt, collection.getCreatedAt());
    }

    @Test
    public void testCollectionSetters() {
        Collection collection = new Collection();
        LocalDateTime createdAt = LocalDateTime.of(2026, 6, 15, 10, 30);
        collection.setId(2);
        collection.setName("Classic Games");
        collection.setDescription("My favorite classic games");
        collection.setUsername("admin");
        collection.setPublic(false);
        collection.setCreatedAt(createdAt);
        assertEquals(2, collection.getId());
        assertEquals("Classic Games", collection.getName());
        assertEquals("My favorite classic games", collection.getDescription());
        assertEquals("admin", collection.getUsername());
        assertEquals(false, collection.isPublic());
        assertEquals(createdAt, collection.getCreatedAt());
    }
}
