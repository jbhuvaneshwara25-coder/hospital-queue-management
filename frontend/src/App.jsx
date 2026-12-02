
import { useState } from "react";
import Login from "./pages/Login";
import FrontDesk from "./pages/FrontDesk";
import DoctorDashboard from "./pages/DoctorDashboard";
import PublicQueue from "./pages/PublicQueue";
import "./App.css";

function App() {
  const isPublicScreen =
      new URLSearchParams(window.location.search).get("screen") === "public";

  const [role, setRole] = useState(
      localStorage.getItem("role")
  );

  const handleLogout = () => {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("username");
    setRole(null);
  };

  if (isPublicScreen) {
    return <PublicQueue />;
  }

  if (!role) {
    return <Login onLogin={setRole} />;
  }

  return (
      <>
        <nav className="navbar">
          <h2>🏥 Hospital Queue</h2>

          <div className="nav-right">
                    <span>
                        {localStorage.getItem("username")}
                    </span>

            <button onClick={handleLogout}>
              Logout
            </button>
          </div>
        </nav>

        {role === "FRONT_DESK" && <FrontDesk />}

        {role === "DOCTOR" && <DoctorDashboard />}

        {role !== "FRONT_DESK" && role !== "DOCTOR" && (
            <div className="dashboard">
              <h2>Invalid user role</h2>
              <button onClick={handleLogout}>Login Again</button>
            </div>
        )}
      </>
  );
}

export default App;
