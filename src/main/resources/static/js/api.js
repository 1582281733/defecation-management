const TOKEN_KEY = 'shulv_token';

export function getToken() {
    return localStorage.getItem(TOKEN_KEY) || '';
}

export function setToken(token) {
    localStorage.setItem(TOKEN_KEY, token);
}

export function clearToken() {
    localStorage.removeItem(TOKEN_KEY);
}

export async function api(path, options) {
    const headers = { Accept: 'application/json' };
    if (options && options.body) {
        headers['Content-Type'] = 'application/json';
    }
    const token = getToken();
    if (token) {
        headers.Authorization = 'Bearer ' + token;
    }
    const response = await fetch(path, {
        method: (options && options.method) || 'GET',
        headers: headers,
        body: options && options.body ? JSON.stringify(options.body) : undefined,
        cache: 'no-store'
    });
    const data = await readBody(response);
    if (response.status === 401 && !isPublicAuth(path)) {
        clearToken();
        if (location.hash !== '#/login') {
            location.hash = '#/login';
        }
        throw new Error((data && data.message) || '请先登录');
    }
    if (!response.ok) {
        throw new Error((data && data.message) || '请求失败');
    }
    return data;
}

function isPublicAuth(path) {
    return path === '/api/auth/login' || path === '/api/auth/register';
}

async function readBody(response) {
    const text = await response.text();
    if (!text) {
        return null;
    }
    try {
        return JSON.parse(text);
    } catch (error) {
        return { message: '服务暂时没有响应' };
    }
}
