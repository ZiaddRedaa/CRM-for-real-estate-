
import axiosClient from '../api/axiosClient';


// Suppress exact copies of the old seed records in databases that already contain them.
const oldSeedProperties = [
    ['Apartment in New Cairo', 'APARTMENT', 2500000, 150, 3, 'New Cairo', 'Third floor, finished, close to services'],
    ['Villa in Sheikh Zayed', 'VILLA', 9000000, 400, 5, 'Sheikh Zayed', 'Standalone villa with garden'],
    ['Shop in Nasr City', 'COMMERCIAL', 3200000, 80, 0, 'Nasr City', 'Ground floor shop on main street']
];

export async function getProperties(signal) {
    const response = await axiosClient.get('/properties', { signal });
    return response.data.filter(({ title, type, price, area, bedrooms, location, description }) => {
        const fields = [title, type, price, area, bedrooms, location, description];
        return !oldSeedProperties.some((seed) => seed.every((value, index) => value === fields[index]));
    });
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
