import React, { useState } from "react";

function GameForm({ onGameSaved, editingGame }) {
    console.log(editingGame);
    const [title, setTitle] = useState(editingGame?.title ?? "");
    const [genre, setGenre] = useState(editingGame?.genre ?? "");
    const [platform, setPlatform] = useState(editingGame?.platform ?? "");
    const [releaseYear, setReleaseYear] = useState(editingGame?.releaseYear ?? "");
    const [copiesSold, setCopiesSold] = useState(editingGame?.copiesSold ?? "");
    const [isPublic, setIsPublic] = useState(editingGame?.public ?? false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    async function handleSubmit(event) {
        event.preventDefault();

        setError("");
        setLoading(true);
        const apiToken = sessionStorage.getItem("token");
        const newGame = {
            title: title,
            genre: genre,
            platform: platform,
            releaseYear: Number(releaseYear),
            copiesSold: copiesSold === "" ? null : Number(copiesSold),
            public: isPublic
        };
        const method = editingGame ? "PUT" : "POST";
        const url = editingGame ? `/api/games/${editingGame.id}` : "/api/games";
        try {
            const response = await fetch(`${url}`, {
                method: method,
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${apiToken}`
                },
                body: JSON.stringify(newGame)
            });
            if (!response.ok) {
                throw new Error("Could not create game");
            } const data = await response.json();
            onGameSaved();
            setTitle("");
            setGenre("");
            setPlatform("");
            setReleaseYear("");
            setCopiesSold("");
            setIsPublic(false);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false)
        }
    }
    return (
        <div>
            <h1>{editingGame ? "Edit Game" : "Add Game"}</h1>
            {error && <p className="text-danger">{error}</p>}
            <form onSubmit={handleSubmit}>
                <label>Title</label>
                <input type="text" className="form-control" required
                    value={title} onChange={(event) => setTitle(event.target.value)} />
                <label>Genre</label>
                <input type="text" className="form-control" required
                    value={genre} onChange={(event) => setGenre(event.target.value)} />
                <label>Platform</label>
                <input type="text" className="form-control" required
                    value={platform} onChange={(event) => setPlatform(event.target.value)} />
                <label>Release Year</label>
                <input type="number" className="form-control" required
                    value={releaseYear} onChange={(event) => setReleaseYear(event.target.value)} />
                <label>Copies Sold</label>
                <input type="number" className="form-control"
                    value={copiesSold} onChange={(event) => setCopiesSold(event.target.value)} />
                <label>Make Game Public</label>
                <input type="checkbox" className="form-check-input" checked={isPublic}
                    onChange={(event) => setIsPublic(event.target.checked)} />
                <button type="submit" className="btn btn-primary mt-3" disabled={loading}>{editingGame ? "Save Changes" : "Add Game"}</button>
            </form>
        </div>
    );
}

export default GameForm;