let authorization = null;

export const setGroupingCredentials = (username, password) => {
    authorization = username && password
        ? `Basic ${btoa(unescape(encodeURIComponent(`${username}:${password}`)))}`
        : null;
};

export const groupingConfig = () => authorization
    ? { headers: { Authorization: authorization } }
    : {};
