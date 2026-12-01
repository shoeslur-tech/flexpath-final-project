package org.example.models;

public class Game {
    /*
    id
     */
    private int id;
    /*
    title
    */
    private String title;
    /*
    genre
    */
    private String genre;
    /*
    platform
    */
    private String platform;
    /*
    release_year
    */
    private int releaseYear;
    /*
    copies_sold
    */
    private Integer copiesSold;
    /*
    username
    */
    private String username;
    /*
    is_public
    */
    private boolean isPublic;

    public Game(int id, String title, String genre, String platform, 
                int releaseYear, Integer copiesSold, String username, boolean isPublic) {
                    this.id = id;
                    this.title = title;
                    this.genre = genre;
                    this.platform = platform;
                    this.releaseYear = releaseYear;
                    this.copiesSold = copiesSold;
                    this.username = username;
                    this.isPublic = isPublic;
                }
    public Game() {}

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }
    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getPlatform() {
        return platform;
    }
    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public int getReleaseYear() {
        return releaseYear;
    }
    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public Integer getCopiesSold() {
        return copiesSold;
    }
    public void setCopiesSold(Integer copiesSold) {
        this.copiesSold = copiesSold;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isPublic() {
        return isPublic;
    }
    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
    }
}
