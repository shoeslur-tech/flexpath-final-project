import React, { useState } from "react";
import { useNavigate } from "react-router-dom";

function Login() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);
    const navigate = useNavigate();

    async function handleLogin(event) {
        event.preventDefault();

        setError("");
        setLoading(true)
        try {
            const response = await fetch("/auth/login", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });
            if (!response.ok) {
                throw new Error("Invalid username or password");
            } const data = await response.json();
            const token = data.accessToken.token;
            const rolesResponse = await fetch("/api/profile/roles", {
                method: "GET",
                headers: {
                    "Authorization": `Bearer ${token}`
            }});
            if (!rolesResponse.ok) {
                throw new Error("Could not fetch");
            } const roles = await rolesResponse.json();
            sessionStorage.setItem("roles", JSON.stringify(roles));
            sessionStorage.setItem("token", token);
            sessionStorage.setItem("username", username);
         navigate("/games");
    } catch (err) {
        setError(err.message);
    } finally {
        setLoading(false)
    }
}

return (
    <div>
        <h1>Welcome to GameVault</h1>
        <p>Login to GameVault</p>
        {error && <p className="text-danger">{error}</p>}
        <form onSubmit={handleLogin}>
            <label>Username</label>
            <input type="text" className="form-control" required
                value={username} onChange={(event) => setUsername(event.target.value)} />
            <label>Password</label>
            <input type="password" className="form-control" required
                value={password} onChange={(event) => setPassword(event.target.value)} />
            <button type="submit" className="btn btn-primary mt-3" disabled={loading}>Login</button>
        </form>
    </div>
);
}

export default Login;