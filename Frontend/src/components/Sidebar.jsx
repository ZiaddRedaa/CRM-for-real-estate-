
import { NavLink } from 'react-router-dom';
import './Sidebar.css';

function Sidebar() {
    return (
        <aside className="sidebar">

            <h3 className="sidebar-title">MAIN MENU</h3>

            <nav className="sidebar-menu">

                <NavLink to="/profile" className="sidebar-link">
                    <span>👤</span>
                    <span>Profile</span>
                </NavLink>

                <NavLink to="/users" className="sidebar-link">
                    <span>👥</span>
                    <span>Users</span>
                </NavLink>

                <NavLink to="/clients" className="sidebar-link">
                    <span>🏠</span>
                    <span>Clients</span>
                </NavLink>

                <NavLink to="/properties" className="sidebar-link">
                    <span>🏢</span>
                    <span>Properties</span>
                </NavLink>
                <NavLink to="/deals" className="sidebar-link">
                    <span>🤝</span>
                    <span>Deals</span>
                </NavLink>

            </nav>

        </aside>
    );
}

export default Sidebar;
