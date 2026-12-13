
import axiosClient from '../api/axiosClient';


export const getDeals = async () => {
    const response = await axiosClient.get('/deals');
    return response.data;
};


export const getDealById = async (id) => {
    const response = await axiosClient.get(`/deals/${id}`);
    return response.data;
};


export const createDeal = async (dealData) => {
    const response = await axiosClient.post('/deals', dealData);
    return response.data;
};


export const confirmSale = async (id) => {
    const response = await axiosClient.patch(`/deals/${id}/confirm-sale`);
    return response.data;
};


export const cancelReservation = async (id) => {
    const response = await axiosClient.patch(`/deals/${id}/cancel-reservation`);
    return response.data;
};
