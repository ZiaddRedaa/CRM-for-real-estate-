
import { useEffect, useState } from 'react';
import { getProfile, updateProfile } from '../services/profileService';
import './Profile.css';

function Profile() {
    const [profile, setProfile] = useState({
        name: '',
        email: '',
        phone: '',
        role: ''
    });

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');


    useEffect(() => {
        loadProfile();
    }, []);

    async function loadProfile() {
        try {
            setError('');

            const data = await getProfile();

            setProfile({
                name: data.name || '',
                email: data.email || '',
                phone: data.phone || '',
                role: data.role || ''
            });

        } catch (err) {
            setError(err.message || 'Could not load profile.');
        } finally {
            setLoading(false);
        }
    }


    function handleChange(e) {
        const { name, value } = e.target;

        setProfile({
            ...profile,
            [name]: value
        });
    }


    async function handleUpdate(e) {
        e.preventDefault();

        setError('');
        setMessage('');
        setSaving(true);

        try {
            const updatedData = await updateProfile({
                name: profile.name,
                phone: profile.phone
            });

            setProfile({
                ...profile,
                ...updatedData
            });

            setMessage('Profile updated successfully.');

        } catch (err) {
            setError(err.message || 'Could not update profile.');
        } finally {
            setSaving(false);
        }
    }

    if (loading) {
        return (
            <div className="profile-loading">
                Loading profile...
            </div>
        );
    }

    return (
        <div className="profile-page">

            <div className="profile-card">

                <div className="profile-header">

                    <div className="profile-avatar">
                        {profile.name
                            ? profile.name.charAt(0).toUpperCase()
                            : 'U'}
                    </div>

                    <h1>My Profile</h1>

                    <p>
                        Manage your personal information
                    </p>

                </div>

                <form onSubmit={handleUpdate}>

                    <div className="profile-field">
                        <label>Full Name</label>

                        <input
                            type="text"
                            name="name"
                            value={profile.name}
                            onChange={handleChange}
                            placeholder="Enter your full name"
                            required
                        />
                    </div>

                    <div className="profile-field">
                        <label>Email Address</label>

                        <input
                            type="email"
                            value={profile.email}
                            disabled
                        />
                    </div>

                    <div className="profile-field">
                        <label>Phone Number</label>

                        <input
                            type="text"
                            name="phone"
                            value={profile.phone}
                            onChange={handleChange}
                            placeholder="Enter your phone number"
                        />
                    </div>

                    <div className="profile-field">
                        <label>Role</label>

                        <input
                            type="text"
                            value={profile.role}
                            disabled
                        />
                    </div>

                    {error && (
                        <p className="profile-error">
                            {error}
                        </p>
                    )}

                    {message && (
                        <p className="profile-success">
                            {message}
                        </p>
                    )}

                    <button type="submit" disabled={saving}>
                        {saving ? 'Saving...' : 'Save Changes'}
                    </button>

                </form>

            </div>

        </div>
    );
}

export default Profile;
