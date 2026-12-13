import { useSession } from '../Utils/permissions';
import './Navbar.css';

function Navbar() {
    const { user, signOut } = useSession();

    return (
        <header className="navbar">
            <div className="navbar-logo">
                <h2>Real Estate CRM</h2>
            </div>
            <div className="navbar-actions">
                <span className="navbar-user">{user.name}</span>
                <button type="button" onClick={signOut}>Logout</button>
            </div>
        </header>
    );
}

export default Navbar;
