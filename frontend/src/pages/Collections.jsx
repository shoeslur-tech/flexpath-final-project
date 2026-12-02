import React, { useState, useEffect } from "react";
import CollectionCard from "../components/CollectionCard";
import CollectionForm from "../components/CollectionForm";

function Collections() {
    const [collections, setCollections] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [name, setName] = useState("");
    const [description, setDescription] = useState("");
    const [sortBy, setSortBy] = useState("name");
    const [sortDirection, setSortDirection] = useState("asc");
    const [editingCollection, setEditingCollection] = useState(null);

    async function fetchCollections() {
        setLoading(true);
        setError("");
        const apiToken = sessionStorage.getItem("token");

        const params = new URLSearchParams({
            name: name,
            description: description,
            sortBy: sortBy,
            sortDirection: sortDirection
        });

        try {
            const response = await fetch(`/api/collections?${params.toString()}`, {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${apiToken}`
                }
            })
            if (!response.ok) {
                throw new Error("Could not find collections.");
            } const data = await response.json();
            setCollections(data);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false)
        }
    }

    function handleSearch(event) {
        event.preventDefault();
        fetchCollections();
    }

    function handleEdit(collection) {
        console.log(collection)
        setEditingCollection(collection);
    };

    function handleCollectionSaved() {
        setEditingCollection(null)
        fetchCollections();
    }

    async function handleDelete(id) {
        if (!window.confirm("Remove this collection?")) {
            return;
        }
        const apiToken = sessionStorage.getItem("token");

        try {
        const response = await fetch(`/api/collections/${id}`, {
            method: "DELETE",
            headers: {
                "Authorization": `Bearer ${apiToken}`
            }
        });
        if (!response.ok) {
            throw new Error("Request failed");
        } fetchCollections();
        } catch (err) {
            setError(err.message);
        }
    }

    useEffect(() => {
        fetchCollections();
    }, []);

    return (
        <div>
            <h1>Game Collections</h1>
            <p>Create, organize, and share your collections</p>
            <form onSubmit={handleSearch}>
                <label>Name</label>
                <input type="text" className="form-control"
                    value={name}
                    onChange={(event) => setName(event.target.value)}
                    placeholder="Search by name" />
                <label>Description</label>
                <input type="text" className="form-control"
                    value={description}
                    onChange={(event) => setDescription(event.target.value)}
                    placeholder="Search by description" />
                <label>Sort by</label>
                <select className="form-select"
                value = {sortBy}
                onChange={(event) => setSortBy(event.target.value)}>
                    <option value="name">Name</option>
                    <option value="createdAt">Date Created</option>
                </select>
                <label>Sort Direction</label>
                <select className="form-select"
                value = {sortDirection}
                onChange={(event) => setSortDirection(event.target.value)}>
                    <option value="asc">Ascending</option>
                    <option value="desc">Descending</option>
                </select>
                <button type="submit" className="btn btn-primary mt-3">
                    Search Collections
                </button>
            </form>
            <CollectionForm onCollectionSaved={handleCollectionSaved} editingCollection={editingCollection} key={editingCollection?.id ?? "new"}/>
            {error && <p className="text-danger">{error}</p>}
            {loading && <p className="">Loading collections...</p>}
            {!loading && !error && collections.length === 0 && (
                <p>No Collections Found</p>
            )}
            {collections.map((collection) => (
                <CollectionCard key={collection.id} collection={collection} onEdit={handleEdit} onDelete={handleDelete} />
            ))}
        </div>
    );
}

export default Collections;