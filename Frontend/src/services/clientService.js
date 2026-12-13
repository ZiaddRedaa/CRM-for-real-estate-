
import axiosClient from '../api/axiosClient';


export async function getClients() {
    const response = await axiosClient.get('/clients');
    return response.data;
}


export async function getClientById(clientId) {
    const response = await axiosClient.get(`/clients/${clientId}`);
    return response.data;
}


export async function createClient(clientData) {
    const response = await axiosClient.post('/clients', clientData);
    return response.data;
}
