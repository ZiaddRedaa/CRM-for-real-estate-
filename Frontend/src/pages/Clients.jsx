
import { useEffect, useState } from 'react';

import Navbar from '../components/Navbar';
import Sidebar from '../components/Sidebar';

import {
    getClients,
    getClientById,
    createClient
} from '../services/clientService';

import './Clients.css';

const emptyForm = {
    name: '',
    phone: '',
    propertyType: 'APARTMENT',
    minBudget: '',
    maxBudget: '',
    address: ''
};

function Clients() {
    const [clients, setClients] = useState([]);
    const [search, setSearch] = useState('');

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const [showForm, setShowForm] = useState(false);
    const [formData, setFormData] = useState(emptyForm);

    const [selectedClient, setSelectedClient] = useState(null);
    const [detailsLoading, setDetailsLoading] = useState(false);
    const [detailsError, setDetailsError] = useState('');


    useEffect(() => {

        loadClients();
    }, []);

    async function loadClients() {
        try {
            setLoading(true);
            setError('');

            const data = await getClients();


            const clientList = Array.isArray(data)
                ? data
                : data?.content || data?.clients || data?.items || [];

            setClients(clientList);

        } catch (err) {
            setError(
                err.message || 'Could not load clients. Please try again.'
            );
        } finally {
            setLoading(false);
        }
    }


    const filteredClients = clients.filter((client) => {
        const name = (client.name || '').toLowerCase();
        const phone = String(client.phone || '');

        return (
            name.includes(search.toLowerCase()) ||
            phone.includes(search)
        );
    });



    function handleChange(e) {
        const { name, value } = e.target;

        setFormData((previousData) => ({
            ...previousData,
            [name]: value
        }));
    }



    function openForm() {
        setFormData(emptyForm);
        setError('');
        setSuccess('');
        setShowForm(true);
    }


    function closeForm() {
        if (saving) return;

        setShowForm(false);
        setFormData(emptyForm);
    }


    async function handleSubmit(e) {
        e.preventDefault();

        setError('');
        setSuccess('');

        const minBudget = Number(formData.minBudget);
        const maxBudget = Number(formData.maxBudget);

        if (minBudget > maxBudget) {
            setError('Minimum budget cannot be greater than maximum budget.');
            return;
        }

        const clientData = {
            name: formData.name.trim(),
            phone: formData.phone.trim(),
            propertyType: formData.propertyType,
            minBudget: minBudget,
            maxBudget: maxBudget,
            address: formData.address.trim()
        };

        try {
            setSaving(true);

            const createdClient = await createClient(clientData);



            const newClient =
                createdClient?.client || createdClient?.data || createdClient;

            if (
                newClient &&
                typeof newClient === 'object' &&
                (newClient.id || newClient.name)
            ) {
                setClients((previousClients) => [
                    newClient,
                    ...previousClients
                ]);
            }

            setShowForm(false);
            setFormData(emptyForm);

            setSuccess('Client added successfully.');

            // Refresh the list after saving
            await loadClients();

        } catch (err) {
            setError(err.message || 'Could not add client.');
        } finally {
            setSaving(false);
        }
    }


    async function handleViewDetails(clientId) {
        setSelectedClient(null);
        setDetailsError('');
        setDetailsLoading(true);

        try {
            const data = await getClientById(clientId);

            const clientDetails =
                data?.client || data?.data || data;

            setSelectedClient(clientDetails);

        } catch (err) {
            setDetailsError(
                err.message || 'Could not load client details.'
            );
        } finally {
            setDetailsLoading(false);
        }
    }


    function closeDetails() {
        setSelectedClient(null);
        setDetailsError('');
    }

    return (
        <>
            <Navbar />

            <div className="dashboard-layout">
                <Sidebar />

                <main className="dashboard-content">
                    <div className="clients-page">

                        <div className="clients-container">

                            <div className="clients-header">
                                <div>
                                    <h1>Clients</h1>
                                    <p>Manage and view all your clients.</p>
                                </div>

                                <button
                                    className="add-client-button"
                                    onClick={openForm}
                                >
                                    + Add New Client
                                </button>
                            </div>


                            {success && (
                                <p className="clients-success">{success}</p>
                            )}


                            <div className="clients-search-card">
                                <input
                                    type="text"
                                    placeholder="Search by client name or phone..."
                                    value={search}
                                    onChange={(e) => setSearch(e.target.value)}
                                />
                            </div>

                            {error && (
                                <div className="clients-error">
                                    <p>{error}</p>

                                    <button onClick={loadClients}>
                                        Try Again
                                    </button>
                                </div>
                            )}


                            <div className="clients-table-card">

                                <div className="clients-table-header">
                                    <h2>All Clients</h2>

                                    <span>
                    Total Clients: {filteredClients.length}
                  </span>
                                </div>

                                {loading ? (
                                    <p className="clients-loading">
                                        Loading clients...
                                    </p>
                                ) : (
                                    <div className="clients-table-wrapper">

                                        <table className="clients-table">

                                            <thead>
                                            <tr>
                                                <th>Client Name</th>
                                                <th>Phone</th>
                                                <th>Property Type</th>
                                                <th>Min Budget</th>
                                                <th>Max Budget</th>
                                                <th>Address</th>
                                                <th>Details</th>
                                            </tr>
                                            </thead>

                                            <tbody>
                                            {filteredClients.length === 0 ? (
                                                <tr>
                                                    <td colSpan="7" className="clients-empty">
                                                        No clients found.
                                                    </td>
                                                </tr>
                                            ) : (
                                                filteredClients.map((client) => (
                                                    <tr key={client.id}>
                                                        <td>{client.name}</td>

                                                        <td>{client.phone}</td>

                                                        <td>{client.propertyType}</td>

                                                        <td>{client.minBudget}</td>

                                                        <td>{client.maxBudget}</td>

                                                        <td>{client.address}</td>

                                                        <td>
                                                            <button
                                                                className="client-details-button"
                                                                onClick={() =>
                                                                    handleViewDetails(client.id)
                                                                }
                                                            >
                                                                View Details
                                                            </button>
                                                        </td>
                                                    </tr>
                                                ))
                                            )}
                                            </tbody>

                                        </table>
                                    </div>
                                )}
                            </div>

                        </div>
                    </div>
                </main>
            </div>


            {showForm && (
                <div
                    className="clients-modal-overlay"
                    onClick={closeForm}
                >
                    <div
                        className="clients-modal"
                        onClick={(e) => e.stopPropagation()}
                    >

                        <div className="clients-modal-header">
                            <div>
                                <h2>Add New Client</h2>
                                <p>Enter the client information below.</p>
                            </div>

                            <button
                                className="modal-close-button"
                                onClick={closeForm}
                                disabled={saving}
                            >
                                ×
                            </button>
                        </div>

                        <form onSubmit={handleSubmit}>

                            <div className="client-form-field">
                                <label>Full Name</label>

                                <input
                                    type="text"
                                    name="name"
                                    placeholder="Enter client name"
                                    value={formData.name}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="client-form-field">
                                <label>Phone Number</label>

                                <input
                                    type="tel"
                                    name="phone"
                                    placeholder="Enter phone number"
                                    value={formData.phone}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            <div className="client-form-field">
                                <label>Property Type</label>

                                <select
                                    name="propertyType"
                                    value={formData.propertyType}
                                    onChange={handleChange}
                                    required
                                >
                                    <option value="APARTMENT">Apartment</option>
                                    <option value="VILLA">Villa</option>
                                    <option value="SHOP">Shop</option>
                                </select>
                            </div>

                            <div className="client-form-row">

                                <div className="client-form-field">
                                    <label>Minimum Budget</label>

                                    <input
                                        type="number"
                                        name="minBudget"
                                        placeholder="Minimum budget"
                                        value={formData.minBudget}
                                        onChange={handleChange}
                                        min="0"
                                        step="0.01"
                                        required
                                    />
                                </div>

                                <div className="client-form-field">
                                    <label>Maximum Budget</label>

                                    <input
                                        type="number"
                                        name="maxBudget"
                                        placeholder="Maximum budget"
                                        value={formData.maxBudget}
                                        onChange={handleChange}
                                        min="0"
                                        step="0.01"
                                        required
                                    />
                                </div>

                            </div>

                            <div className="client-form-field">
                                <label>Address</label>

                                <textarea
                                    name="address"
                                    placeholder="Enter client address"
                                    value={formData.address}
                                    onChange={handleChange}
                                    required
                                />
                            </div>

                            {error && (
                                <p className="clients-error">{error}</p>
                            )}

                            <div className="client-form-actions">

                                <button
                                    type="button"
                                    className="cancel-client-button"
                                    onClick={closeForm}
                                    disabled={saving}
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    className="save-client-button"
                                    disabled={saving}
                                >
                                    {saving ? 'Saving...' : 'Save Client'}
                                </button>

                            </div>

                        </form>
                    </div>
                </div>
            )}

            {(detailsLoading || detailsError || selectedClient) && (
                <div
                    className="clients-modal-overlay"
                    onClick={closeDetails}
                >
                    <div
                        className="clients-modal details-modal"
                        onClick={(e) => e.stopPropagation()}
                    >

                        <div className="clients-modal-header">
                            <div>
                                <h2>Client Details</h2>
                                <p>Complete information about this client.</p>
                            </div>

                            <button
                                className="modal-close-button"
                                onClick={closeDetails}
                            >
                                ×
                            </button>
                        </div>

                        {detailsLoading ? (
                            <p className="clients-loading">
                                Loading client details...
                            </p>
                        ) : detailsError ? (
                            <p className="clients-error">{detailsError}</p>
                        ) : selectedClient ? (
                            <>
                                <div className="details-client-avatar">
                                    {(selectedClient.name || 'C')
                                        .charAt(0)
                                        .toUpperCase()}
                                </div>

                                <h3 className="details-client-name">
                                    {selectedClient.name}
                                </h3>

                                <div className="client-details-information">

                                    <div className="client-info-item">
                                        <span>Client ID</span>
                                        <strong>{selectedClient.id}</strong>
                                    </div>

                                    <div className="client-info-item">
                                        <span>Full Name</span>
                                        <strong>{selectedClient.name || 'Not available'}</strong>
                                    </div>

                                    <div className="client-info-item">
                                        <span>Phone Number</span>
                                        <strong>{selectedClient.phone || 'Not available'}</strong>
                                    </div>

                                    <div className="client-info-item">
                                        <span>Property Type</span>
                                        <strong>
                                            {selectedClient.propertyType || 'Not available'}
                                        </strong>
                                    </div>

                                    <div className="client-info-item">
                                        <span>Minimum Budget</span>
                                        <strong>
                                            {selectedClient.minBudget ?? 'Not available'}
                                        </strong>
                                    </div>

                                    <div className="client-info-item">
                                        <span>Maximum Budget</span>
                                        <strong>
                                            {selectedClient.maxBudget ?? 'Not available'}
                                        </strong>
                                    </div>

                                    <div className="client-info-item">
                                        <span>Address</span>
                                        <strong>
                                            {selectedClient.address || 'Not available'}
                                        </strong>
                                    </div>

                                </div>
                            </>
                        ) : null}

                    </div>
                </div>
            )}

        </>
    );
}

export default Clients;
