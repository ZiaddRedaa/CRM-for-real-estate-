
import axiosClient from '../api/axiosClient';


export async function getProfile(signal) {
    const response = await axiosClient.get('/users/me', { signal });

    return response.data;
}


export async function updateProfile(profileData) {
    const response = await axiosClient.patch('/users/me', profileData);

    return response.data;
}
