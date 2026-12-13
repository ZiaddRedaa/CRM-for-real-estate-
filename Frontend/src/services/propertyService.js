
import axiosClient from '../api/axiosClient';


export async function getProperties() {
    const response = await axiosClient.get('/properties');
    return response.data;
}


export async function getPropertyById(id) {
    const response = await axiosClient.get(`/properties/${id}`);
    return response.data;
}


export async function createProperty(propertyData) {
    const response = await axiosClient.post('/properties', propertyData);
    return response.data;
}


export async function updateProperty(id, propertyData) {
    const response = await axiosClient.put(`/properties/${id}`, propertyData);
    return response.data;
}


export async function changePropertyStatus(id, status) {
    const response = await axiosClient.put(
        `/properties/${id}/status/${status}`
    );
    return response.data;
}


export async function deleteProperty(id) {
    await axiosClient.delete(`/properties/${id}`);
}


export async function getPropertiesByStatus(status) {
    const response = await axiosClient.get(`/properties/status/${status}`);
    return response.data;
}


export async function getPropertiesByType(type) {
    const response = await axiosClient.get(`/properties/type/${type}`);
    return response.data;
}


export async function searchProperties(location) {
    const response = await axiosClient.get('/properties/search', {
        params: { location }
    });
    return response.data;
}
