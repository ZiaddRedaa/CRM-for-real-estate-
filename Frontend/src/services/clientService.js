
import axiosClient from '../api/axiosClient';


export async function getClients(signal) {
    const response = await axiosClient.get('/clients', { signal });
    return response.data;
}


export async function getClientById(clientId, signal) {
    const response = await axiosClient.get(`/clients/${clientId}`, { signal });
    return response.data;
}


export async function createClient(clientData) {
    const response = await axiosClient.post('/clients', clientData);
    return response.data;
}
