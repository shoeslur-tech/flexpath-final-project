package org.example.controllers;

import org.example.daos.CollectionDao;
import org.example.daos.GameDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestBody;
import org.example.models.Collection;
import org.example.models.Game;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/collections")
@PreAuthorize("isAuthenticated()")
public class CollectionController {
    @Autowired
    private CollectionDao collectionDao;
    @Autowired
    private GameDao gameDao;

    @GetMapping
    public List<Collection> getCollections(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDirection,
            Authentication authentication) {
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority())) {
                isAdmin = true;
            }
        }
        return collectionDao.searchCollections(name, description, sortBy, sortDirection, username, isAdmin);
    }

    @GetMapping("/{id}")
    public Collection getCollection(@PathVariable int id, Authentication authentication) {
        Collection collection = collectionDao.getCollectionById(id);
        if (collection == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Collection not found");
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        }
        if (!isAdmin && !collection.isPublic() && !username.equals(collection.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        return collection;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Collection createCollection(@RequestBody Collection collection, Authentication authentication) {
        String username = authentication.getName();
        collection.setUsername(username);
        return collectionDao.createCollection(collection);
    }

    @PutMapping("/{id}")
    public Collection updateCollection(@PathVariable int id, @RequestBody Collection collection,
            Authentication authentication) {
        Collection existingCollection = collectionDao.getCollectionById(id);
        if (existingCollection == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Collection not Found");
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        }
        if (!isAdmin && !username.equals(existingCollection.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
        collection.setId(id);
        return collectionDao.updateCollection(collection);
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteCollection(@PathVariable int id, Authentication authentication) {
        Collection collection = collectionDao.getCollectionById(id);
        if (collection == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Collection not found");
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        }
        if (!isAdmin && !username.equals(collection.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
        collectionDao.deleteCollection(id);
    }

    @GetMapping("/{id}/games")
    public List<Game> getGamesInCollection(@PathVariable int id, Authentication authentication) {
        Collection collection = collectionDao.getCollectionById(id);
        if (collection == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Collection not found");
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        }
        if (!isAdmin && !collection.isPublic() && !username.equals(collection.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        return collectionDao.getGamesInCollection(id, username, isAdmin);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/{id}/games/{gameId}")
    public void addGameToCollection(@PathVariable int id, @PathVariable int gameId, Authentication authentication) {
        Collection collection = collectionDao.getCollectionById(id);
        if (collection == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Collection not found");
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        }
        if (!isAdmin && !username.equals(collection.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
        Game game = gameDao.getGameById(gameId);
        if (game == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Game not found");
        }
        if (!isAdmin && !game.isPublic() && !username.equals(game.getUsername())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }
        try {
            collectionDao.addGameToCollection(id, gameId);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Game already in collection"
            );
        }
    }

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}/games/{gameId}")
    public void removeGameFromCollection(@PathVariable int id, @PathVariable int gameId, Authentication authentication) {
        Collection collection = collectionDao.getCollectionById(id);
        if (collection == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,"Collection not found");
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        } if (!isAdmin && !username.equals(collection.getUsername())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied");
        }
        int rowsAffected = collectionDao.removeGameFromCollection(id, gameId);
        if (rowsAffected == 0) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Game not found in collection");
        }
    }
}
