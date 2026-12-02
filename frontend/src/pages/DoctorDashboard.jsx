
import { useEffect, useState } from "react";
import api from "../services/api";

function DoctorDashboard() {

    const [queue, setQueue] = useState([]);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const currentPatient = queue.find(
        (item) => item.status === "CALLED"
    );

    const waitingPatients = queue.filter(
        (item) => item.status === "WAITING"
    );

    const loadQueue = async () => {
        try {
            const response = await api.get("/queues/my-queue");
            setQueue(response.data);
            setError("");
        } catch (err) {
            setError("Unable to load your queue");
        }
    };

    useEffect(() => {
        loadQueue();
    }, []);

    const callNext = async () => {

        setMessage("");
        setError("");
        setLoading(true);

        try {
            const response = await api.post("/queues/call-next");

            setMessage(
                `Now calling Queue #${response.data.queueNumber}`
            );

            await loadQueue();

        } catch (err) {

            setError(
                err.response?.data?.message ||
                (typeof err.response?.data === "string"
                    ? err.response.data
                    : "Unable to call next patient")
            );

            await loadQueue();

        } finally {
            setLoading(false);
        }
    };

    const markDone = async () => {

        if (!currentPatient) return;

        setMessage("");
        setError("");

        try {
            await api.post(
                `/queues/${currentPatient.queueId}/done`
            );

            setMessage("Patient marked as completed");

            await loadQueue();

        } catch (err) {
            setError(
                err.response?.data?.message ||
                "Unable to complete patient"
            );
        }
    };

    return (
        <div className="dashboard">

            <div className="page-heading">
                <div>
                    <h1>Doctor Dashboard</h1>
                    <p>Manage your patient queue</p>
                </div>

                <button
                    onClick={loadQueue}
                    className="secondary-button"
                >
                    Refresh Queue
                </button>
            </div>

            {message && (
                <p className="success">{message}</p>
            )}

            {error && (
                <p className="error">{error}</p>
            )}

            <div className="stats-grid">

                <div className="stat-card">
                    <p>Waiting Patients</p>
                    <h2>{waitingPatients.length}</h2>
                </div>

                <div className="stat-card">
                    <p>Current Patient</p>
                    <h2>
                        {currentPatient
                            ? `#${currentPatient.queueNumber}`
                            : "None"}
                    </h2>
                </div>

            </div>

            <div className="panel current-panel">

                <h2>Current Patient</h2>

                {currentPatient ? (

                    <div className="current-patient">

                        <div>
                            <p className="muted">
                                Queue Number
                            </p>

                            <h1>
                                #{currentPatient.queueNumber}
                            </h1>

                            <h3>
                                {currentPatient.patientName}
                            </h3>

                            <p>Age: {currentPatient.age}</p>

                            <p>Mobile: {currentPatient.mobile}</p>

                            <p>Status: {currentPatient.status}</p>
                        </div>

                        <button
                            className="done-button"
                            onClick={markDone}
                        >
                            Mark as Done
                        </button>

                    </div>

                ) : (

                    <p>No patient is currently being attended.</p>

                )}

                <button
                    onClick={callNext}
                    disabled={
                        loading ||
                        Boolean(currentPatient) ||
                        waitingPatients.length === 0
                    }
                >
                    {loading
                        ? "Calling..."
                        : "Call Next Patient"}
                </button>

            </div>

            <div className="panel">

                <h2>My Waiting Queue</h2>

                <div className="table-wrapper">

                    <table>

                        <thead>
                        <tr>
                            <th>Queue No.</th>
                            <th>Patient Name</th>
                            <th>Age</th>
                            <th>Status</th>
                        </tr>
                        </thead>

                        <tbody>

                        {waitingPatients.map((patient) => (

                            <tr key={patient.queueId}>
                                <td>#{patient.queueNumber}</td>
                                <td>{patient.patientName}</td>
                                <td>{patient.age}</td>
                                <td>
                                        <span className="status waiting">
                                            {patient.status}
                                        </span>
                                </td>
                            </tr>

                        ))}

                        {waitingPatients.length === 0 && (
                            <tr>
                                <td colSpan="4">
                                    No waiting patients
                                </td>
                            </tr>
                        )}

                        </tbody>

                    </table>

                </div>

            </div>

        </div>
    );
}

export default DoctorDashboard;
