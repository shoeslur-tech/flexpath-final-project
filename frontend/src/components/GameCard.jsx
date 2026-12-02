import React from "react";

function GameCard({ game, onEdit, onDelete }) {
    const currentUsername = sessionStorage.getItem("username");
    const isOwner = currentUsername === game.username;
    const roles = JSON.parse(sessionStorage.getItem("roles") ?? "[]");
    const isAdmin = roles.includes("ADMIN");
    const canManage = isOwner || isAdmin;
    return (
        <div className="card mb-3">
            <div className="card-body">
                <h5 className="card-title">{game.title}</h5>
                <p className="card-text">Genre: {game.genre}</p>
                <p className="card-text">Platform: {game.platform}</p>
                <p className="card-text">Release Year: {game.releaseYear}</p>
                <p className="card-text">Copies Sold: {game.copiesSold}</p>
                <p className="card-text">Owner: {game.username}</p>
                <p className="card-text">Visibility: {game.public ? "Public" : "Private"}</p>
                {canManage && (
                    <>
                    <button type="button" className="btn btn-warning" onClick={() => onEdit(game)}>
                    Edit</button>
                <button type="button" className="btn btn-danger ms-2"
                        onClick={() => onDelete(game.id)}>Delete</button>
                    </>
                )}
            </div>
        </div>
    )
}


export default GameCard;