import { useState } from 'react';
import { isManager, useSession } from '../Utils/permissions';
import { updateProfile } from '../services/profileService';
import './Profile.css';

function Profile() {
    const { user, setUser } = useSession();
    const [name, setName] = useState(user.name);
    const [phone, setPhone] = useState(user.phone);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');

    async function handleUpdate(event) {
        event.preventDefault();
        setError('');
        setMessage('');
        setSaving(true);
        try {
            const updated = await updateProfile({ name: name.trim(), phone });
            setUser(updated);
            setName(updated.name);
            setPhone(updated.phone);
            setMessage('Profile updated successfully.');
        } catch (error) {
            setError(error.message);
        } finally {
            setSaving(false);
        }
    }

    return (
        <section className="profile-page">
            <div className="profile-card">
                <div className="profile-header">
                    <div className="profile-avatar" aria-hidden="true">{user.name.charAt(0).toUpperCase()}</div>
                    <h1>My Profile</h1>
                </div>
                <form onSubmit={handleUpdate}>
                    <div className="profile-field">
                        <label htmlFor="profile-name">Full Name</label>
                        <input id="profile-name" value={name} onChange={(event) => setName(event.target.value)}
                            minLength={3} maxLength={100} required />
                    </div>
                    <div className="profile-field">
                        <label htmlFor="profile-email">Email Address</label>
                        <input id="profile-email" type="email" value={user.email} readOnly />
                    </div>
                    <div className="profile-field">
                        <label htmlFor="profile-phone">Phone Number</label>
                        <input id="profile-phone" type="tel" value={phone} onChange={(event) => setPhone(event.target.value)}
                            pattern="01[0125][0-9]{8}" required />
                    </div>
                    <div className="profile-field">
                        <label htmlFor="profile-role">Role</label>
                        <input id="profile-role" value={isManager(user.role) ? 'Manager' : user.role} readOnly />
                    </div>
                    {error && <p className="profile-error" role="alert">{error}</p>}
                    {message && <p className="profile-success" role="status">{message}</p>}
                    <button type="submit" disabled={saving}>{saving ? 'Saving...' : 'Save Changes'}</button>
                </form>
            </div>
        </section>
    );
}

export default Profile;
