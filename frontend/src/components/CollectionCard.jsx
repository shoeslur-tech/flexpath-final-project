import React, { useState } from "react";

function CollectionCard({ collection, onEdit, onDelete }) {
    const currentUsername = sessionStorage.getItem("username");
    const isOwner = currentUsername === collection.username;
    const roles = JSON.parse(sessionStorage.getItem("roles") ?? "[]");
    const isAdmin = roles.includes("ADMIN");
    const canManage = isOwner || isAdmin;
    const [showGames, setShowGames] = useState(false);
    const [collectionGames, setCollectionGames] = useState([]);
    const [availableGames, setAvailableGames] = useState([]);
    const [selectedGameId, setSelectedGameId] = useState("");
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    async function fetchCollectionGames() {
        setLoading(true);
        setError("");
        const apiToken = sessionStorage.getItem("token");

        try {
            const response = await fetch(`/api/collections/${collection.id}/games`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${apiToken}`
                }
            })
            if (!response.ok) {
                throw new Error("Could not load collection games");
            } const data = await response.json();
            setCollectionGames(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false)
        }
    }

    async function fetchAvailableGames() {
        const apiToken = sessionStorage.getItem("token");

        try {
            const response = await fetch(`/api/games`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${apiToken}`
                }
            })
            if (!response.ok) {
                throw new Error("Could not load available games");
            } const data = await response.json();
            setAvailableGames(data);
        } catch (err) {
            setError(err.message);
        }
    }

    async function handleToggleGames() {
        if (!showGames) {
            await fetchCollectionGames();
            if (canManage) {
                await fetchAvailableGames();
            }
        } setShowGames(!showGames);
    }

    async function handleAddGame() {
        if (selectedGameId === "") {
            return;
        } 
        setLoading(true);
        setError("");

        const apiToken = sessionStorage.getItem("token");

        try {
            const response = await fetch(`/api/collections/${collection.id}/games/${selectedGameId}`, {
                method: "POST",
                headers: {
                    "Authorization": `Bearer ${apiToken}`
                }
            })
            if (!response.ok) {
                throw new Error("Could not add game to collection");
            } setSelectedGameId("")
            await fetchCollectionGames();
        } catch (err) {
                setError(err.message);
        } finally {
            setLoading(false);
        }
    }


    async function handleRemoveGame(gameId) {
        setLoading(true);
        setError("");
        const apiToken = sessionStorage.getItem("token");

        try {
            const response = await fetch(`/api/collections/${collection.id}/games/${gameId}`, {
                method: "DELETE",
                headers: {
                    "Authorization": `Bearer ${apiToken}`
                }
            })
            if (!response.ok) {
                throw new Error("Could not remove game from collection")
            } await fetchCollectionGames();
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false);
        }
    }

    const filteredGames = availableGames.filter(game =>
        !collectionGames.some(existingGame =>
            existingGame.id === game.id
        )
    )

    return (
        <div className="card mb-3">
            <div className="card-body">
                <h5 className="card-title">{collection.name}</h5>
                <p className="card-text">Description: {collection.description}</p>
                <p className="card-text">Owner: {collection.username}</p>
                <p className="card-text">Visibility: {collection.public ? "Public" : "Private"}</p>
                <p className="card-text">Date Created: {collection.createdAt}</p>
                {canManage && (
                    <>
                        <button type="button" className="btn btn-warning" onClick={() => onEdit(collection)}>
                            Edit</button>
                        <button type="button" className="btn btn-danger ms-2"
                            onClick={() => onDelete(collection.id)}>Delete</button>
                    </>
                )}
                <button type="button" className="btn btn-primary ms-2"
                    onClick={handleToggleGames}
                    disabled={loading}>{showGames ? "Hide Games" : "Show Games"}</button>
                {showGames && (
                    <div className="mt-3">
                        <h6>Games in Collection</h6>
                        {error && <p className="text-danger">{error}</p>}
                        {!loading && !error && collectionGames.length === 0 && (
                            <p>No games in this collection</p>
                        )}
                        {collectionGames.map(game => (
                            <div key={game.id}>
                            <p>{game.title}</p>
                            {canManage && (
                                <button type="button" className="btn btn-danger  btn-sm ms-2"
                                        onClick={() => handleRemoveGame(game.id)}
                                        disabled={loading}>Remove</button>
                            )}
                            </div>
                        ))}
                        {canManage && (
                            <div className="mt-3">
                                <h6>Add a Game</h6>
                                <select className="form-select" value={selectedGameId}
                                    onChange={(e) => setSelectedGameId(e.target.value)}>
                                    <option value="">Select a game</option>
                                    {filteredGames.map(game => (
                                        <option key={game.id} value={game.id}>
                                            {game.title}
                                        </option>
                                    ))}
                                </select>
                                <button type="button" className="btn btn-success mt-2"
                                        onClick={handleAddGame}
                                        disabled={loading || selectedGameId === ""}>
                                            Add Game
                                </button>
                            </div>
                        )}
                    </div>
                )}
        </div>
       </div> )
}

export default CollectionCard;