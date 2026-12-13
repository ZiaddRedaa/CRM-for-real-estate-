import { useEffect, useState } from 'react';
import { getUsers, createUser, updateUserRole, updateUserStatus } from '../services/userService';
import { useSession } from '../Utils/permissions';
import './Users.css';

const emptyForm = { name: '', email: '', phone: '', password: '', role: 'AGENT' };
const roles = { AGENT: 'Agent', MANEGARE: 'Manager', ADMIN: 'Admin' };
const statuses = { ACTIVE: 'Active', REJECTED: 'Rejected' };
const pageSize = 10;

function Users() {
    const { user: currentUser, signOut } = useSession();
    const [form, setForm] = useState(emptyForm);
    const [page, setPage] = useState(0);
    const [revision, setRevision] = useState(0);
    const [directory, setDirectory] = useState(null);
    const [loadError, setLoadError] = useState('');
    const [actionError, setActionError] = useState('');
    const [message, setMessage] = useState('');
    const [saving, setSaving] = useState(false);

    useEffect(() => {
        const controller = new AbortController();
        getUsers(page, pageSize, controller.signal)
            .then(setDirectory)
            .catch((error) => {
                if (!controller.signal.aborted) setLoadError(error.message);
            });
        return () => controller.abort();
    }, [page, revision]);

    function loadPage(nextPage = page) {
        setLoadError('');
        setDirectory(null);
        setPage(nextPage);
        setRevision((value) => value + 1);
    }

    function handleChange(event) {
        const { name, value } = event.target;
        setForm((previous) => ({ ...previous, [name]: value }));
    }

    async function handleAddUser(event) {
        event.preventDefault();
        setActionError('');
        setMessage('');
        setSaving(true);
        try {
            await createUser({ ...form, name: form.name.trim(), email: form.email.trim() });
            setForm(emptyForm);
            setMessage('User added successfully.');
            loadPage(directory ? Math.floor(directory.totalElements / pageSize) : page);
        } catch (error) {
            setActionError(error.status === 409 ? 'A user with this email already exists.' : error.message);
        } finally {
            setSaving(false);
        }
    }

    async function handleAccountChange(user, field, value) {
        setActionError('');
        setMessage('');
        setSaving(true);
        try {
            if (field === 'role') {
                await updateUserRole(user.id, value);
            } else {
                await updateUserStatus(user.id, value);
            }

            if (user.id === currentUser.id) {
                signOut();
                return;
            }

            setMessage('User updated successfully.');
            loadPage();
        } catch (error) {
            setActionError(error.message);
        } finally {
            setSaving(false);
        }
    }

    return (
        <section className="users-page">
            <div className="users-container">
                <div className="users-header">
                    <h1>User Management</h1>
                    {directory && <span className="users-count">Total users: {directory.totalElements}</span>}
                </div>

                {actionError && <p className="users-error" role="alert">{actionError}</p>}
                {message && <p className="users-success" role="status">{message}</p>}

                <section className="add-user-card">
                    <h2>Add New User</h2>
                    <form onSubmit={handleAddUser}>
                        <div className="user-form-field">
                            <label htmlFor="new-user-name">Full Name</label>
                            <input id="new-user-name" name="name" value={form.name} onChange={handleChange}
                                minLength={3} maxLength={100} required />
                        </div>
                        <div className="user-form-field">
                            <label htmlFor="new-user-email">Email Address</label>
                            <input id="new-user-email" type="email" name="email" value={form.email}
                                onChange={handleChange} maxLength={254} required />
                        </div>
                        <div className="user-form-field">
                            <label htmlFor="new-user-phone">Phone Number</label>
                            <input id="new-user-phone" type="tel" name="phone" value={form.phone} onChange={handleChange}
                                pattern="01[0125][0-9]{8}" title="Enter an 11-digit Egyptian mobile number" required />
                        </div>
                        <div className="user-form-field">
                            <label htmlFor="new-user-password">Password</label>
                            <input id="new-user-password" name="password" type="password" autoComplete="new-password"
                                value={form.password} onChange={handleChange} minLength={8} maxLength={72} required />
                        </div>
                        <div className="user-form-field">
                            <label htmlFor="new-user-role">Role</label>
                            <select id="new-user-role" name="role" value={form.role} onChange={handleChange}>
                                {Object.entries(roles).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                            </select>
                        </div>
                        <button type="submit" disabled={saving}>Add User</button>
                    </form>
                </section>

                <section className="users-table-card">
                    <h2>All Users</h2>
                    {loadError && (
                        <div className="users-error" role="alert">
                            <p>{loadError}</p>
                            <button type="button" onClick={() => loadPage()}>Try Again</button>
                        </div>
                    )}
                    {!directory && !loadError && <p className="users-loading" role="status">Loading users...</p>}
                    {directory?.content.length === 0 && <p className="users-empty">No users found.</p>}
                    {directory?.content.length > 0 && (
                        <div className="users-table-wrapper">
                            <table className="users-table">
                                <thead>
                                    <tr><th>Name</th><th>Email</th><th>Phone</th><th>Role</th><th>Status</th></tr>
                                </thead>
                                <tbody>
                                    {directory.content.map((user) => (
                                        <tr key={user.id}>
                                            <td>{user.name}</td>
                                            <td>{user.email}</td>
                                            <td>{user.phone}</td>
                                            <td>
                                                <select aria-label={`Role for ${user.name}`} value={user.role} disabled={saving}
                                                    onChange={(event) => handleAccountChange(user, 'role', event.target.value)}>
                                                    {Object.entries(roles).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                                                </select>
                                            </td>
                                            <td>
                                                <select aria-label={`Status for ${user.name}`} value={user.status} disabled={saving}
                                                    onChange={(event) => handleAccountChange(user, 'status', event.target.value)}>
                                                    {Object.entries(statuses).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                                                </select>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        </div>
                    )}
                    {directory?.totalPages > 1 && (
                        <div className="users-pagination">
                            <button type="button" onClick={() => loadPage(page - 1)} disabled={page === 0}>Previous</button>
                            <span>Page {page + 1} of {directory.totalPages}</span>
                            <button type="button" onClick={() => loadPage(page + 1)}
                                disabled={page + 1 >= directory.totalPages}>Next</button>
                        </div>
                    )}
                </section>
            </div>
        </section>
    );
}

export default Users;
