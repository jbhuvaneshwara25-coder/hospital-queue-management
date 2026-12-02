
import { useEffect, useState } from "react";
import api from "../services/api";

function FrontDesk() {
    const [doctors, setDoctors] = useState([]);
    const [patients, setPatients] = useState([]);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    const [form, setForm] = useState({
        name: "",
        age: "",
        mobile: "",
        doctorId: ""
    });

    const loadDoctors = async () => {
        try {
            const response = await api.get("/doctors");
            setDoctors(response.data);
        } catch (err) {
            setError("Unable to load doctors");
        }
    };

    const loadHistory = async () => {
        try {
            const response = await api.get(
                "/patients/history?page=0&size=20"
            );
            setPatients(response.data.content || []);
        } catch (err) {
            setError("Unable to load patient history");
        }
    };

    useEffect(() => {
        loadDoctors();
        loadHistory();
    }, []);

    const handleChange = (e) => {
        setForm({
            ...form,
            [e.target.name]: e.target.value
        });
    };

    const registerPatient = async (e) => {
        e.preventDefault();

        setMessage("");
        setError("");
        setLoading(true);

        try {
            const response = await api.post("/patients", {
                name: form.name,
                age: Number(form.age),
                mobile: form.mobile,
                doctorId: Number(form.doctorId)
            });

            const data = response.data;

            setMessage(
                `Patient registered successfully! Queue Number: ${data.queueNumber}`
            );

            setForm({
                name: "",
                age: "",
                mobile: "",
                doctorId: ""
            });

            loadHistory();
        } catch (err) {
            const data = err.response?.data;

            setError(
                typeof data === "string"
                    ? data
                    : data?.message || "Patient registration failed"
            );
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="dashboard">
            <div className="page-heading">
                <div>
                    <h1>Front Desk Dashboard</h1>
                    <p>Register patients and manage appointments</p>
                </div>
            </div>

            <div className="content-grid">
                <div className="panel">
                    <h2>Register New Patient</h2>

                    <form onSubmit={registerPatient}>
                        <label>Patient Name</label>
                        <input
                            name="name"
                            placeholder="Enter patient name"
                            value={form.name}
                            onChange={handleChange}
                            required
                        />

                        <label>Age</label>
                        <input
                            name="age"
                            type="number"
                            min="1"
                            max="120"
                            placeholder="Enter age"
                            value={form.age}
                            onChange={handleChange}
                            required
                        />

                        <label>Mobile Number</label>
                        <input
                            name="mobile"
                            type="tel"
                            maxLength="10"
                            placeholder="10 digit mobile number"
                            value={form.mobile}
                            onChange={handleChange}
                            required
                        />

                        <label>Select Doctor</label>
                        <select
                            name="doctorId"
                            value={form.doctorId}
                            onChange={handleChange}
                            required
                        >
                            <option value="">Choose doctor</option>

                            {doctors.map((doctor) => (
                                <option key={doctor.id} value={doctor.id}>
                                    {doctor.name}
                                </option>
                            ))}
                        </select>

                        <button type="submit" disabled={loading}>
                            {loading ? "Registering..." : "Register Patient"}
                        </button>
                    </form>

                    {message && (
                        <p className="success">{message}</p>
                    )}

                    {error && (
                        <p className="error">{error}</p>
                    )}
                </div>

                <div className="panel">
                    <h2>Available Doctors</h2>

                    {doctors.length === 0 ? (
                        <p>No doctors available</p>
                    ) : (
                        doctors.map((doctor) => (
                            <div className="doctor-card" key={doctor.id}>
                                <div className="doctor-avatar">👨‍⚕️</div>
                                <div>
                                    <b>{doctor.name}</b>
                                    <p>Doctor ID: {doctor.id}</p>
                                </div>
                            </div>
                        ))
                    )}
                </div>
            </div>

            <div className="panel history-panel">
                <div className="section-heading">
                    <h2>Today's Patient History</h2>
                    <button
                        className="secondary-button"
                        onClick={loadHistory}
                    >
                        Refresh
                    </button>
                </div>

                <div className="table-wrapper">
                    <table>
                        <thead>
                        <tr>
                            <th>Queue</th>
                            <th>Patient</th>
                            <th>Doctor</th>
                            <th>Status</th>
                            <th>Registered At</th>
                        </tr>
                        </thead>

                        <tbody>
                        {patients.map((patient, index) => (
                            <tr key={patient.patientId + "-" + index}>
                                <td>#{patient.queueNumber}</td>
                                <td>{patient.patientName}</td>
                                <td>{patient.doctorName}</td>
                                <td>
                                        <span className={`status ${patient.status?.toLowerCase()}`}>
                                            {patient.status}
                                        </span>
                                </td>
                                <td>
                                    {patient.registeredAt
                                        ? new Date(patient.registeredAt).toLocaleTimeString()
                                        : "-"}
                                </td>
                            </tr>
                        ))}

                        {patients.length === 0 && (
                            <tr>
                                <td colSpan="5">No patients registered today</td>
                            </tr>
                        )}
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    );
}

export default FrontDesk;
