import { NavLink } from 'react-router-dom';
import { canViewClients, useSession } from '../Utils/permissions';
import './Sidebar.css';

function Sidebar() {
    const { user } = useSession();

    return (
        <aside className="sidebar">
            <nav className="sidebar-menu" aria-label="Main menu">
                {user.role === 'ADMIN' && <NavLink to="/admin" className="sidebar-link">Users</NavLink>}
                {canViewClients(user.role) && <NavLink to="/clients" className="sidebar-link" end>Clients</NavLink>}
                {user.role === 'AGENT' && <NavLink to="/clients/new" className="sidebar-link">Add Client</NavLink>}
                <NavLink to="/properties" className="sidebar-link">Properties</NavLink>
                <NavLink to="/deals" className="sidebar-link">Deals</NavLink>
                <NavLink to="/profile" className="sidebar-link">Profile</NavLink>
            </nav>
        </aside>
    );
}

export default Sidebar;
