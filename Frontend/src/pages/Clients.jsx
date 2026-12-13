import { useEffect, useState } from 'react';
import { createClient, getClientById, getClients } from '../services/clientService';
import './Clients.css';

const emptyForm = { name: '', phone: '', propertyType: 'APARTMENT', minBudget: '', maxBudget: '', address: '' };
const propertyTypes = { APARTMENT: 'Apartment', VILLA: 'Villa', SHOP: 'Shop' };
const dealStatuses = { NOT_STARTED: 'Not started', IN_PROGRESS: 'In progress', SUCCEEDED: 'Succeeded', FAILED: 'Failed' };

function AddClient() {
    const [form, setForm] = useState(emptyForm);
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState('');
    const [createdId, setCreatedId] = useState(null);

    function handleChange(event) {
        const { name, value } = event.target;
        setForm((previous) => ({ ...previous, [name]: value }));
    }

    async function handleSubmit(event) {
        event.preventDefault();
        setError('');
        setCreatedId(null);
        const minBudget = Number(form.minBudget);
        const maxBudget = Number(form.maxBudget);
        if (minBudget > maxBudget) {
            setError('Minimum budget cannot be greater than maximum budget.');
            return;
        }

        setSaving(true);
        try {
            const { id } = await createClient({
                ...form,
                name: form.name.trim(),
                phone: form.phone.trim(),
                address: form.address.trim(),
                minBudget,
                maxBudget
            });
            setCreatedId(id);
            setForm(emptyForm);
        } catch (error) {
            setError(error.message);
        } finally {
            setSaving(false);
        }
    }

    return (
        <section className="clients-page">
            <div className="clients-container">
                <header className="clients-header"><h1>Add Client</h1></header>
                {createdId !== null && <p className="clients-success" role="status">Client saved. Client ID: {createdId}</p>}
                {error && <p className="clients-error" role="alert">{error}</p>}
                <form className="clients-table-card client-create-form" onSubmit={handleSubmit}>
                    <div className="client-form-field">
                        <label htmlFor="client-name">Full Name</label>
                        <input id="client-name" name="name" value={form.name} onChange={handleChange} maxLength={100} required />
                    </div>
                    <div className="client-form-field">
                        <label htmlFor="client-phone">Phone Number</label>
                        <input id="client-phone" name="phone" type="tel" value={form.phone}
                            onChange={handleChange} maxLength={30} required />
                    </div>
                    <div className="client-form-field">
                        <label htmlFor="client-type">Property Type</label>
                        <select id="client-type" name="propertyType" value={form.propertyType} onChange={handleChange}>
                            {Object.entries(propertyTypes).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                        </select>
                    </div>
                    <div className="client-form-row">
                        <div className="client-form-field">
                            <label htmlFor="client-min-budget">Minimum Budget</label>
                            <input id="client-min-budget" name="minBudget" type="number" min="0" step="0.01"
                                value={form.minBudget} onChange={handleChange} required />
                        </div>
                        <div className="client-form-field">
                            <label htmlFor="client-max-budget">Maximum Budget</label>
                            <input id="client-max-budget" name="maxBudget" type="number" min="0" step="0.01"
                                value={form.maxBudget} onChange={handleChange} required />
                        </div>
                    </div>
                    <div className="client-form-field">
                        <label htmlFor="client-address">Address</label>
                        <textarea id="client-address" name="address" value={form.address} onChange={handleChange}
                            maxLength={500} required />
                    </div>
                    <button className="save-client-button" type="submit" disabled={saving}>
                        {saving ? 'Saving...' : 'Save Client'}
                    </button>
                </form>
            </div>
        </section>
    );
}

function ClientDirectory() {
    const [clients, setClients] = useState(null);
    const [search, setSearch] = useState('');
    const [error, setError] = useState('');
    const [attempt, setAttempt] = useState(0);
    const [selectedId, setSelectedId] = useState(null);
    const [details, setDetails] = useState(null);
    const [detailsError, setDetailsError] = useState('');

    useEffect(() => {
        const controller = new AbortController();
        getClients(controller.signal).then(setClients).catch((error) => {
            if (!controller.signal.aborted) setError(error.message);
        });
        return () => controller.abort();
    }, [attempt]);

    useEffect(() => {
        if (selectedId === null) return;

        const controller = new AbortController();
        getClientById(selectedId, controller.signal).then(setDetails).catch((error) => {
            if (!controller.signal.aborted) setDetailsError(error.message);
        });
        return () => controller.abort();
    }, [selectedId]);

    function selectClient(id) {
        setDetails(null);
        setDetailsError('');
        setSelectedId(id);
    }

    const term = search.trim().toLowerCase();
    const filteredClients = clients?.filter((client) =>
        client.name.toLowerCase().includes(term) || client.phone.includes(term)
    );

    return (
        <section className="clients-page">
            <div className="clients-container">
                <header className="clients-header"><h1>Clients</h1></header>
                <div className="clients-search-card">
                    <input type="search" aria-label="Search clients" placeholder="Search by client name or phone"
                        value={search} onChange={(event) => setSearch(event.target.value)} />
                </div>
                {error && (
                    <div className="clients-error" role="alert">
                        <p>{error}</p>
                        <button type="button" onClick={() => {
                            setError('');
                            setAttempt((value) => value + 1);
                        }}>Try Again</button>
                    </div>
                )}
                {!clients && !error && <p className="clients-loading" role="status">Loading clients...</p>}
                {filteredClients && (
                    <div className="clients-table-card clients-table-wrapper">
                        {filteredClients.length === 0 ? (
                            <p className="clients-empty">No clients found.</p>
                        ) : (
                            <table className="clients-table">
                                <thead>
                                    <tr><th>ID</th><th>Name</th><th>Phone</th><th>Property Type</th><th>Min Budget</th>
                                        <th>Max Budget</th><th>Address</th><th>Deal Status</th><th>Details</th></tr>
                                </thead>
                                <tbody>
                                    {filteredClients.map((client) => (
                                        <tr key={client.id}>
                                            <td>{client.id}</td><td>{client.name}</td><td>{client.phone}</td>
                                            <td>{propertyTypes[client.propertyType]}</td>
                                            <td>{client.minBudget}</td><td>{client.maxBudget}</td><td>{client.address}</td>
                                            <td>{dealStatuses[client.dealStatus]}</td>
                                            <td>
                                                <button type="button" className="client-details-button" onClick={() => selectClient(client.id)}>
                                                    View Details
                                                </button>
                                            </td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        )}
                    </div>
                )}
            </div>
            {selectedId !== null && (
                <div className="clients-modal-overlay">
                    <section className="clients-modal details-modal" role="dialog" aria-modal="true" aria-labelledby="client-details-title">
                        <header className="clients-modal-header">
                            <h2 id="client-details-title">Client Details</h2>
                            <button type="button" className="modal-close-button" onClick={() => selectClient(null)}>Close</button>
                        </header>
                        {detailsError && <p className="clients-error" role="alert">{detailsError}</p>}
                        {!details && !detailsError && <p className="clients-loading" role="status">Loading client details...</p>}
                        {details && (
                            <dl className="client-details-information">
                                {Object.entries({
                                    ID: details.id,
                                    Name: details.name,
                                    Phone: details.phone,
                                    'Property Type': propertyTypes[details.propertyType],
                                    'Minimum Budget': details.minBudget,
                                    'Maximum Budget': details.maxBudget,
                                    Address: details.address,
                                    'Deal Status': dealStatuses[details.dealStatus],
                                    'Created by (Agent ID)': details.createdBy
                                }).map(([label, value]) => (
                                    <div key={label} className="client-info-item"><dt>{label}</dt><dd>{value}</dd></div>
                                ))}
                            </dl>
                        )}
                    </section>
                </div>
            )}
        </section>
    );
}

export default function Clients({ createOnly = false }) {
    return createOnly ? <AddClient /> : <ClientDirectory />;
}
