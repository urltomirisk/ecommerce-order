const API_URL = '/items';

const form = document.getElementById('order-form');
const idInput = document.getElementById('order-id');
const nameInput = document.getElementById('customerName');
const productInput = document.getElementById('product');
const priceInput = document.getElementById('totalPrice');
const submitBtn = document.getElementById('submit-btn');
const cancelBtn = document.getElementById('cancel-btn');
const tableBody = document.getElementById('orders-body');
const message = document.getElementById('message');

function showMessage(text, isSuccess) {
    message.textContent = text;
    message.className = isSuccess ? 'success' : '';
}

function resetForm() {
    form.reset();
    idInput.value = '';
    submitBtn.textContent = 'Add order';
    cancelBtn.classList.add('hidden');
}

async function loadOrders() {
    try {
        const response = await fetch(API_URL);
        const orders = await response.json();
        renderOrders(orders);
    } catch (err) {
        showMessage('Could not load orders', false);
    }
}

function renderOrders(orders) {
    tableBody.innerHTML = '';
    if (orders.length === 0) {
        const row = document.createElement('tr');
        const cell = document.createElement('td');
        cell.colSpan = 5;
        cell.textContent = 'No orders yet';
        row.appendChild(cell);
        tableBody.appendChild(row);
        return;
    }

    orders.forEach((order) => {
        const row = document.createElement('tr');

        [order.id, order.customerName, order.product, Number(order.totalPrice).toFixed(2)].forEach(
            (value) => {
                const cell = document.createElement('td');
                cell.textContent = value;
                row.appendChild(cell);
            }
        );

        const actionsCell = document.createElement('td');
        actionsCell.className = 'actions';

        const editBtn = document.createElement('button');
        editBtn.textContent = 'Edit';
        editBtn.className = 'small secondary';
        editBtn.addEventListener('click', () => startEdit(order));

        const deleteBtn = document.createElement('button');
        deleteBtn.textContent = 'Delete';
        deleteBtn.className = 'small danger';
        deleteBtn.addEventListener('click', () => deleteOrder(order.id));

        actionsCell.appendChild(editBtn);
        actionsCell.appendChild(deleteBtn);
        row.appendChild(actionsCell);
        tableBody.appendChild(row);
    });
}

function startEdit(order) {
    idInput.value = order.id;
    nameInput.value = order.customerName;
    productInput.value = order.product;
    priceInput.value = order.totalPrice;
    submitBtn.textContent = 'Save changes';
    cancelBtn.classList.remove('hidden');
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

async function deleteOrder(id) {
    if (!confirm('Delete order #' + id + '?')) {
        return;
    }
    try {
        const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
        const data = await response.json();
        if (!response.ok) {
            showMessage(data.error, false);
            return;
        }
        showMessage('Order deleted', true);
        loadOrders();
    } catch (err) {
        showMessage('Could not delete order', false);
    }
}

form.addEventListener('submit', async (event) => {
    event.preventDefault();

    const payload = {
        customerName: nameInput.value,
        product: productInput.value,
        totalPrice: priceInput.value
    };

    const id = idInput.value;
    const url = id ? `${API_URL}/${id}` : API_URL;
    const method = id ? 'PUT' : 'POST';

    try {
        const response = await fetch(url, {
            method,
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });
        const data = await response.json();
        if (!response.ok) {
            showMessage(data.error, false);
            return;
        }
        showMessage(id ? 'Order updated' : 'Order created', true);
        resetForm();
        loadOrders();
    } catch (err) {
        showMessage('Could not save order', false);
    }
});

cancelBtn.addEventListener('click', () => {
    resetForm();
    showMessage('', true);
});

loadOrders();