// ========== VEHICLES PAGE LOGIC ==========

let allVehicles = [];

document.addEventListener('DOMContentLoaded', () => {
    loadVehicles();
});

async function loadVehicles() {
    const tableBody = document.getElementById('vehiclesTableBody');
    try {
        allVehicles = await ApiService.getAllVehicles();
        renderVehicles(allVehicles);
    } catch (error) {
        console.error('Error loading vehicles:', error);
        tableBody.innerHTML = `<tr><td colspan="7" class="error">Error: ${error.message}</td></tr>`;
    }
}

function renderVehicles(vehicles) {
    const tableBody = document.getElementById('vehiclesTableBody');
    tableBody.innerHTML = '';

    if (vehicles.length === 0) {
        tableBody.innerHTML = '<tr><td colspan="7" style="text-align:center;">No vehicles found.</td></tr>';
        return;
    }

    vehicles.forEach(v => {
        const tr = document.createElement('tr');
        // Check if user is admin to show Edit/Delete buttons
        // In a real app, you'd get roles from the JWT or a separate endpoint
        // Here we'll just try to show them and let the backend handle the 403 if they aren't admin
        tr.innerHTML = `
            <td>${v.id}</td>
            <td>${v.make}</td>
            <td>${v.model}</td>
            <td>${v.year}</td>
            <td><span class="badge">${v.licensePlate}</span></td>
            <td>${v.ownerUsername}</td>
            <td>
                <div class="actions">
                    <button class="btn-icon" onclick="openEditModal(${v.id})" title="Edit">✏️</button>
                    <button class="btn-icon text-danger" onclick="openDeleteModal(${v.id})" title="Delete">🗑️</button>
                </div>
            </td>
        `;
        tableBody.appendChild(tr);
    });
}

// ========== MODAL LOGIC ==========

function openAddModal() {
    document.getElementById('modalTitle').textContent = 'Register Vehicle';
    document.getElementById('vehicleForm').reset();
    document.getElementById('vehicleId').value = '';
    document.getElementById('vehicleModal').classList.add('active');
}

async function openEditModal(id) {
    try {
        const vehicle = await ApiService.getVehicleById(id);
        document.getElementById('modalTitle').textContent = 'Edit Vehicle';
        document.getElementById('vehicleId').value = vehicle.id;
        document.getElementById('vMake').value = vehicle.make;
        document.getElementById('vModel').value = vehicle.model;
        document.getElementById('vYear').value = vehicle.year;
        document.getElementById('vLicensePlate').value = vehicle.licensePlate;
        document.getElementById('vehicleModal').classList.add('active');
    } catch (error) {
        alert('Error fetching vehicle details: ' + error.message);
    }
}

function closeModal() {
    document.getElementById('vehicleModal').classList.remove('active');
}

async function handleSubmit(event) {
    event.preventDefault();
    const id = document.getElementById('vehicleId').value;
    const data = {
        make: document.getElementById('vMake').value,
        model: document.getElementById('vModel').value,
        year: parseInt(document.getElementById('vYear').value),
        licensePlate: document.getElementById('vLicensePlate').value
    };

    try {
        if (id) {
            await ApiService.updateVehicle(id, data);
            showToast('Vehicle updated successfully!');
        } else {
            await ApiService.registerVehicle(data);
            showToast('Vehicle registered successfully!');
        }
        closeModal();
        loadVehicles();
    } catch (error) {
        alert('Error: ' + error.message);
    }
}

// ========== DELETE LOGIC ==========

function openDeleteModal(id) {
    document.getElementById('deleteVehicleId').value = id;
    document.getElementById('deleteModal').classList.add('active');
}

function closeDeleteModal() {
    document.getElementById('deleteModal').classList.remove('active');
}

async function confirmDelete() {
    const id = document.getElementById('deleteVehicleId').value;
    try {
        await ApiService.deleteVehicle(id);
        showToast('Vehicle deleted successfully!');
        closeDeleteModal();
        loadVehicles();
    } catch (error) {
        alert('Error: ' + error.message);
    }
}
