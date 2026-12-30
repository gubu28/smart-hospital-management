/* ============================================================================
   SMART HOSPITAL APPOINTMENT AND PATIENT MANAGEMENT SYSTEM
   Core JavaScript API Client & Session Manager
   ============================================================================ */

const API_BASE = 'http://localhost:8080/api';

const App = {
    // Session State Management
    getToken() {
        return localStorage.getItem('hospital_token');
    },
    getUser() {
        const userStr = localStorage.getItem('hospital_user');
        return userStr ? JSON.parse(userStr) : null;
    },
    getPatient() {
        const pStr = localStorage.getItem('hospital_patient');
        return pStr ? JSON.parse(pStr) : null;
    },
    setSession(token, user, patient) {
        localStorage.setItem('hospital_token', token);
        localStorage.setItem('hospital_user', JSON.stringify(user));
        if (patient) {
            localStorage.setItem('hospital_patient', JSON.stringify(patient));
        }
    },
    clearSession() {
        localStorage.removeItem('hospital_token');
        localStorage.removeItem('hospital_user');
        localStorage.removeItem('hospital_patient');
    },

    // HTTP Fetch Wrapper
    async request(endpoint, options = {}) {
        const token = App.getToken();
        const headers = {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        };
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        try {
            const res = await fetch(`${API_BASE}${endpoint}`, {
                ...options,
                headers
            });
            const data = await res.json();
            if (!res.ok) {
                throw new Error(data.error || 'Server request failed.');
            }
            return data;
        } catch (err) {
            console.error('API Error:', err);
            throw err;
        }
    },

    // UI Helpers
    showAlert(msg, type = 'danger', containerId = 'alert-box') {
        const box = document.getElementById(containerId);
        if (box) {
            box.innerHTML = `<div class="card" style="border-left: 4px solid var(--${type}-color); padding: 1rem; margin-bottom: 1rem;">
                <p style="color: var(--${type}-color); font-weight: 600;">${msg}</p>
            </div>`;
            setTimeout(() => { box.innerHTML = ''; }, 5000);
        } else {
            alert(msg);
        }
    },

    initNavbar() {
        const user = App.getUser();
        const nav = document.getElementById('navbar-actions');
        if (!nav) return;

        if (user) {
            let dashboardLink = '#';
            if (user.role === 'PATIENT') dashboardLink = 'patient-dashboard.html';
            else if (user.role === 'DOCTOR') dashboardLink = 'doctor-dashboard.html';
            else if (user.role === 'ADMIN') dashboardLink = 'admin-dashboard.html';

            nav.innerHTML = `
                <li><a href="${dashboardLink}" class="btn btn-outline">Dashboard (${user.role})</a></li>
                <li><button onclick="App.logout()" class="btn btn-danger">Logout</button></li>
            `;
        } else {
            nav.innerHTML = `
                <li><a href="login.html" class="btn btn-outline">Login</a></li>
                <li><a href="register.html" class="btn btn-primary">Register</a></li>
            `;
        }
    },

    async logout() {
        try {
            await App.request('/auth/logout', { method: 'POST' });
        } catch (e) {}
        App.clearSession();
        window.location.href = 'index.html';
    }
};

document.addEventListener('DOMContentLoaded', () => {
    App.initNavbar();
});
