
import { useEffect, useState } from 'react';

import Navbar from '../components/Navbar';
import Sidebar from '../components/Sidebar';

import {
    getProperties,
    getPropertyById,
    createProperty,
    updateProperty,
    changePropertyStatus,
    deleteProperty
} from '../services/propertyService';

import './Properties.css';

const emptyForm = {
    title: '',
    type: 'APARTMENT',
    price: '',
    area: '',
    bedrooms: '0',
    location: '',
    description: ''
};

function getCurrentRole() {
    const savedUser = JSON.parse(localStorage.getItem('user') || '{}');

    return (
        savedUser.role ||
        localStorage.getItem('role') ||
        ''
    ).toUpperCase();
}

function Properties() {
    const [properties, setProperties] = useState([]);

    const [search, setSearch] = useState('');
    const [typeFilter, setTypeFilter] = useState('ALL');
    const [statusFilter, setStatusFilter] = useState('ALL');

    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    const [showForm, setShowForm] = useState(false);
    const [formData, setFormData] = useState(emptyForm);
    const [editingId, setEditingId] = useState(null);

    const [selectedProperty, setSelectedProperty] = useState(null);
    const [detailsLoading, setDetailsLoading] = useState(false);

    const currentRole = getCurrentRole();

    const canManageProperties =
        currentRole === 'ADMIN' ||
        currentRole === 'MANEGARE' ||
        currentRole === 'MANAGER';

    useEffect(() => {
        loadProperties();
    }, []);


    async function loadProperties() {
        try {
            setLoading(true);
            setError('');

            const data = await getProperties();

            setProperties(Array.isArray(data) ? data : []);

        } catch (err) {
            setError(err.message || 'Could not load properties.');
        } finally {
            setLoading(false);
        }
    }


    const filteredProperties = properties.filter((property) => {
        const location = (property.location || '').toLowerCase();
        const title = (property.title || '').toLowerCase();

        const matchesSearch =
            title.includes(search.toLowerCase()) ||
            location.includes(search.toLowerCase());

        const matchesType =
            typeFilter === 'ALL' || property.type === typeFilter;

        const matchesStatus =
            statusFilter === 'ALL' || property.status === statusFilter;

        return matchesSearch && matchesType && matchesStatus;
    });


    function openAddForm() {
        if (!canManageProperties) return;

        setEditingId(null);
        setFormData(emptyForm);
        setError('');
        setSuccess('');
        setShowForm(true);
    }


    function openEditForm(property) {
        if (!canManageProperties) return;

        setEditingId(property.id);

        setFormData({
            title: property.title || '',
            type: property.type || 'APARTMENT',
            price: property.price ?? '',
            area: property.area ?? '',
            bedrooms: property.bedrooms ?? 0,
            location: property.location || '',
            description: property.description || ''
        });

        setError('');
        setSuccess('');
        setShowForm(true);
    }


    function handleChange(e) {
        const { name, value } = e.target;

        setFormData((previousData) => ({
            ...previousData,
            [name]: value
        }));
    }


    function closeForm() {
        if (saving) return;

        setShowForm(false);
        setEditingId(null);
        setFormData(emptyForm);
    }


    async function handleSubmit(e) {
        e.preventDefault();

        if (!canManageProperties) return;

        setError('');
        setSuccess('');

        const propertyData = {
            title: formData.title.trim(),
            type: formData.type,
            price: Number(formData.price),
            area: Number(formData.area),
            bedrooms: Number(formData.bedrooms),
            location: formData.location.trim(),
            description: formData.description.trim()
        };

        if (
            !propertyData.title ||
            !propertyData.location ||
            propertyData.price <= 0 ||
            propertyData.area <= 0 ||
            propertyData.bedrooms < 0
        ) {
            setError('Please enter valid property information.');
            return;
        }

        try {
            setSaving(true);

            if (editingId !== null) {
                await updateProperty(editingId, propertyData);
                setSuccess('Property updated successfully.');
            } else {
                await createProperty(propertyData);
                setSuccess('Property added successfully.');
            }

            setShowForm(false);
            setEditingId(null);
            setFormData(emptyForm);

            await loadProperties();

        } catch (err) {
            setError(err.message || 'Could not save property.');
        } finally {
            setSaving(false);
        }
    }


    async function handleViewDetails(id) {
        setSelectedProperty(null);
        setDetailsLoading(true);
        setError('');

        try {
            const data = await getPropertyById(id);
            setSelectedProperty(data);
        } catch (err) {
            setError(err.message || 'Could not load property details.');
        } finally {
            setDetailsLoading(false);
        }
    }


    async function handleStatusChange(id, newStatus) {
        if (!canManageProperties) return;

        try {
            setError('');
            setSuccess('');

            await changePropertyStatus(id, newStatus);

            setSuccess('Property status updated successfully.');
            await loadProperties();

        } catch (err) {
            setError(err.message || 'Could not change property status.');
            await loadProperties();
        }
    }


    async function handleDelete(id) {
        if (!canManageProperties) return;

        const confirmed = window.confirm(
            'Are you sure you want to delete this property?'
        );

        if (!confirmed) return;

        try {
            setError('');
            setSuccess('');

            await deleteProperty(id);

            setSuccess('Property deleted successfully.');
            await loadProperties();

        } catch (err) {
            setError(err.message || 'Could not delete property.');
        }
    }

    function closeDetails() {
        setSelectedProperty(null);
    }

    function formatPrice(price) {
        if (price === null || price === undefined) {
            return 'Not available';
        }

        return Number(price).toLocaleString('en-US');
    }

    return (
        <>
            <Navbar />

            <div className="properties-layout">
                <Sidebar />

                <main className="properties-content">
                    <div className="properties-page">

                        <div className="properties-container">

                            {/* Page Header */}

                            <div className="properties-header">
                                <div>
                                    <h1>Properties</h1>
                                    <p>Manage and view all your properties.</p>
                                </div>

                                {canManageProperties && (
                                    <button
                                        className="add-property-button"
                                        onClick={openAddForm}
                                    >
                                        + Add New Property
                                    </button>
                                )}
                            </div>

                            {success && (
                                <p className="properties-success">{success}</p>
                            )}



                            {error && (
                                <div className="properties-error">
                                    <p>{error}</p>

                                    <button onClick={loadProperties}>
                                        Try Again
                                    </button>
                                </div>
                            )}



                            <div className="properties-filters">

                                <input
                                    type="text"
                                    placeholder="Search by title or location..."
                                    value={search}
                                    onChange={(e) => setSearch(e.target.value)}
                                />

                                <select
                                    value={typeFilter}
                                    onChange={(e) => setTypeFilter(e.target.value)}
                                >
                                    <option value="ALL">All Types</option>
                                    <option value="APARTMENT">Apartment</option>
                                    <option value="VILLA">Villa</option>
                                    <option value="COMMERCIAL">Commercial</option>
                                    <option value="LAND">Land</option>
                                </select>

                                <select
                                    value={statusFilter}
                                    onChange={(e) => setStatusFilter(e.target.value)}
                                >
                                    <option value="ALL">All Statuses</option>
                                    <option value="AVAILABLE">Available</option>
                                    <option value="RESERVED">Reserved</option>
                                    <option value="SOLD">Sold</option>
                                </select>

                            </div>



                            <div className="properties-table-card">

                                <div className="properties-table-header">
                                    <h2>All Properties</h2>

                                    <span>
                                        Total Properties: {filteredProperties.length}
                                    </span>
                                </div>

                                {loading ? (
                                    <p className="properties-loading">
                                        Loading properties...
                                    </p>
                                ) : (
                                    <div className="properties-table-wrapper">

                                        <table className="properties-table">

                                            <thead>
                                            <tr>
                                                <th>ID</th>
                                                <th>Title</th>
                                                <th>Type</th>
                                                <th>Price</th>
                                                <th>Area</th>
                                                <th>Bedrooms</th>
                                                <th>Location</th>
                                                <th>Status</th>
                                                <th>Actions</th>
                                            </tr>
                                            </thead>

                                            <tbody>
                                            {filteredProperties.length === 0 ? (
                                                <tr>
                                                    <td colSpan="9" className="properties-empty">
                                                        No properties found.
                                                    </td>
                                                </tr>
                                            ) : (
                                                filteredProperties.map((property) => (
                                                    <tr key={property.id}>
                                                        <td>{property.id}</td>

                                                        <td>{property.title}</td>

                                                        <td>{property.type}</td>

                                                        <td>{formatPrice(property.price)}</td>

                                                        <td>{property.area}</td>

                                                        <td>{property.bedrooms}</td>

                                                        <td>{property.location}</td>

                                                        <td>
                                                            {canManageProperties ? (
                                                                <select
                                                                    className={`property-status-select status-${(property.status || '').toLowerCase()}`}
                                                                    value={property.status || 'AVAILABLE'}
                                                                    onChange={(e) =>
                                                                        handleStatusChange(
                                                                            property.id,
                                                                            e.target.value
                                                                        )
                                                                    }
                                                                >
                                                                    <option value="AVAILABLE">Available</option>
                                                                    <option value="RESERVED">Reserved</option>
                                                                    <option value="SOLD">Sold</option>
                                                                </select>
                                                            ) : (
                                                                <span>
                                                                        {property.status || 'AVAILABLE'}
                                                                    </span>
                                                            )}
                                                        </td>

                                                        <td>
                                                            <div className="property-actions">

                                                                <button
                                                                    className="property-view-button"
                                                                    onClick={() =>
                                                                        handleViewDetails(property.id)
                                                                    }
                                                                >
                                                                    View
                                                                </button>

                                                                {canManageProperties && (
                                                                    <>
                                                                        <button
                                                                            className="property-edit-button"
                                                                            onClick={() => openEditForm(property)}
                                                                        >
                                                                            Edit
                                                                        </button>

                                                                        <button
                                                                            className="property-delete-button"
                                                                            onClick={() => handleDelete(property.id)}
                                                                        >
                                                                            Delete
                                                                        </button>
                                                                    </>
                                                                )}

                                                            </div>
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



            {showForm && canManageProperties && (
                <div
                    className="properties-modal-overlay"
                    onClick={closeForm}
                >
                    <div
                        className="properties-modal"
                        onClick={(e) => e.stopPropagation()}
                    >

                        <div className="properties-modal-header">
                            <div>
                                <h2>
                                    {editingId !== null ? 'Edit Property' : 'Add New Property'}
                                </h2>

                                <p>Enter the property information below.</p>
                            </div>

                            <button
                                className="property-modal-close"
                                onClick={closeForm}
                                disabled={saving}
                            >
                                ×
                            </button>
                        </div>

                        <form onSubmit={handleSubmit}>

                            <div className="property-form-field">
                                <label>Property Title</label>

                                <input
                                    type="text"
                                    name="title"
                                    placeholder="Enter property title"
                                    value={formData.title}
                                    onChange={handleChange}
                                    maxLength="255"
                                    required
                                />
                            </div>

                            <div className="property-form-field">
                                <label>Property Type</label>

                                <select
                                    name="type"
                                    value={formData.type}
                                    onChange={handleChange}
                                    required
                                >
                                    <option value="APARTMENT">Apartment</option>
                                    <option value="VILLA">Villa</option>
                                    <option value="COMMERCIAL">Commercial</option>
                                    <option value="LAND">Land</option>
                                </select>
                            </div>

                            <div className="property-form-row">

                                <div className="property-form-field">
                                    <label>Price</label>

                                    <input
                                        type="number"
                                        name="price"
                                        placeholder="Enter price"
                                        value={formData.price}
                                        onChange={handleChange}
                                        min="0.01"
                                        step="0.01"
                                        required
                                    />
                                </div>

                                <div className="property-form-field">
                                    <label>Area</label>

                                    <input
                                        type="number"
                                        name="area"
                                        placeholder="Enter area"
                                        value={formData.area}
                                        onChange={handleChange}
                                        min="0.01"
                                        step="0.01"
                                        required
                                    />
                                </div>

                            </div>

                            <div className="property-form-row">

                                <div className="property-form-field">
                                    <label>Bedrooms</label>

                                    <input
                                        type="number"
                                        name="bedrooms"
                                        placeholder="Number of bedrooms"
                                        value={formData.bedrooms}
                                        onChange={handleChange}
                                        min="0"
                                        step="1"
                                        required
                                    />
                                </div>

                                <div className="property-form-field">
                                    <label>Location</label>

                                    <input
                                        type="text"
                                        name="location"
                                        placeholder="Enter location"
                                        value={formData.location}
                                        onChange={handleChange}
                                        maxLength="255"
                                        required
                                    />
                                </div>

                            </div>

                            <div className="property-form-field">
                                <label>Description</label>

                                <textarea
                                    name="description"
                                    placeholder="Write a short description"
                                    value={formData.description}
                                    onChange={handleChange}
                                    maxLength="255"
                                />
                            </div>

                            {error && (
                                <p className="properties-error">{error}</p>
                            )}

                            <div className="property-form-actions">

                                <button
                                    type="button"
                                    className="property-cancel-button"
                                    onClick={closeForm}
                                    disabled={saving}
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    className="property-save-button"
                                    disabled={saving}
                                >
                                    {saving
                                        ? 'Saving...'
                                        : editingId !== null
                                            ? 'Update Property'
                                            : 'Save Property'}
                                </button>

                            </div>

                        </form>
                    </div>
                </div>
            )}


            {(detailsLoading || selectedProperty) && (
                <div
                    className="properties-modal-overlay"
                    onClick={closeDetails}
                >
                    <div
                        className="properties-modal property-details-modal"
                        onClick={(e) => e.stopPropagation()}
                    >

                        <div className="properties-modal-header">
                            <div>
                                <h2>Property Details</h2>
                                <p>Complete information about this property.</p>
                            </div>

                            <button
                                className="property-modal-close"
                                onClick={closeDetails}
                            >
                                ×
                            </button>
                        </div>

                        {detailsLoading ? (
                            <p className="properties-loading">
                                Loading property details...
                            </p>
                        ) : selectedProperty ? (
                            <div className="property-details-information">

                                <div className="property-details-title">
                                    <div className="property-details-icon">⌂</div>

                                    <div>
                                        <h3>{selectedProperty.title}</h3>
                                        <span>{selectedProperty.location}</span>
                                    </div>
                                </div>

                                <div className="property-info-item">
                                    <span>Property ID</span>
                                    <strong>{selectedProperty.id}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Property Type</span>
                                    <strong>{selectedProperty.type}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Price</span>
                                    <strong>{formatPrice(selectedProperty.price)}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Area</span>
                                    <strong>{selectedProperty.area}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Bedrooms</span>
                                    <strong>{selectedProperty.bedrooms}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Location</span>
                                    <strong>{selectedProperty.location}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Status</span>
                                    <strong>{selectedProperty.status}</strong>
                                </div>

                                <div className="property-info-item">
                                    <span>Description</span>
                                    <strong>
                                        {selectedProperty.description || 'No description available'}
                                    </strong>
                                </div>

                            </div>
                        ) : null}

                    </div>
                </div>
            )}

        </>
    );
}

export default Properties;
