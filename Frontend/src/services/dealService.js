import axiosClient from '../api/axiosClient';

export async function getDeals(agentId, signal) {
    const response = await axiosClient.get('/deals', { params: { agentId }, signal });
    return response.data;
}

export async function createDeal(dealData) {
    const response = await axiosClient.post('/deals', dealData);
    return response.data;
}

export async function changeDealStage(id, stage, agreedPrice) {
    const response = await axiosClient.put(`/deals/${id}/stage`, { stage, agreedPrice });
    return response.data;
}
