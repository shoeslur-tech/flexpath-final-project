package org.example.controllers;

import org.example.daos.GameDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RequestBody;

import org.example.models.Game;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/games")
@PreAuthorize("isAuthenticated()")
public class GameController {
    @Autowired 
    private GameDao gameDao;

    @GetMapping 
    public List<Game> getGames(
        @RequestParam(required = false) String title,
        @RequestParam(required = false) String genre,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortDirection,
        Authentication authentication
    ) {
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if("ADMIN".equals(authority.getAuthority())) {
                isAdmin = true;
            }
        }
        return gameDao.searchGames(title, genre, sortBy, sortDirection, username, isAdmin);
    }

    @GetMapping("/{id}")
    public Game getGame(@PathVariable int id, Authentication authentication) {
        Game game = gameDao.getGameById(id);
        if (game == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Game not found"
            );
        } 
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        } if(!isAdmin && !game.isPublic() && !username.equals(game.getUsername())){
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied"
            );
        }

        return game;
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public Game create(@RequestBody Game game, Authentication authentication) {
        String username = authentication.getName();
        game.setUsername(username);
        return gameDao.createGame(game);
    }  

    @PutMapping("/{id}")
    public Game updateGame(@PathVariable int id, @RequestBody Game game, Authentication authentication) {
        Game existingGame = gameDao.getGameById(id);
        if (existingGame == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Game not Found"
            );
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        } if (!isAdmin && !username.equals(existingGame.getUsername())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied"
            );
        }
        game.setId(id);
        return gameDao.updateGame(game);
    } 

    @ResponseStatus(HttpStatus.NO_CONTENT)
    @DeleteMapping("/{id}")
    public void deleteGame(@PathVariable int id, Authentication authentication) {
        Game game = gameDao.getGameById(id);
        if (game == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Game not found"
            );
        }
        String username = authentication.getName();
        boolean isAdmin = false;

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if("ADMIN".equals(authority.getAuthority()))
                isAdmin = true;
        } if (!isAdmin && !username.equals(game.getUsername())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Access denied"
            );
        }
        gameDao.deleteGame(id);
    }
}
