import React, { useState, useEffect } from "react";
import GameCard from "../components/GameCard";
import GameForm from "../components/GameForm";

function Games() {
    const [games, setGames] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [title, setTitle] = useState("");
    const [genre, setGenre] = useState("");
    const [sortBy, setSortBy] = useState("title");
    const [sortDirection, setSortDirection] = useState("asc");
    const [editingGame, setEditingGame] =useState(null);

    async function fetchGames() {
        setLoading(true);
        setError("");
        const apiToken = sessionStorage.getItem("token");

        const params = new URLSearchParams({
            title: title,
            genre: genre,
            sortBy: sortBy,
            sortDirection: sortDirection
        });

        try {
            const response = await fetch(`/api/games?${params.toString()}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${apiToken}`
                }
            })
            if (!response.ok) {
                throw new Error("Could not find games.");
            } const data = await response.json();
            setGames(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false)
        }
    }

    function handleSearch(event) {
        event.preventDefault();
        fetchGames();
    }

    function handleEdit(game) {
        console.log(game)
        setEditingGame(game);
    };

    function handleGameSaved() {
        setEditingGame(null)
        fetchGames();
    }

    async function handleDelete(id) {
        if (!window.confirm("Remove this game?")) {
            return;
        }
        const apiToken = sessionStorage.getItem("token");

        try {
        const response = await fetch(`/api/games/${id}`, {
            method: "DELETE",
            headers: {
                "Authorization": `Bearer ${apiToken}`
            }
        });
        if (!response.ok) {
            throw new Error("Request failed");
        } fetchGames();
        } catch (err) {
            setError(err.message);
        }
    }

    useEffect(() => {
        fetchGames();
    }, []);

    return (
        <div>
            <h1>Video Game Library</h1>
            <p>Browse, search, and manage your video games.</p>
            <form onSubmit={handleSearch}>
                <label>Title</label>
                <input type="text" className="form-control"
                    value={title}
                    onChange={(event) => setTitle(event.target.value)}
                    placeholder="Search by title" />
                <label>Genre</label>
                <input type="text" className="form-control"
                    value={genre}
                    onChange={(event) => setGenre(event.target.value)}
                    placeholder="Search by genre" />
                <label>Sort by</label>
                <select className="form-select"
                value = {sortBy}
                onChange={(event) => setSortBy(event.target.value)}>
                    <option value="title">Title</option>
                    <option value="releaseYear">Release Year</option>
                </select>
                <label>Sort Direction</label>
                <select className="form-select"
                value = {sortDirection}
                onChange={(event) => setSortDirection(event.target.value)}>
                    <option value="asc">Ascending</option>
                    <option value="desc">Descending</option>
                </select>
                <button type="submit" className="btn btn-primary mt-3">
                    Search Games
                </button>
            </form>
            <GameForm onGameSaved={handleGameSaved} editingGame={editingGame} key={editingGame?.id ?? "new"}/>
            {error && <p className="text-danger">{error}</p>}
            {loading && <p className="">Loading games...</p>}
            {!loading && !error && games.length === 0 && (
                <p>No Games Found</p>
            )}
            {games.map((game) => (
                <GameCard key={game.id} game={game} onEdit={handleEdit} onDelete={handleDelete} />
            ))}
        </div>
    );
}

export default Games;