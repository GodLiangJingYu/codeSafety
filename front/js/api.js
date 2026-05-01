const API_BASE = 'http://localhost:8080/api/v1';

class ApiService {
    constructor() {
        this.baseUrl = API_BASE;
    }

    async request(endpoint, options = {}) {
        const url = `${this.baseUrl}${endpoint}`;
        const config = {
            headers: {
                'Content-Type': 'application/json',
                ...options.headers,
            },
            ...options,
        };

        try {
            const response = await fetch(url, config);
            const data = await response.json();

            if (data.code === 200) {
                return data.data;
            }

            if (data.code === 401) {
                window.location.href = '/login';
                throw new Error('未登录');
            }

            throw new Error(data.message || '请求失败');
        } catch (error) {
            console.error('API Error:', error);
            throw error;
        }
    }

    get(endpoint, params = {}) {
        const queryString = new URLSearchParams(params).toString();
        const url = queryString ? `${endpoint}?${queryString}` : endpoint;
        return this.request(url, { method: 'GET' });
    }

    post(endpoint, data) {
        return this.request(endpoint, {
            method: 'POST',
            body: JSON.stringify(data),
        });
    }

    postForm(endpoint, formData) {
        return fetch(`${this.baseUrl}${endpoint}`, {
            method: 'POST',
            body: formData,
        })
            .then(response => response.json())
            .then(data => {
                if (data.code === 200) {
                    return data.data;
                }
                throw new Error(data.message || '请求失败');
            });
    }

    getHealth() {
        return this.get('/health');
    }

    getModelStatus() {
        return this.get('/model/status');
    }

    detectCode(code, fileName = '', language = '') {
        return this.post('/detect', { code, fileName, language });
    }

    detectFile(formData) {
        return this.postForm('/detect/file', formData);
    }

    getHistory(page = 0, size = 10) {
        return this.get('/history', { page, size });
    }

    getHistoryDetail(id) {
        return this.get(`/history/${id}`);
    }
}

const api = new ApiService();
