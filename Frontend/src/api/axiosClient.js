
import axios from 'axios';

const axiosClient = axios.create({
    baseURL: '/api',
    headers: {
        'Content-Type': 'application/json'
    }
});

// Add the token automatically to requests
axiosClient.interceptors.request.use((config) => {
    const token = localStorage.getItem('accessToken');

    if (token && config.url !== '/auth/login') {
        config.headers.Authorization = `Bearer ${token}`;
    }

    return config;
});

// Handle errors
axiosClient.interceptors.response.use(
    (response) => response,
    (error) => {
        const status = error.response?.status;
        const token = localStorage.getItem('accessToken');
        if (status === 401 && token && error.config?.headers?.Authorization === `Bearer ${token}`) {
            window.dispatchEvent(new Event('crm:session-expired'));
        }

        const message =
            error.response?.data?.message ||
            (status === 401 && error.config?.url === '/auth/login' ? 'Invalid email or password.' : '') ||
            (status === 403 ? 'You do not have permission to perform this action.' : '') ||
            'Something went wrong. Please try again.';

        return Promise.reject(Object.assign(new Error(message), { status }));
    }
);

export default axiosClient;
