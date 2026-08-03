import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { login } from "../api/authApi";

import logger from "../utils/logger";

export default function Login() {

    const navigate = useNavigate();

    const [email, setEmail] = useState("jeevakl@gmail.com");
    const [password, setPassword] = useState("Password@123");

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleSubmit = async (event) => {

        event.preventDefault();

        setLoading(true);
        setError("");

        logger.info("[Login] Login requested.");

        try {

            const loginResponse = await login({
                email,
                password
            });

            logger.info("[Login] Login successful.");

            localStorage.setItem("token", loginResponse.accessToken);

            navigate("/search");


        } catch (err) {

            logger.error("[Login] Login failed.", error);

            if (err.response?.data?.message) {
                setError(err.response.data.message);
            } else {
                setError("Invalid email or password.");
            }

        } finally {
            logger.debug("[LoginPage] Login request completed.");
            setLoading(false);
        }
    };

    return (

        <div>

            <h1>Music Streaming</h1>

            <form onSubmit={handleSubmit}>

                <div>
                    <label>Email</label>
                    <br />
                    <input
                        type="email"
                        value={email}
                        onChange={(e) => setEmail(e.target.value)}
                        required
                    />
                </div>

                <br />

                <div>
                    <label>Password</label>
                    <br />
                    <input
                        type="password"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                    />
                </div>

                <br />

                {error && (
                    <>
                        <p style={{ color: "red" }}>
                            {error}
                        </p>
                        <br />
                    </>
                )}

                <button
                    type="submit"
                    disabled={loading}
                >
                    {loading ? "Logging in..." : "Login"}
                </button>

            </form>

        </div>
    );
}

