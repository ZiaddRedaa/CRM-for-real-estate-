import { useEffect, useState } from 'react';
import { BrowserRouter, Routes, Route, Navigate, Outlet } from 'react-router-dom';
import Navbar from './components/Navbar';
import Sidebar from './components/Sidebar';
import Login from './pages/Login';
import Profile from './pages/Profile';
import Users from './pages/Users';
import Clients from './pages/Clients';
import Properties from './pages/Properties';
import Deals from './pages/Deals';
import { loginUser } from './services/authService';
import { getProfile } from './services/profileService';
import { canViewClients, getHomePath, SessionContext, useSession } from './Utils/permissions';
import './App.css';

function Dashboard() {
    const { user } = useSession();
    if (!user) return <Navigate to="/login" replace />;

    return (
        <>
            <Navbar />
            <div className="dashboard-layout">
                <Sidebar />
                <main className="dashboard-content"><Outlet /></main>
            </div>
        </>
    );
}

function RequireRole({ allowed, children }) {
    const { user } = useSession();
    return allowed(user.role) ? children : <Navigate to={getHomePath(user.role)} replace />;
}

function App() {
    const [user, setUser] = useState(null);
    const [restoring, setRestoring] = useState(() => Boolean(localStorage.getItem('accessToken')));
    const [sessionError, setSessionError] = useState('');
    const [restoreAttempt, setRestoreAttempt] = useState(0);

    function signOut() {
        localStorage.removeItem('accessToken');
        setUser(null);
        setSessionError('');
        setRestoring(false);
    }

    useEffect(() => {
        window.addEventListener('crm:session-expired', signOut);
        return () => window.removeEventListener('crm:session-expired', signOut);
    }, []);

    useEffect(() => {
        const token = localStorage.getItem('accessToken');
        if (!token) return;

        const controller = new AbortController();
        getProfile(controller.signal)
            .then((profile) => {
                if (token === localStorage.getItem('accessToken')) setUser(profile);
            })
            .catch((error) => {
                if (!controller.signal.aborted && token === localStorage.getItem('accessToken')) {
                    setSessionError(error.message);
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) setRestoring(false);
            });

        return () => controller.abort();
    }, [restoreAttempt]);

    async function signIn(email, password) {
        const { accessToken } = await loginUser(email.trim(), password);
        if (!accessToken) throw new Error('The server did not return an access token.');

        localStorage.setItem('accessToken', accessToken);
        try {
            setUser(await getProfile());
        } catch (error) {
            signOut();
            throw error;
        }
    }

    if (restoring) return <main className="session-status" role="status">Loading your account...</main>;
    if (sessionError) {
        return (
            <main className="session-status">
                <p role="alert">{sessionError}</p>
                <button onClick={() => {
                    setSessionError('');
                    setRestoring(true);
                    setRestoreAttempt((attempt) => attempt + 1);
                }}>Try Again</button>
                <button onClick={signOut}>Sign In Again</button>
            </main>
        );
    }

    const home = user ? getHomePath(user.role) : '/login';

    return (
        <SessionContext.Provider value={{ user, setUser, signIn, signOut }}>
            <BrowserRouter>
                <Routes>
                    <Route path="/" element={<Navigate to={home} replace />} />
                    <Route path="/login" element={user ? <Navigate to={home} replace /> : <Login />} />
                    <Route element={<Dashboard />}>
                        <Route path="/profile" element={<Profile />} />
                        <Route path="/admin" element={
                            <RequireRole allowed={(role) => role === 'ADMIN'}><Users /></RequireRole>
                        } />
                        <Route path="/users" element={<Navigate to="/admin" replace />} />
                        <Route path="/clients" element={
                            <RequireRole allowed={canViewClients}><Clients /></RequireRole>
                        } />
                        <Route path="/clients/new" element={
                            <RequireRole allowed={(role) => role === 'AGENT'}><Clients createOnly /></RequireRole>
                        } />
                        <Route path="/properties" element={<Properties />} />
                        <Route path="/deals" element={<Deals />} />
                    </Route>
                    <Route path="*" element={<Navigate to={home} replace />} />
                </Routes>
            </BrowserRouter>
        </SessionContext.Provider>
    );
}

export default App;
