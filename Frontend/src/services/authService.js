

import axiosClient from '../api/axiosClient';

export async function loginUser(email, password) {
    const response = await axiosClient.post('/auth/login', {
        email: email,
        password: password
    });

    return response.data;
}
