const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api';

let token = localStorage.getItem('admin_token') || '';
let adminUser = JSON.parse(localStorage.getItem('admin_user') || 'null');

clearSession();

function buildQuery(params = {}) {
  const query = new URLSearchParams();
  Object.keys(params).forEach((key) => {
    const value = params[key];
    if (value !== undefined && value !== null && value !== '') {
      query.append(key, value);
    }
  });
  const text = query.toString();
  return text ? `?${text}` : '';
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
    body: options.body ? JSON.stringify(options.body) : undefined
  });
  const result = await response.json().catch(() => ({ code: response.status, message: '服务器响应异常' }));
  if (!response.ok || result.code !== 200) {
    throw new Error(result.message || '请求失败');
  }
  return result.data;
}

export function getSession() {
  return { token, adminUser };
}

export function clearSession() {
  token = '';
  adminUser = null;
  localStorage.removeItem('admin_token');
  localStorage.removeItem('admin_user');
}

export async function login(data) {
  const result = await request('/user/login', { method: 'POST', body: data });
  token = result.token;
  adminUser = result.user;
  localStorage.setItem('admin_token', token);
  localStorage.setItem('admin_user', JSON.stringify(adminUser));
  return result;
}

export const api = {
  overview: () => request('/stats/overview'),
  users: (params) => request(`/user/list${buildQuery(params)}`),
  createUser: (data) => request('/user/admin', { method: 'POST', body: data }),
  updateUser: (id, data) => request(`/user/admin/${id}`, { method: 'PUT', body: data }),
  deleteUser: (id) => request(`/user/admin/${id}`, { method: 'DELETE' }),
  updateUserRole: (userId, role) => request('/user/role', { method: 'PUT', body: { userId, role } }),
  merchants: (params) => request(`/merchant/list${buildQuery(params)}`),
  createMerchant: (data) => request('/merchant/admin', { method: 'POST', body: data }),
  updateMerchant: (id, data) => request(`/merchant/admin/${id}`, { method: 'PUT', body: data }),
  auditMerchant: (id, status, rejectReason = '') => request('/merchant/audit', { method: 'PUT', body: { id, status, rejectReason } }),
  deleteMerchant: (id) => request(`/merchant/${id}`, { method: 'DELETE' }),
  categories: (params) => request(`/category/admin/list${buildQuery(params)}`),
  createCategory: (data) => request('/category', { method: 'POST', body: data }),
  updateCategoryStatus: (id, status) => request(`/category/${id}/status`, { method: 'PUT', body: { status } }),
  reviews: (params) => request(`/review/admin/list${buildQuery(params)}`),
  auditReview: (id, status, reason = '') => request(`/review/${id}/audit`, { method: 'PUT', body: { status, reason } }),
  orders: (params) => request(`/order/admin/list${buildQuery(params)}`),
  deleteOrder: (id) => request(`/order/admin/${id}`, { method: 'DELETE' })
};
