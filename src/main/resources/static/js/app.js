const API_BASE = '';

let currentPage = 'dashboard';

function showAlert(message, type = 'success') {
    const alert = document.createElement('div');
    alert.className = `alert ${type}`;
    alert.textContent = message;
    document.body.appendChild(alert);
    setTimeout(() => alert.remove(), 3000);
}

async function apiCall(endpoint, method = 'GET', data = null) {
    const options = {
        method,
        headers: {
            'Content-Type': 'application/json',
        },
    };
    if (data) {
        options.body = JSON.stringify(data);
    }
    try {
        const response = await fetch(`${API_BASE}${endpoint}`, options);
        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.message || 'Request failed');
        }
        return await response.json();
    } catch (error) {
        showAlert(error.message, 'error');
        throw error;
    }
}

async function loadDashboard() {
    try {
        const data = await apiCall('/api/dashboard');
        document.getElementById('total-balance').textContent = formatCurrency(data.totalBalance);
        document.getElementById('monthly-income').textContent = formatCurrency(data.monthlyIncome);
        document.getElementById('monthly-expenses').textContent = formatCurrency(data.monthlyExpenses);
        document.getElementById('net-savings').textContent = formatCurrency(data.netSavings);
        document.getElementById('budget-utilization').textContent = data.budgetUtilization + '%';
        document.getElementById('total-transactions').textContent = data.totalTransactions;

        const tbody = document.getElementById('recent-transactions');
        if (data.recentTransactions && data.recentTransactions.length > 0) {
            tbody.innerHTML = data.recentTransactions.map(t => `
                <tr>
                    <td>${t.date || ''}</td>
                    <td>${t.description || ''}</td>
                    <td>${formatCurrency(t.amount)}</td>
                    <td>${t.type || ''}</td>
                    <td>${t.account?.name || ''}</td>
                </tr>
            `).join('');
        } else {
            tbody.innerHTML = '<tr><td colspan="5">No transactions</td></tr>';
        }
    } catch (error) {
        console.error('Failed to load dashboard:', error);
    }
}

function formatCurrency(amount) {
    if (amount === null || amount === undefined) return '$0.00';
    return '$' + parseFloat(amount).toFixed(2);
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    return new Date(dateStr).toLocaleDateString();
}

document.addEventListener('DOMContentLoaded', () => {
    loadDashboard();
});
