
import { useEffect, useState } from 'react';

import Navbar from '../components/Navbar.jsx';
import Sidebar from '../components/Sidebar.jsx';

import {
    getDeals,
    getDealById,
    createDeal,
    confirmSale,
    cancelReservation
} from '../services/dealService.js';

import './Deals.css';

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

function Deals() {
    const [deals, setDeals] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [search, setSearch] = useState('');

    const [showForm, setShowForm] = useState(false);
    const [showDetails, setShowDetails] = useState(false);
    const [selectedDeal, setSelectedDeal] = useState(null);

    const [userRole] = useState(getCurrentRole());

    const [formData, setFormData] = useState({
        leadId: '',
        propertyId: '',
        price: '',
        notes: ''
    });

    const isAgent =
        userRole === 'AGENT' ||
        userRole === 'SALES_AGENT';

    const isManager =
        userRole === 'MANEGARE' ||
        userRole === 'MANAGER' ||
        userRole === 'SALES_MANAGER';

    useEffect(() => {
        loadDeals();
    }, []);


    const loadDeals = async () => {
        try {
            setLoading(true);
            setError('');

            const data = await getDeals();

            setDeals(
                Array.isArray(data)
                    ? data
                    : data?.content || []
            );

        } catch (err) {
            setError(err.message || 'Could not load deals.');
        } finally {
            setLoading(false);
        }
    };


    const handleInputChange = (e) => {
        const { name, value } = e.target;

        setFormData((previousData) => ({
            ...previousData,
            [name]: value
        }));
    };

    const handleCreateDeal = async (e) => {
        e.preventDefault();

        if (!isAgent) return;

        try {
            const newDeal = {
                leadId: Number(formData.leadId),
                propertyId: Number(formData.propertyId),
                price: Number(formData.price),
                notes: formData.notes
            };

            await createDeal(newDeal);

            setShowForm(false);

            setFormData({
                leadId: '',
                propertyId: '',
                price: '',
                notes: ''
            });

            await loadDeals();

        } catch (err) {
            alert(err.message || 'Could not create deal.');
        }
    };


    const handleViewDetails = async (id) => {
        try {
            const deal = await getDealById(id);

            setSelectedDeal(deal);
            setShowDetails(true);

        } catch (err) {
            alert(err.message || 'Could not load deal details.');
        }
    };


    const handleConfirmSale = async (id) => {
        if (!isManager) return;

        if (!window.confirm('Are you sure you want to confirm this sale?')) {
            return;
        }

        try {
            await confirmSale(id);

            alert('Sale confirmed successfully.');

            setShowDetails(false);
            await loadDeals();

        } catch (err) {
            alert(err.message || 'Could not confirm sale.');
        }
    };


    const handleCancelReservation = async (id) => {
        if (!isManager) return;

        if (!window.confirm('Are you sure you want to cancel this reservation?')) {
            return;
        }

        try {
            await cancelReservation(id);

            alert('Reservation cancelled successfully.');

            setShowDetails(false);
            await loadDeals();

        } catch (err) {
            alert(err.message || 'Could not cancel reservation.');
        }
    };


    const filteredDeals = deals.filter((deal) => {
        const searchText = search.toLowerCase();

        return (
            String(deal.id || '').toLowerCase().includes(searchText) ||
            String(deal.leadName || '').toLowerCase().includes(searchText) ||
            String(deal.propertyTitle || '').toLowerCase().includes(searchText) ||
            String(deal.status || '').toLowerCase().includes(searchText)
        );
    });

    return (
        <div className="deals-page">

            <Navbar />

            <div className="deals-layout">

                <Sidebar />

                <main className="deals-content">

                    <div className="deals-header">

                        <div>
                            <h1>Deals Management</h1>
                            <p>Manage and follow up on property deals.</p>
                        </div>

                        {isAgent && (
                            <button
                                className="deal-primary-btn"
                                onClick={() => setShowForm(true)}
                            >
                                + Create Deal
                            </button>
                        )}

                    </div>

                    <div className="deals-toolbar">

                        <input
                            type="text"
                            placeholder="Search by ID, lead, property or status..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />

                        <button
                            className="deal-refresh-btn"
                            onClick={loadDeals}
                        >
                            Refresh
                        </button>

                    </div>

                    <div className="deals-table-container">

                        {loading ? (
                            <p className="deals-message">Loading deals...</p>
                        ) : error ? (
                            <p className="deals-error">{error}</p>
                        ) : filteredDeals.length === 0 ? (
                            <p className="deals-message">No deals found.</p>
                        ) : (

                            <table className="deals-table">

                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>Lead</th>
                                    <th>Property</th>
                                    <th>Price</th>
                                    <th>Status</th>
                                    <th>Created At</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>

                                <tbody>

                                {filteredDeals.map((deal) => (

                                    <tr key={deal.id}>

                                        <td>#{deal.id}</td>

                                        <td>
                                            {deal.leadName || deal.leadId || '-'}
                                        </td>

                                        <td>
                                            {deal.propertyTitle || deal.propertyId || '-'}
                                        </td>

                                        <td>
                                            {deal.price != null
                                                ? Number(deal.price).toLocaleString()
                                                : '-'}
                                        </td>

                                        <td>
                                                <span
                                                    className={`deal-status ${String(
                                                        deal.status || 'unknown'
                                                    ).toLowerCase()}`}
                                                >
                                                    {deal.status || 'Unknown'}
                                                </span>
                                        </td>

                                        <td>
                                            {deal.createdAt
                                                ? new Date(deal.createdAt).toLocaleDateString()
                                                : '-'}
                                        </td>

                                        <td className="deal-actions">

                                            <button
                                                className="deal-view-btn"
                                                onClick={() => handleViewDetails(deal.id)}
                                            >
                                                View
                                            </button>

                                            {isManager && deal.status === 'RESERVED' && (
                                                <>
                                                    <button
                                                        className="deal-cancel-btn"
                                                        onClick={() => handleCancelReservation(deal.id)}
                                                    >
                                                        Cancel
                                                    </button>

                                                    <button
                                                        className="deal-confirm-btn"
                                                        onClick={() => handleConfirmSale(deal.id)}
                                                    >
                                                        Confirm Sale
                                                    </button>
                                                </>
                                            )}

                                        </td>

                                    </tr>

                                ))}

                                </tbody>

                            </table>

                        )}

                    </div>

                </main>

            </div>



            {showForm && isAgent && (

                <div className="deal-modal-overlay">

                    <div className="deal-modal">

                        <div className="deal-modal-header">

                            <h2>Create New Deal</h2>

                            <button onClick={() => setShowForm(false)}>
                                ×
                            </button>

                        </div>

                        <form onSubmit={handleCreateDeal}>

                            <label>Lead ID</label>

                            <input
                                type="number"
                                name="leadId"
                                value={formData.leadId}
                                onChange={handleInputChange}
                                required
                            />

                            <label>Property ID</label>

                            <input
                                type="number"
                                name="propertyId"
                                value={formData.propertyId}
                                onChange={handleInputChange}
                                required
                            />

                            <label>Deal Price</label>

                            <input
                                type="number"
                                name="price"
                                value={formData.price}
                                onChange={handleInputChange}
                                min="0"
                                required
                            />

                            <label>Notes</label>

                            <textarea
                                name="notes"
                                value={formData.notes}
                                onChange={handleInputChange}
                                rows="3"
                            />

                            <div className="deal-modal-actions">

                                <button
                                    type="button"
                                    className="deal-secondary-btn"
                                    onClick={() => setShowForm(false)}
                                >
                                    Cancel
                                </button>

                                <button
                                    type="submit"
                                    className="deal-primary-btn"
                                >
                                    Create Deal
                                </button>

                            </div>

                        </form>

                    </div>

                </div>

            )}



            {showDetails && selectedDeal && (

                <div className="deal-modal-overlay">

                    <div className="deal-modal">

                        <div className="deal-modal-header">

                            <h2>Deal Details</h2>

                            <button onClick={() => setShowDetails(false)}>
                                ×
                            </button>

                        </div>

                        <div className="deal-details">

                            <p>
                                <strong>Deal ID:</strong> {selectedDeal.id}
                            </p>

                            <p>
                                <strong>Lead:</strong> {selectedDeal.leadName || selectedDeal.leadId || '-'}
                            </p>

                            <p>
                                <strong>Property:</strong> {selectedDeal.propertyTitle || selectedDeal.propertyId || '-'}
                            </p>

                            <p>
                                <strong>Price:</strong> {selectedDeal.price ?? '-'}
                            </p>

                            <p>
                                <strong>Status:</strong> {selectedDeal.status || '-'}
                            </p>

                            <p>
                                <strong>Notes:</strong> {selectedDeal.notes || '-'}
                            </p>

                        </div>

                        {isManager && selectedDeal.status === 'RESERVED' && (

                            <div className="deal-modal-actions">

                                <button
                                    className="deal-cancel-btn"
                                    onClick={() => handleCancelReservation(selectedDeal.id)}
                                >
                                    Cancel Reservation
                                </button>

                                <button
                                    className="deal-confirm-btn"
                                    onClick={() => handleConfirmSale(selectedDeal.id)}
                                >
                                    Confirm Sale
                                </button>

                            </div>

                        )}

                    </div>

                </div>

            )}

        </div>
    );
}

export default Deals;
