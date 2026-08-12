async function loadAccounts() {
    try {
        const accounts = await apiCall('/api/accounts');
        const tbody = document.getElementById('accounts-list');
        if (accounts.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5">No accounts found</td></tr>';
            return;
        }
        tbody.innerHTML = accounts.map(account => `
            <tr>
                <td>${account.name}</td>
                <td>${account.type}</td>
                <td>${account.currency}</td>
                <td>${formatCurrency(account.balance)}</td>
                <td>${formatDate(account.createdAt)}</td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Failed to load accounts:', error);
    }
}

document.getElementById('account-form').addEventListener('submit', async (e) => {
    e.preventDefault();
    const formData = new FormData(e.target);
    const account = {
        name: formData.get('name'),
        type: formData.get('type'),
        currency: formData.get('currency'),
        balance: parseFloat(formData.get('balance')) || 0,
    };
    try {
        await apiCall('/api/accounts', 'POST', account);
        closeModal('account-modal');
        e.target.reset();
        showAlert('Account created successfully');
        loadAccounts();
    } catch (error) {
        // Error already shown
    }
});

document.addEventListener('DOMContentLoaded', loadAccounts);
