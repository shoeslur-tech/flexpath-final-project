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
import org.example.daos.CollectionDao;
import org.example.models.Collection;
import java.time.LocalDateTime;
import org.springframework.dao.DuplicateKeyException;

@ExtendWith(MockitoExtension.class)
public class CollectionControllerTest {
    @Mock
    private GameDao gameDao;
    @Mock 
    private CollectionDao collectionDao;
    @InjectMocks
    private CollectionController collectionController; 

    @Test
    public void testGetPublicCollection() {
        Collection collection = new Collection(1, "Favorite RPGs", "My favorite games", "admin", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));

        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        Collection result = collectionController.getCollection(1, authentication);
        assertEquals(collection, result);
    }

    @Test
    public void testGetOwnPrivateCollection() {
        Collection collection = new Collection(2, "Favorite RPGs", "My favorite games", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(2)).thenReturn(collection);
        Collection result = collectionController.getCollection(2, authentication);   
        assertEquals(collection, result);
    }

    @Test
    public void testGetOtherUsersPrivateCollection() {
        Collection collection = new Collection(2, "Favorite RPGs", "My favorite games", "admin", false, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(2)).thenReturn(collection);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.getCollection(2, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    public void testAdminGetPrivateCollection() {
        Collection collection = new Collection(2, "Favorite RPGs", "My favorite games", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.getCollectionById(2)).thenReturn(collection);
        Collection result = collectionController.getCollection(2, authentication);   
        assertEquals(collection, result);
    }

    @Test 
    public void testGetCollectionNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                            collectionController.getCollection(999, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }
    
    @Test 
    public void testCreateCollection() {
        Collection collection = new Collection(0, "Weekend Games", "Games to play this weekend", "admin", true, null);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.createCollection(collection)).thenReturn(collection);
        Collection result = collectionController.createCollection(collection, authentication);
        assertEquals(collection, result);
        assertEquals("user", result.getUsername());
        verify(collectionDao).createCollection(collection);
    }

    @Test 
    public void testUpdateOwnCollection() {
        Collection existingCollection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        Collection updatedCollection = new Collection(
            0, "Favorite Games", "My favorite games", "user", false, null
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(existingCollection);
        when(collectionDao.updateCollection(updatedCollection)).thenReturn(updatedCollection);
        Collection result = collectionController.updateCollection(1, updatedCollection, authentication);
        assertEquals(updatedCollection, result);
        assertEquals(1, result.getId());
        assertEquals("Favorite Games", result.getName());
        assertEquals(false, result.isPublic());
        verify(collectionDao).updateCollection(updatedCollection);
    }

    @Test 
    public void testAdminUpdateCollection() {
        Collection existingCollection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        Collection updatedCollection = new Collection(
            0, "Favorite Games", "My favorite games", "user", false, null
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(existingCollection);
        when(collectionDao.updateCollection(updatedCollection)).thenReturn(updatedCollection);
        Collection result = collectionController.updateCollection(1, updatedCollection, authentication);
        assertEquals(updatedCollection, result);
        assertEquals(1, result.getId());
        assertEquals("Favorite Games", result.getName());
        assertEquals(false, result.isPublic());
        verify(collectionDao).updateCollection(updatedCollection);
    }

    @Test 
    public void testUpdateOtherUsersCollection() {
        Collection existingCollection = new Collection(
            1, "Weekend Games", "Weekend favorites", "admin", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        Collection updatedCollection = new Collection(
            0, "Favorite Games", "My favorite games", "admin", false, null
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(existingCollection);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.updateCollection(1, updatedCollection, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testUpdateCollectionNotFound() {
        Collection updatedCollection = new Collection(
            0, "Favorite Games", "My favorite games", "admin", false, null
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.updateCollection(999, updatedCollection, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testDeleteOwnCollection() {
        Collection collection = new Collection(1, "Weekend Games", "Weekend favorites", "user", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        collectionController.deleteCollection(1, authentication);
        verify(collectionDao).deleteCollection(1);
    }

    @Test 
    public void testAdminDeleteCollection() {
        Collection collection = new Collection(1, "Weekend Games", "Weekend favorites", "user", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        collectionController.deleteCollection(1, authentication);
        verify(collectionDao).deleteCollection(1);
    }

    @Test 
    public void testDeleteOtherUsersCollection() {
        Collection collection = new Collection(1, "Weekend Games", "Weekend favorites", "admin", true, LocalDateTime.of(2026, 6, 15, 10, 30));
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.deleteCollection(1, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testDeleteCollectionNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                            collectionController.deleteCollection(999, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testGetCollectionsAsUser() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", true, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        List<Collection> expectedCollections = List.of(collection);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.searchCollections("Weekend", "favorites", "name", "asc", "user", false)).thenReturn(expectedCollections);
        List<Collection> result = collectionController.getCollections("Weekend", "favorites", "name", "asc", authentication);
        assertEquals(expectedCollections, result);
    }

    @Test 
    public void testGetCollectionsAsAdmin() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", true, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        List<Collection> expectedCollections = List.of(collection);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.searchCollections("Weekend", "favorites", "name", "asc", "admin", true)).thenReturn(expectedCollections);
        List<Collection> result = collectionController.getCollections("Weekend", "favorites", "name", "asc", authentication);
        assertEquals(expectedCollections, result);
    }

    @Test 
    public void testGetGamesInOwnCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(collectionDao.getGamesInCollection(1, "user", false)).thenReturn(expectedGames);
        List<Game> result = collectionController.getGamesInCollection(1, authentication);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testGetGamesInPublicCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "admin", true, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", true);
        List<Game> expectedGames = List.of(game);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(collectionDao.getGamesInCollection(1, "user", false)).thenReturn(expectedGames);
        List<Game> result = collectionController.getGamesInCollection(1, authentication);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testGetGamesInPrivateCollectionForbidden() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "admin", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.getGamesInCollection(1, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testAdminGetGamesInPrivateCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(1, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        List<Game> expectedGames = List.of(game);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(collectionDao.getGamesInCollection(1, "admin", true)).thenReturn(expectedGames);
        List<Game> result = collectionController.getGamesInCollection(1, authentication);
        assertEquals(expectedGames, result);
    }

    @Test 
    public void testGetGamesInCollectionNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () ->
                            collectionController.getGamesInCollection(999, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testAddGameToOwnCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(2, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(gameDao.getGameById(2)).thenReturn(game);
        collectionController.addGameToCollection(1, 2, authentication);
        verify(collectionDao).addGameToCollection(1, 2);
    }

    @Test 
    public void testAdminAddGameToCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(2, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(gameDao.getGameById(2)).thenReturn(game);
        collectionController.addGameToCollection(1, 2, authentication);
        verify(collectionDao).addGameToCollection(1, 2);
    }

    @Test 
    public void testAddGameToOtherUsersCollectionForbidden() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "admin", true, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.addGameToCollection(1, 2, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testAddPrivateGameForbidden() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(2, "Skyrim", "RPG", "PC", 2011, 65000000, "admin", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(gameDao.getGameById(2)).thenReturn(game);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.addGameToCollection(1, 2, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testAddGameToCollectionNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.addGameToCollection(999, 2, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testAddGameNotFound() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(gameDao.getGameById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.addGameToCollection(1, 999, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testAddDuplicateGame() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        Game game = new Game(2, "Skyrim", "RPG", "PC", 2011, 65000000, "user", false);
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(gameDao.getGameById(2)).thenReturn(game);
        when(collectionDao.addGameToCollection(1, 2)).thenThrow(new DuplicateKeyException("Game already in collection"));
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.addGameToCollection(1, 2, authentication));
        assertEquals(409, exception.getStatusCode().value());
    }

    @Test 
    public void testRemoveGameFromOwnCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(collectionDao.removeGameFromCollection(1, 2)).thenReturn(1);
        collectionController.removeGameFromCollection(1, 2, authentication);
        verify(collectionDao).removeGameFromCollection(1, 2);
    }

    @Test 
    public void testAdminRemoveGameFromCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ADMIN");
        Authentication authentication = new UsernamePasswordAuthenticationToken("admin", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(collectionDao.removeGameFromCollection(1, 2)).thenReturn(1);
        collectionController.removeGameFromCollection(1, 2, authentication);
        verify(collectionDao).removeGameFromCollection(1, 2);
    }

    @Test 
    public void testRemoveGameFromOtherUsersCollectionForbidden() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "admin", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.removeGameFromCollection(1, 2, authentication));
        assertEquals(403, exception.getStatusCode().value());
    }

    @Test 
    public void testRemoveGameFromCollectionNotFound() {
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(999)).thenReturn(null);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.removeGameFromCollection(999, 2, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }

    @Test 
    public void testRemoveGameNotInCollection() {
        Collection collection = new Collection(
            1, "Weekend Games", "Weekend favorites", "user", false, LocalDateTime.of(2026, 6, 15, 10, 30)
        );
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("USER");
        Authentication authentication = new UsernamePasswordAuthenticationToken("user", null, List.of(authority));
        when(collectionDao.getCollectionById(1)).thenReturn(collection);
        when(collectionDao.removeGameFromCollection(1, 2)).thenReturn(0);
        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> 
                        collectionController.removeGameFromCollection(1, 2, authentication));
        assertEquals(404, exception.getStatusCode().value());
    }
}
