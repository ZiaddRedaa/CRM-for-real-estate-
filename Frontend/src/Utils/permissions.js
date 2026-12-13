import { createContext, useContext } from 'react';

export const SessionContext = createContext(null);

export function useSession() {
    return useContext(SessionContext);
}

export function isManager(role) {
    // Auth sends MANEGARE for existing and newly created managers.
    return role === 'MANEGARE' || role === 'MANAGER';
}

export function canViewClients(role) {
    return role === 'ADMIN' || isManager(role);
}

export function getHomePath(role) {
    if (role === 'ADMIN') return '/admin';
    if (isManager(role)) return '/clients';
    if (role === 'AGENT') return '/clients/new';
    return '/profile';
}
