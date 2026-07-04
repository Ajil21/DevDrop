/**
 * DevDrop API client — attaches JWT from localStorage to every request.
 */
const API_BASE = window.DEVDROP_API_BASE || '';

const TOKEN_KEY = 'devdrop_token';
const USER_KEY = 'devdrop_user';

function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

function setAuth(token, user) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
}

function clearAuth() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

function getStoredUser() {
  const raw = localStorage.getItem(USER_KEY);
  return raw ? JSON.parse(raw) : null;
}

function isLoggedIn() {
  return !!getToken();
}

function isAdmin() {
  const user = getStoredUser();
  return user && user.role === 'ADMIN';
}

async function apiRequest(path, options = {}) {
  const headers = { ...(options.headers || {}) };

  if (!(options.body instanceof FormData)) {
    headers['Content-Type'] = headers['Content-Type'] || 'application/json';
  }

  const token = getToken();
  if (token) {
    headers['Authorization'] = 'Bearer ' + token;
  }

  const response = await fetch(API_BASE + path, { ...options, headers });

  if (response.status === 401) {
    clearAuth();
    if (!window.location.pathname.includes('login.html')) {
      window.location.href = 'login.html';
    }
    throw new Error('Unauthorized');
  }

  if (!response.ok) {
    let message = 'Request failed';
    try {
      const err = await response.json();
      message = err.message || message;
    } catch (_) { /* empty body */ }
    throw new Error(message);
  }

  if (response.status === 204) return null;

  const contentType = response.headers.get('Content-Type') || '';
  if (contentType.includes('application/json')) {
    return response.json();
  }
  return response;
}

const api = {
  register: (data) => apiRequest('/api/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  login: (data) => apiRequest('/api/auth/login', { method: 'POST', body: JSON.stringify(data) }),
  me: () => apiRequest('/api/auth/me'),

  getSubjects: () => apiRequest('/api/subjects'),

  getNotes: (params) => {
    const qs = new URLSearchParams();
    if (params.search) qs.set('search', params.search);
    if (params.subjectId) qs.set('subjectId', params.subjectId);
    if (params.type) qs.set('type', params.type);
    qs.set('page', params.page ?? 0);
    qs.set('size', params.size ?? 10);
    return apiRequest('/api/notes?' + qs.toString());
  },

  getNote: (id) => apiRequest('/api/notes/' + id),

  uploadNote: (formData) => apiRequest('/api/notes', { method: 'POST', body: formData }),

  downloadNote: (id) => apiRequest('/api/notes/' + id + '/download'),

  likeNote: (id) => apiRequest('/api/notes/' + id + '/like', { method: 'POST' }),

  unlikeNote: (id) => apiRequest('/api/notes/' + id + '/like', { method: 'DELETE' }),

  adminStats: () => apiRequest('/api/admin/stats'),
  adminUsers: () => apiRequest('/api/admin/users'),
  adminDeleteNote: (id) => apiRequest('/api/admin/notes/' + id, { method: 'DELETE' }),
  adminBanUser: (id) => apiRequest('/api/admin/users/' + id + '/ban', { method: 'PUT' }),
};

function renderNav() {
  const nav = document.getElementById('main-nav');
  if (!nav) return;

  const user = getStoredUser();
  let html = '<a href="index.html">Browse</a>';

  if (isLoggedIn()) {
    html += '<a href="upload.html">Upload</a>';
    if (isAdmin()) {
      html += '<a href="admin.html">Admin</a>';
    }
    html += '<span style="color:var(--muted)">' + (user ? user.username : '') + '</span>';
    html += '<button class="link" id="logout-btn">Logout</button>';
  } else {
    html += '<a href="login.html">Login</a>';
    html += '<a href="register.html">Register</a>';
  }

  nav.innerHTML = html;

  const logoutBtn = document.getElementById('logout-btn');
  if (logoutBtn) {
    logoutBtn.addEventListener('click', () => {
      clearAuth();
      window.location.href = 'index.html';
    });
  }
}

document.addEventListener('DOMContentLoaded', renderNav);
