import axios from 'axios';

const apiBaseUrl = (() => {
  if (typeof window === 'undefined') return '/api';
  const { protocol, hostname } = window.location;
  if (hostname === 'localhost' || hostname === '127.0.0.1') return '/api';
  return `${protocol}//${hostname}:8080/api`;
})();

const client = axios.create({
  baseURL: apiBaseUrl,
  timeout: 45000
});

client.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers = config.headers || {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 || error.response?.status === 403) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    }
    return Promise.reject(error);
  }
);

function normalizeAnalytics(dto) {
  if (!dto) return {
    totalInterviews: 0,
    attendedInterviews: 0,
    pendingInterviews: 0,
    averageScore: 0,
    strongAreas: [],
    weakAreas: [],
    skillPerformance: {},
    progress: [],
    recommendations: []
  };
  const progress = Array.isArray(dto.progress) ? dto.progress : [];
  return {
    totalInterviews: dto.totalInterviews ?? 0,
    attendedInterviews: dto.attendedInterviews ?? dto.totalInterviews ?? 0,
    pendingInterviews: dto.pendingInterviews ?? 0,
    averageScore: dto.averageScore ?? 0,
    strongAreas: Array.isArray(dto.strongAreas) ? dto.strongAreas : [],
    weakAreas: Array.isArray(dto.weakAreas) ? dto.weakAreas : [],
    skillPerformance: dto.skillPerformance || {},
    progress,
    recommendations: Array.isArray(dto.recommendations) ? dto.recommendations : []
  };
}

export const authApi = {
  login: async (payload) => (await client.post('/auth/login', payload)).data,
  register: async (payload) => (await client.post('/auth/register', payload)).data
};

export const resumeApi = {
  list: async () => (await client.get('/resumes')).data,
  upload: async (file) => {
    const form = new FormData();
    form.append('file', file);
    return (await client.post('/resumes', form, { headers: { 'Content-Type': 'multipart/form-data' } })).data;
  }
};

export const interviewApi = {
  generate: async (payload) => (await client.post('/interviews/generate', payload)).data,
  list: async () => (await client.get('/interviews')).data,
  submit: async (id, answers) => (await client.post(`/interviews/${id}/submit`, { answers })).data,
  result: async (id) => (await client.get(`/interviews/${id}/result`)).data
};

export const analyticsApi = {
  get: async () => normalizeAnalytics((await client.get('/analytics')).data)
};

export const adminApi = {
  overview: async () => (await client.get('/admin/overview')).data,
  users: async () => (await client.get('/admin/users')).data
};

export const chatApi = {
  ask: async (message) => (await client.post('/chat', { message })).data
};

const api = { mode: 'backend' };
export default api;
