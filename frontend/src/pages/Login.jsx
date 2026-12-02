
import { useState } from "react";
import api from "../services/api";

function Login({ onLogin }) {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();
        setError("");
        setLoading(true);

        try {
            const response = await api.post("/auth/login", {
                username,
                password
            });

            const { token, role } = response.data;

            localStorage.setItem("token", token);
            localStorage.setItem("role", role);
            localStorage.setItem("username", username);

            onLogin(role);
        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Invalid username or password"
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">
            <div className="login-card">
                <div className="login-icon">🏥</div>

                <h1>Hospital Queue</h1>
                <p className="subtitle">Management System</p>

                <form onSubmit={handleLogin}>
                    <label>Username</label>
                    <input
                        type="text"
                        placeholder="Enter username"
                        value={username}
                        onChange={(e) => setUsername(e.target.value)}
                        required
                    />

                    <label>Password</label>
                    <input
                        type="password"
                        placeholder="Enter password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                    />

                    {error && <p className="error">{error}</p>}

                    <button type="submit" disabled={loading}>
                        {loading ? "Logging in..." : "Login"}
                    </button>
                </form>

                {/*<div className="login-demo">*/}
                {/*    <p><b>Front Desk:</b> frontdesk / front123</p>*/}
                {/*    <p><b>Doctor:</b> doctor1 / doctor123</p>*/}
                {/*</div>*/}

                <a href="/?screen=public" className="public-link">
                    View Public Queue
                </a>
            </div>
        </div>
    );
}

export default Login;
