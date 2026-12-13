
import { useEffect, useState } from 'react';

import Navbar from '../components/Navbar';
import Sidebar from '../components/Sidebar';

import {
    getUsers,
    createUser,
    updateUserRole,
    updateUserStatus
} from '../services/userService';

import './Users.css';

function getCurrentRole() {
    try {
        const savedUser = JSON.parse(
            localStorage.getItem('user') || '{}'
        );

        return (
            savedUser.role ||
            localStorage.getItem('role') ||
            ''
        ).toUpperCase();

    } catch {
        return (localStorage.getItem('role') || '').toUpperCase();
    }
}

function Users() {
    const [users, setUsers] = useState([]);

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    const currentRole = getCurrentRole();

    const isAdmin = currentRole === 'ADMIN';

    const isManager = [
        'MANAGER',
        'MANEGARE',
        'SALES_MANAGER'
    ].includes(currentRole);

    const canAccessUsers = isAdmin || isManager;

    const [formData, setFormData] = useState({
        name: '',
        email: '',
        password: '',
        role: 'AGENT'
    });

    useEffect(() => {
        if (canAccessUsers) {
            loadUsers();
        } else {
            setLoading(false);
        }
    }, []);

    async function loadUsers() {
        try {
            setLoading(true);
            setError('');

            const data = await getUsers();

            const userList = Array.isArray(data)
                ? data
                : data?.content || data?.users || data?.items || [];

            if (isAdmin) {
                setUsers(userList);
            } else {
                setUsers(
                    userList.filter((user) =>
                        ['AGENT', 'SALES_AGENT'].includes(
                            (user.role || '').toUpperCase()
                        )
                    )
                );
            }

        } catch (err) {
            setError(err.message || 'Could not load users.');
        } finally {
            setLoading(false);
        }
    }

    function handleChange(e) {
        const { name, value } = e.target;

        setFormData((previousData) => ({
            ...previousData,
            [name]: value
        }));
    }

    async function handleAddUser(e) {
        e.preventDefault();

        setError('');
        setMessage('');

        const selectedRole = isAdmin
            ? formData.role
            : 'AGENT';

        if (
            isManager &&
            selectedRole !== 'AGENT'
        ) {
            setError('Managers can only create Agents.');
            return;
        }

        try {
            setSaving(true);

            await createUser({
                ...formData,
                role: selectedRole
            });

            setMessage('User added successfully.');

            setFormData({
                name: '',
                email: '',
                password: '',
                role: 'AGENT'
            });

            await loadUsers();

        } catch (err) {
            setError(err.message || 'Could not add user.');
        } finally {
            setSaving(false);
        }
    }

    async function handleRoleChange(userId, newRole) {
        if (!isAdmin) return;

        setError('');
        setMessage('');

        try {
            await updateUserRole(userId, newRole);

            setMessage('User role updated successfully.');

            await loadUsers();

        } catch (err) {
            setError(err.message || 'Could not update user role.');
        }
    }

    async function handleStatusChange(userId, newStatus) {
        if (!isAdmin) return;

        setError('');
        setMessage('');

        try {
            await updateUserStatus(userId, newStatus);

            setMessage('User status updated successfully.');

            await loadUsers();

        } catch (err) {
            setError(err.message || 'Could not update user status.');
        }
    }

    return (
        <>
            <Navbar />

            <div className="dashboard-layout">

                <Sidebar />

                <main className="dashboard-content">

                    {!canAccessUsers ? (

                        <div className="users-page">
                            <div className="users-container">
                                <h1>Access Denied</h1>
                                <p>
                                    You do not have permission to manage users.
                                </p>
                            </div>
                        </div>

                    ) : (

                        <div className="users-page">

                            <div className="users-container">

                                <div className="users-header">

                                    <div>
                                        <h1>User Management</h1>
                                        <p>
                                            Manage system users, roles and permissions.
                                        </p>
                                    </div>

                                    <div className="users-count">
                                        Total Users: {users.length}
                                    </div>

                                </div>

                                {error && (
                                    <p className="users-error">
                                        {error}
                                    </p>
                                )}

                                {message && (
                                    <p className="users-success">
                                        {message}
                                    </p>
                                )}

                                <div className="add-user-card">

                                    <h2>
                                        {isAdmin
                                            ? 'Add New User'
                                            : 'Add New Agent'}
                                    </h2>

                                    <form onSubmit={handleAddUser}>

                                        <div className="user-form-field">
                                            <label>Full Name</label>

                                            <input
                                                type="text"
                                                name="name"
                                                value={formData.name}
                                                onChange={handleChange}
                                                placeholder="Enter full name"
                                                required
                                            />
                                        </div>

                                        <div className="user-form-field">
                                            <label>Email Address</label>

                                            <input
                                                type="email"
                                                name="email"
                                                value={formData.email}
                                                onChange={handleChange}
                                                placeholder="Enter email address"
                                                required
                                            />
                                        </div>

                                        <div className="user-form-field">
                                            <label>Password</label>

                                            <input
                                                type="password"
                                                name="password"
                                                value={formData.password}
                                                onChange={handleChange}
                                                placeholder="Enter password"
                                                required
                                            />
                                        </div>

                                        {isAdmin && (
                                            <div className="user-form-field">
                                                <label>Role</label>

                                                <select
                                                    name="role"
                                                    value={formData.role}
                                                    onChange={handleChange}
                                                >
                                                    <option value="AGENT">
                                                        Agent
                                                    </option>

                                                    <option value="MANEGARE">
                                                        Manager
                                                    </option>

                                                    <option value="ADMIN">
                                                        Admin
                                                    </option>
                                                </select>
                                            </div>
                                        )}

                                        {isManager && (
                                            <div className="user-form-field">
                                                <label>Role</label>

                                                <input
                                                    type="text"
                                                    value="Agent"
                                                    disabled
                                                />
                                            </div>
                                        )}

                                        <button
                                            type="submit"
                                            disabled={saving}
                                        >
                                            {saving
                                                ? 'Adding...'
                                                : isAdmin
                                                    ? 'Add User'
                                                    : 'Add Agent'}
                                        </button>

                                    </form>

                                </div>

                                <div className="users-table-card">

                                    <h2>
                                        {isAdmin
                                            ? 'All Users'
                                            : 'Sales Agents'}
                                    </h2>

                                    {loading ? (

                                        <p className="users-loading">
                                            Loading users...
                                        </p>

                                    ) : users.length === 0 ? (

                                        <p className="users-empty">
                                            No users found.
                                        </p>

                                    ) : (

                                        <div className="users-table-wrapper">

                                            <table className="users-table">

                                                <thead>
                                                <tr>
                                                    <th>Name</th>
                                                    <th>Email</th>
                                                    <th>Role</th>
                                                    <th>Status</th>
                                                </tr>
                                                </thead>

                                                <tbody>

                                                {users.map((user) => (

                                                    <tr key={user.id}>

                                                        <td>
                                                            {user.name || user.fullName}
                                                        </td>

                                                        <td>
                                                            {user.email}
                                                        </td>

                                                        <td>
                                                            {isAdmin ? (

                                                                <select
                                                                    value={user.role}
                                                                    onChange={(e) =>
                                                                        handleRoleChange(
                                                                            user.id,
                                                                            e.target.value
                                                                        )
                                                                    }
                                                                >
                                                                    <option value="AGENT">
                                                                        Agent
                                                                    </option>

                                                                    <option value="MANEGARE">
                                                                        Manager
                                                                    </option>

                                                                    <option value="ADMIN">
                                                                        Admin
                                                                    </option>

                                                                </select>

                                                            ) : (
                                                                'Agent'
                                                            )}
                                                        </td>

                                                        <td>
                                                            {isAdmin ? (

                                                                <select
                                                                    value={user.status}
                                                                    onChange={(e) =>
                                                                        handleStatusChange(
                                                                            user.id,
                                                                            e.target.value
                                                                        )
                                                                    }
                                                                >
                                                                    <option value="ACTIVE">
                                                                        Active
                                                                    </option>

                                                                    <option value="REJECTED">
                                                                        Rejected
                                                                    </option>

                                                                </select>

                                                            ) : (
                                                                user.status || 'Not available'
                                                            )}
                                                        </td>

                                                    </tr>

                                                ))}

                                                </tbody>

                                            </table>

                                        </div>

                                    )}

                                </div>

                            </div>

                        </div>

                    )}

                </main>

            </div>
        </>
    );
}

export default Users;
