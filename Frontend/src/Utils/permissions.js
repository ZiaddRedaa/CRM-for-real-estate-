export const getUserRole = () => {
    const user = JSON.parse(localStorage.getItem('user') || '{}');

    return (
        user.role ||
        localStorage.getItem('role') ||
        ''
    ).toUpperCase();
};

export const isAdmin = () => {
    return getUserRole() === 'ADMIN';
};

export const isManager = () => {
    return getUserRole() === 'SALES_MANAGER';
};

export const isAgent = () => {
    return getUserRole() === 'SALES_AGENT';
};