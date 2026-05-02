// ========== API Service Layer ==========
// All fetch() calls to the backend REST API with JWT Authentication

const API_BASE = '/api';

// ========== AUTH HELPERS ==========
function getAuthHeaders() {
    const token = sessionStorage.getItem('jwtToken');
    const headers = { 'Content-Type': 'application/json' };
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }
    return headers;
}

function checkAuth() {
    if (!sessionStorage.getItem('jwtToken')) {
        window.location.href = '/login.html';
        return false;
    }
    return true;
}

function logout() {
    sessionStorage.removeItem('jwtToken');
    sessionStorage.removeItem('username');
    window.location.href = '/login.html';
}

function getUsername() {
    return sessionStorage.getItem('username') || 'User';
}

// ========== API RESPONSE HANDLER ==========
async function handleResponse(response) {
    if (response.status === 401 || response.status === 403) {
        sessionStorage.removeItem('jwtToken');
        sessionStorage.removeItem('username');
        window.location.href = '/login.html';
        throw new Error('Session expired. Please login again.');
    }
    
    const responseData = await response.json().catch(() => ({}));
    
    if (!response.ok) {
        if (responseData.errors) {
            const msgs = Object.entries(responseData.errors)
                .map(([field, msg]) => `${field}: ${msg}`)
                .join('\n');
            throw new Error(msgs);
        }
        throw new Error(responseData.message || 'Request failed');
    }
    return responseData; // Returns the full ApiResponse object
}

const ApiService = {

    // ========== VEHICLE ENDPOINTS ==========

    getAllVehicles: async function () {
        const response = await fetch(`${API_BASE}/vehicles`, {
            headers: getAuthHeaders()
        });
        const result = await handleResponse(response);
        // Pageable response structure: result.data.content
        return result.data.content || [];
    },

    getVehicleById: async function (id) {
        const response = await fetch(`${API_BASE}/vehicles/${id}`, {
            headers: getAuthHeaders()
        });
        const result = await handleResponse(response);
        return result.data;
    },

    registerVehicle: async function (data) {
        const response = await fetch(`${API_BASE}/vehicles`, {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify(data)
        });
        const result = await handleResponse(response);
        return result.data;
    },

    updateVehicle: async function (id, data) {
        const response = await fetch(`${API_BASE}/vehicles/${id}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify(data)
        });
        const result = await handleResponse(response);
        return result.data;
    },

    deleteVehicle: async function (id) {
        const response = await fetch(`${API_BASE}/vehicles/${id}`, {
            method: 'DELETE',
            headers: getAuthHeaders()
        });
        await handleResponse(response);
        return true;
    }
};

// ========== DASHBOARD UI LOGIC ==========
if (window.location.pathname === '/' || window.location.pathname.endsWith('index.html')) {
    document.addEventListener('DOMContentLoaded', async () => {
        if (!checkAuth()) return;

        document.getElementById('welcomeUser').textContent = getUsername();

        try {
            const vehicles = await ApiService.getAllVehicles();

            // Update stats
            document.getElementById('totalVehicles').textContent = vehicles.length;

            // Update table
            const tableBody = document.getElementById('recentVehiclesBody');
            tableBody.innerHTML = '';

            if (vehicles.length === 0) {
                tableBody.innerHTML = '<tr><td colspan="5" style="text-align:center;">No vehicles found. Register your first vehicle!</td></tr>';
                return;
            }

            // Show last 5 vehicles
            const recent = vehicles.slice(-5).reverse();
            recent.forEach(v => {
                const tr = document.createElement('tr');
                tr.innerHTML = `
                    <td>${v.make}</td>
                    <td>${v.model}</td>
                    <td>${v.year}</td>
                    <td><span class="badge">${v.licensePlate}</span></td>
                    <td>${v.ownerUsername}</td>
                `;
                tableBody.appendChild(tr);
            });

        } catch (error) {
            console.error('Dashboard error:', error);
            alert('Error loading dashboard data: ' + error.message);
        }
    });
}

// ========== TOAST NOTIFICATION ==========
function showToast(message, type = 'success') {
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    container.appendChild(toast);

    setTimeout(() => {
        toast.remove();
    }, 3000);
}

// ========== FORMAT HELPERS ==========
function formatSalary(amount) {
    if (!amount) return '—';
    return '₹' + Number(amount).toLocaleString('en-IN');
}

function formatDate(dateStr) {
    if (!dateStr) return '—';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
}
