
import axiosClient from '../api/axiosClient';


export async function getUsers(page = 0, size = 10, signal) {
    const response = await axiosClient.get('/admin/users', {
        signal,
        params: {
            page,
            size
        }
    });

    return response.data;
}


export async function createUser(userData) {
    const response = await axiosClient.post('/admin/users', userData);

    return response.data;
}


export async function updateUserRole(userId, role) {
    const response = await axiosClient.patch(
        `/admin/users/${userId}/role`,
        { role }
    );

    return response.data;
}

export async function updateUserStatus(userId, status) {
    const response = await axiosClient.patch(
        `/admin/users/${userId}/status`,
        { status }
    );

    return response.data;
}
