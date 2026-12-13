
import { useNavigate } from 'react-router-dom';
import './Navbar.css';

function Navbar() {
    const navigate = useNavigate();

    function handleLogout() {
        localStorage.removeItem('accessToken');
        navigate('/');
    }

    return (
        <nav className="navbar">

            <div className="navbar-logo">
                <span className="navbar-icon">⌂</span>
                <h2>Real Estate CRM</h2>
            </div>

            <div className="navbar-actions">
                <span className="navbar-user">Admin</span>

                <button onClick={handleLogout}>
                    Logout
                </button>
            </div>

        </nav>
    );
}

export default Navbar;
