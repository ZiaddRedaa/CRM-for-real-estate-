import { useEffect, useState } from 'react';
import { isManager, useSession } from '../Utils/permissions';
import { changeDealStage, createDeal, getDeals } from '../services/dealService';
import './Deals.css';

const stages = {
    INQUIRY: 'Inquiry',
    VIEWING: 'Viewing',
    NEGOTIATION: 'Negotiation',
    CONTRACT: 'Contract',
    CLOSED: 'Closed',
    LOST: 'Lost'
};

const nextStages = {
    INQUIRY: 'VIEWING',
    VIEWING: 'NEGOTIATION',
    NEGOTIATION: 'CONTRACT',
    CONTRACT: 'CLOSED'
};

function Deals() {
    const { user } = useSession();
    const agent = user.role === 'AGENT';
    const manager = isManager(user.role);
    const agentId = agent ? user.id : undefined;

    const [deals, setDeals] = useState(null);
    const [search, setSearch] = useState('');
    const [error, setError] = useState('');
    const [loadError, setLoadError] = useState('');
    const [revision, setRevision] = useState(0);
    const [saving, setSaving] = useState(false);
    const [showForm, setShowForm] = useState(false);
    const [selectedDeal, setSelectedDeal] = useState(null);
    const [stage, setStage] = useState('');
    const [price, setPrice] = useState('');

    useEffect(() => {
        const controller = new AbortController();
        getDeals(agentId, controller.signal).then(setDeals).catch((error) => {
            if (!controller.signal.aborted) setLoadError(error.message);
        });
        return () => controller.abort();
    }, [agentId, revision]);

    async function handleCreate(event) {
        event.preventDefault();
        const form = new FormData(event.currentTarget);
        setSaving(true);
        setError('');
        try {
            const created = await createDeal({
                clientId: Number(form.get('clientId')),
                propertyId: Number(form.get('propertyId')),
                agentId
            });
            setDeals((previous) => previous && [...previous, created]);
            setShowForm(false);
            if (loadError) refreshDeals();
        } catch (error) {
            setError(error.message);
        } finally {
            setSaving(false);
        }
    }

    function openStageForm(deal) {
        setError('');
        setSelectedDeal(deal);
        setStage(nextStages[deal.stage]);
        setPrice('');
    }

    async function handleStageChange(event) {
        event.preventDefault();
        setSaving(true);
        setError('');
        try {
            const updated = await changeDealStage(selectedDeal.id, stage, stage === 'CLOSED' ? Number(price) : undefined);
            setDeals((previous) => previous.map((deal) => deal.id === updated.id ? updated : deal));
            setSelectedDeal(null);
        } catch (error) {
            setError(error.message);
        } finally {
            setSaving(false);
        }
    }

    function refreshDeals() {
        setLoadError('');
        setDeals(null);
        setRevision((value) => value + 1);
    }

    const term = search.trim().toLowerCase();
    const filteredDeals = deals?.filter((deal) =>
        [deal.id, deal.clientId, deal.propertyId, stages[deal.stage]].some((value) =>
            String(value).toLowerCase().includes(term)
        )
    );

    return (
        <section className="deals-page deals-content">
            <header className="deals-header">
                <h1>{agent ? 'My Deals' : 'Deals'}</h1>
                {agent && <button type="button" className="deal-primary-btn" disabled={!deals} onClick={() => {
                    setError('');
                    setShowForm(true);
                }}>Add Deal</button>}
            </header>
            <div className="deals-toolbar">
                <input type="search" aria-label="Search deals" placeholder="Search by deal, client, property or stage"
                    value={search} onChange={(event) => setSearch(event.target.value)} />
                <button type="button" className="deal-refresh-btn" onClick={refreshDeals}>Refresh</button>
            </div>
            {loadError && <p className="deals-error" role="alert">{loadError}</p>}
            {!deals && !loadError && <p className="deals-message" role="status">Loading deals...</p>}
            {filteredDeals?.length === 0 && <p className="deals-message">No deals found.</p>}
            {filteredDeals?.length > 0 && (
                <div className="deals-table-container">
                    <table className="deals-table">
                        <thead>
                            <tr><th>Deal ID</th><th>Client ID</th><th>Property ID</th><th>Agent ID</th>
                                <th>Stage</th><th>Agreed Price</th><th>Created</th><th>Closed</th>
                                {manager && <th>Actions</th>}</tr>
                        </thead>
                        <tbody>
                            {filteredDeals.map((deal) => (
                                <tr key={deal.id}>
                                    <td>{deal.id}</td><td>{deal.clientId}</td><td>{deal.propertyId}</td><td>{deal.agentId}</td>
                                    <td><span className={`deal-status ${deal.stage.toLowerCase()}`}>{stages[deal.stage]}</span></td>
                                    <td>{deal.agreedPrice ?? 'Pending'}</td>
                                    <td>{new Date(deal.createdAt).toLocaleDateString()}</td>
                                    <td>{deal.closedAt ? new Date(deal.closedAt).toLocaleDateString() : ''}</td>
                                    {manager && (
                                        <td>{nextStages[deal.stage] && (
                                            <button type="button" className="deal-view-btn" onClick={() => openStageForm(deal)}>
                                                Update Stage
                                            </button>
                                        )}</td>
                                    )}
                                </tr>
                            ))}
                        </tbody>
                    </table>
                </div>
            )}
            {showForm && (
                <div className="deal-modal-overlay">
                    <section className="deal-modal" role="dialog" aria-modal="true" aria-labelledby="add-deal-title">
                        <header className="deal-modal-header"><h2 id="add-deal-title">Add Deal</h2></header>
                        <form onSubmit={handleCreate}>
                            <label htmlFor="deal-client-id">Client ID</label>
                            <input id="deal-client-id" name="clientId" type="number" min="1" required />
                            <label htmlFor="deal-property-id">Property ID</label>
                            <input id="deal-property-id" name="propertyId" type="number" min="1" required />
                            {error && <p className="deals-error" role="alert">{error}</p>}
                            <div className="deal-modal-actions">
                                <button type="button" className="deal-secondary-btn" disabled={saving} onClick={() => setShowForm(false)}>Cancel</button>
                                <button type="submit" className="deal-primary-btn" disabled={saving}>Save Deal</button>
                            </div>
                        </form>
                    </section>
                </div>
            )}
            {selectedDeal && (
                <div className="deal-modal-overlay">
                    <section className="deal-modal" role="dialog" aria-modal="true" aria-labelledby="deal-stage-title">
                        <header className="deal-modal-header"><h2 id="deal-stage-title">Update Deal Stage</h2></header>
                        <form onSubmit={handleStageChange}>
                            <label htmlFor="deal-stage">Next Stage</label>
                            <select id="deal-stage" value={stage} onChange={(event) => setStage(event.target.value)}>
                                <option value={nextStages[selectedDeal.stage]}>{stages[nextStages[selectedDeal.stage]]}</option>
                                <option value="LOST">Lost</option>
                            </select>
                            {stage === 'CLOSED' && (
                                <>
                                    <label htmlFor="deal-price">Agreed Price</label>
                                    <input id="deal-price" type="number" min="0.01" step="0.01" value={price}
                                        onChange={(event) => setPrice(event.target.value)} required />
                                </>
                            )}
                            {error && <p className="deals-error" role="alert">{error}</p>}
                            <div className="deal-modal-actions">
                                <button type="button" className="deal-secondary-btn" disabled={saving} onClick={() => setSelectedDeal(null)}>Cancel</button>
                                <button type="submit" className="deal-primary-btn" disabled={saving}>Save Stage</button>
                            </div>
                        </form>
                    </section>
                </div>
            )}
        </section>
    );
}

export default Deals;
