
import axiosClient from '../api/axiosClient';


export async function getProfile() {
    const response = await axiosClient.get('/users/me');

    return response.data;
}


export async function updateProfile(profileData) {
    const response = await axiosClient.patch('/users/me', profileData);

    return response.data;
}
