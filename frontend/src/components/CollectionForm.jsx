import React, { useState } from "react";

function CollectionForm({ onCollectionSaved, editingCollection }) {
    console.log(editingCollection);
    const [name, setName] = useState(editingCollection?.name ?? "");
    const [description, setDescription] = useState(editingCollection?.description ?? "");
    const [isPublic, setIsPublic] = useState(editingCollection?.public ?? false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    async function handleSubmit(event) {
        event.preventDefault();

        setError("");
        setLoading(true);
        const apiToken = sessionStorage.getItem("token");
        const newCollection = {
            name: name,
            description: description,
            public: isPublic
        };
        const method = editingCollection ? "PUT" : "POST";
        const url = editingCollection ? `/api/collections/${editingCollection.id}` : "/api/collections";
        try {
            const response = await fetch(`${url}`, {
                method: method,
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${apiToken}`
                },
                body: JSON.stringify(newCollection)
            });
            if (!response.ok) {
                throw new Error("Could not save collection");
            } 
            onCollectionSaved();
            setName("");
            setDescription("");
            setIsPublic(false);
        } catch (err) {
            setError(err.message);
        } finally {
            setLoading(false)
        }
    }
    return (
        <div>
            <h1>{editingCollection ? "Edit Collection" : "Add Collection"}</h1>
            {error && <p className="text-danger">{error}</p>}
            <form onSubmit={handleSubmit}>
                <label>Name</label>
                <input type="text" className="form-control" required
                    value={name} onChange={(event) => setName(event.target.value)} />
                <label>Description</label>
                <input type="text" className="form-control"
                    value={description} onChange={(event) => setDescription(event.target.value)} />
                <label>Make Collection Public</label>
                <input type="checkbox" className="form-check-input" checked={isPublic}
                    onChange={(event) => setIsPublic(event.target.checked)} />
                <button type="submit" className="btn btn-primary mt-3" disabled={loading}>{editingCollection ? "Save Changes" : "Add Collection"}</button>
            </form>
        </div>
    );
}

export default CollectionForm;