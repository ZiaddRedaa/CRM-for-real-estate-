
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';

import Login from './pages/Login';
import Profile from './pages/Profile';
import Users from './pages/Users';
import Clients from './pages/Clients';
import Properties from './pages/Properties';
import Deals from './pages/Deals';

import './App.css';

function App() {
    return (
        <BrowserRouter>
            <Routes>

                <Route
                    path="/"
                    element={<Navigate to="/login" replace />}
                />

                <Route
                    path="/login"
                    element={<Login />}
                />

                <Route
                    path="/profile"
                    element={<Profile />}
                />

                <Route
                    path="/users"
                    element={<Users />}
                />

                <Route
                    path="/clients"
                    element={<Clients />}
                />

                <Route
                    path="/properties"
                    element={<Properties />}
                />

                <Route
                    path="/deals"
                    element={<Deals />}
                />

                <Route
                    path="*"
                    element={<Navigate to="/login" replace />}
                />

            </Routes>
        </BrowserRouter>
    );
}

export default App;
