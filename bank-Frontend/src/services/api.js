import axios from 'axios';

const api = axios.create({
    baseURL: 'http://localhost:8080/api',
    headers: { 'Content-Type': 'application/json' }
});

export const getAccounts = () => api.get('/accounts');
export const createAccount = (payload) => api.post('/accounts', payload);
export const deposit = (accountId, payload) => api.post(`/accounts/${accountId}/deposit`, payload);
export const withdraw = (accountId, payload) => api.post(`/accounts/${accountId}/withdraw`, payload);
export const transfer = (payload) => api.post('/accounts/transfer', payload);
export const getTransfers = (accountId) => api.get(`/accounts/${accountId}/transfers`);
