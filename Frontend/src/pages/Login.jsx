import { useState } from 'react';
import { useSession } from '../Utils/permissions';
import './Login.css';

function Login() {
    const { signIn } = useSession();

    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState('');
    const [loading, setLoading] = useState(false);

    async function handleLogin(e) {
        e.preventDefault();

        setError('');
        setLoading(true);

        try {
            await signIn(email, password);
        } catch (err) {
            setError(err.message || 'Login failed. Please try again.');
        } finally {
            setLoading(false);
        }
    }

    return (
        <div className="login-page">


            <section className="welcome-section">

                <div className="welcome-content">

                    <div className="house-logo">
                        <svg viewBox="0 0 220 150">
                            <path
                                d="M30 80 L110 15 L190 80"
                                fill="none"
                                stroke="white"
                                strokeWidth="12"
                                strokeLinecap="round"
                                strokeLinejoin="round"
                            />

                            <path
                                d="M55 68 V115 H165 V68"
                                fill="none"
                                stroke="white"
                                strokeWidth="10"
                                strokeLinejoin="round"
                            />

                            <rect x="85" y="72" width="18" height="18" rx="4" fill="white" />
                            <rect x="115" y="72" width="18" height="18" rx="4" fill="white" />
                            <rect x="85" y="99" width="18" height="18" rx="4" fill="white" />
                            <rect x="115" y="99" width="18" height="18" rx="4" fill="white" />

                            <path
                                d="M15 135 Q110 105 205 135"
                                fill="none"
                                stroke="#63B7F5"
                                strokeWidth="6"
                            />
                        </svg>
                    </div>

                    <h1>Find Your Place.</h1>

                    <div className="title-line"></div>

                    <h2>Build Your Future.</h2>

                    <p>
                        Manage your properties, connect with clients,
                        and grow your real estate business.
                    </p>

                </div>

                <div className="city-background">
                    <div className="building building-one"></div>
                    <div className="building building-two"></div>
                    <div className="building building-three"></div>
                    <div className="building building-four"></div>
                    <div className="building building-five"></div>
                    <div className="building building-six"></div>
                    <div className="building building-seven"></div>
                </div>

            </section>


            <section className="login-section">

                <div className="login-card">

                    <h2>Welcome Back</h2>

                    <p className="login-subtitle">
                        Sign in to continue to your account.
                    </p>

                    <form onSubmit={handleLogin}>

                        <label htmlFor="login-email">Email Address</label>

                        <div className="input-wrapper">
                            <input
                                id="login-email"
                                type="email"
                                placeholder="Enter your email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                autoComplete="username"
                                required
                            />
                        </div>

                        <label htmlFor="login-password">Password</label>

                        <div className="input-wrapper">
                            <input
                                id="login-password"
                                type="password"
                                placeholder="Enter your password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                autoComplete="current-password"
                                required
                            />
                        </div>

                        {error && (
                            <p className="error-message" role="alert">{error}</p>
                        )}

                        <button type="submit" disabled={loading}>
                            {loading ? 'Signing In...' : 'Sign In'}
                        </button>

                    </form>

                </div>

            </section>

        </div>
    );
}

export default Login;
