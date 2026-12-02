import React from "react";
import { Routes, Route, NavLink, useNavigate, useLocation, Navigate } from "react-router-dom";
import Home from "./pages/Home.jsx";
import Login from "./pages/Login.jsx";
import Games from "./pages/Games.jsx";
import Collections from "./pages/Collections.jsx";

function App() {
  const navigate = useNavigate();
  useLocation();
  const isLoggedIn = sessionStorage.getItem("token") !== null;

  function handleLogout() {
    sessionStorage.removeItem("token");
    sessionStorage.removeItem("username");
    sessionStorage.removeItem("roles");
    navigate("/login");
  }

  return (
    <div>
      <nav className="navbar navbar-expand-lg navbar-dark bg-dark sticky-top">
        <NavLink to="/" className="navbar-brand ms-4">GameVault</NavLink>
        <NavLink to="/" className="nav-link text-light mx-2">Home</NavLink>
        <NavLink to="/games" className="nav-link text-light mx-2">Games</NavLink>
        <NavLink to="/collections" className="nav-link text-light mx-2">Collections</NavLink>
        {isLoggedIn ? ( 
          <button type="button" className="btn btn-outline-light mx-2"
          onClick={handleLogout}>Logout</button>) :
          (<NavLink to="/login" className="nav-link text-light mx-2">Login</NavLink>)
        }
      </nav>
      <Routes>
        <Route path="/" element={<Home />}/>
        <Route path="/login" element={<Login />}/>
        <Route path="/games" element={isLoggedIn ? <Games /> : <Navigate to="/login" replace/>}/>
        <Route path="/collections" element={ isLoggedIn ? <Collections /> : <Navigate to="/login" replace/>}/>
      </Routes>
      <hr />
    </div>
  );
}

export default App;
