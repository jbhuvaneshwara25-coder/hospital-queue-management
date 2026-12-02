
import { useEffect, useState } from "react";
import api from "../services/api";

function PublicQueue() {
    const [doctors, setDoctors] = useState([]);
    const [error, setError] = useState("");

    const loadPublicQueue = async () => {
        try {
            const response = await api.get("/public/queue");
            setDoctors(response.data);
            setError("");
        } catch (err) {
            setError("Unable to load public queue");
        }
    };

    useEffect(() => {
        loadPublicQueue();

        const interval = setInterval(loadPublicQueue, 5000);

        return () => clearInterval(interval);
    }, []);

    return (
        <div className="public-page">
            <header className="public-header">
                <div>
                    <h1>🏥 Hospital Queue Status</h1>
                    <p>Live patient queue information</p>
                </div>

                <a href="/">Staff Login</a>
            </header>

            <div className="public-content">
                <h2>Doctor Queue Status</h2>
                <p className="muted">
                    Automatically updates every 5 seconds
                </p>

                {error && <p className="error">{error}</p>}

                <div className="public-grid">
                    {doctors.map((doctor, index) => (
                        <div className="public-card" key={index}>
                            <h2>👨‍⚕️ {doctor.doctorName}</h2>

                            <div className="current-number">
                                <p>Currently Consulting</p>
                                <h1>
                                    {doctor.currentNumber
                                        ? `#${doctor.currentNumber}`
                                        : "Not started"}
                                </h1>
                            </div>

                            <h3>Next Patients</h3>

                            <div className="next-numbers">
                                {doctor.nextNumbers?.length > 0 ? (
                                    doctor.nextNumbers.map((number) => (
                                        <span key={number}>
                                            #{number}
                                        </span>
                                    ))
                                ) : (
                                    <p>No patients waiting</p>
                                )}
                            </div>
                        </div>
                    ))}
                </div>

                {doctors.length === 0 && !error && (
                    <p>Loading queue information...</p>
                )}
            </div>
        </div>
    );
}

export default PublicQueue;
