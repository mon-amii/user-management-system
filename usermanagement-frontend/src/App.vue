
<script setup>
import { ref, onMounted } from 'vue';
import api from './services/api';

const users = ref([]);
const loading = ref(false);
const errorMessage = ref('');
const successMessage = ref('');

const form = ref({
  id: null,
  name: '',
  email: '',
  age: ''
});

const isEditing = ref(false);

// Retrieve all users from the backend
const fetchUsers = async () => {
  loading.value = true;
  errorMessage.value = '';

  try {
    const response = await api.get('/users');
    users.value = response.data;
  } catch (error) {
    errorMessage.value = 'Failed to load users. Check the backend connection.';
    console.error(error);
  } finally {
    loading.value = false;
  }
};

// Add a new user
const addUser = async () => {
  try {
    await api.post('/users', {
      name: form.value.name,
      email: form.value.email,
      age: form.value.age === '' ? null : Number(form.value.age)
    });

    successMessage.value = 'User added successfully!';
    resetForm();
    await fetchUsers();
  } catch (error) {
    errorMessage.value = 'Failed to add user. The email may already exist.';
  }
};

// Load a user's information into the form
const editUser = (user) => {
  form.value = { ...user };
  isEditing.value = true;
  successMessage.value = '';
  errorMessage.value = '';
};

// Update an existing user
const updateUser = async () => {
  try {
    await api.put(`/users/${form.value.id}`, {
      name: form.value.name,
      email: form.value.email,
      age: form.value.age === '' ? null : Number(form.value.age)
    });

    successMessage.value = 'User updated successfully!';
    resetForm();
    await fetchUsers();
  } catch (error) {
    errorMessage.value = 'Failed to update user.';
  }
};

// Delete a user
const deleteUser = async (id) => {
  if (!confirm('Are you sure you want to delete this user?')) return;

  try {
    await api.delete(`/users/${id}`);
    successMessage.value = 'User deleted successfully!';
    await fetchUsers();
  } catch (error) {
    errorMessage.value = 'Failed to delete user.';
  }
};

// Clear the form
const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    email: '',
    age: ''
  };
  isEditing.value = false;
};

// Load users when the page opens
onMounted(fetchUsers);
</script>

<template>
  <div class="container">
    <header>
      <h1>User Management System</h1>
      <p>Manage your users in one place</p>
    </header>

    <section class="form-card">
      <h2>{{ isEditing ? 'Edit User' : 'Add New User' }}</h2>

      <form @submit.prevent="isEditing ? updateUser() : addUser()">
        <input
          v-model="form.name"
          type="text"
          placeholder="Full Name"
          required
        />

        <input
          v-model="form.email"
          type="email"
          placeholder="Email Address"
          required
        />

        <input
          v-model="form.age"
          type="number"
          min="0"
          placeholder="Age"
        />

        <div class="form-actions">
          <button type="submit" class="primary-btn">
            {{ isEditing ? 'Update User' : 'Add User' }}
          </button>

          <button
            v-if="isEditing"
            type="button"
            class="secondary-btn"
            @click="resetForm"
          >
            Cancel
          </button>
        </div>
      </form>
    </section>

    <p v-if="successMessage" class="success">{{ successMessage }}</p>
    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>

    <section class="table-card">
      <h2>Users List</h2>

      <p v-if="loading">Loading users...</p>

      <table v-else>
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Email</th>
            <th>Age</th>
            <th>Actions</th>
          </tr>
        </thead>

        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.name }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.age ?? '-' }}</td>
            <td>
              <button class="edit-btn" @click="editUser(user)">
                Edit
              </button>

              <button class="delete-btn" @click="deleteUser(user.id)">
                Delete
              </button>
            </td>
          </tr>

          <tr v-if="users.length === 0">
            <td colspan="5">No users found.</td>
          </tr>
        </tbody>
      </table>
    </section>
  </div>
</template>

<style>
* {
  box-sizing: border-box;
}

body {
  margin: 0;
  font-family: Arial, sans-serif;
  background: #f3f6fa;
  color: #243447;
}

.container {
  max-width: 1100px;
  margin: 40px auto;
  padding: 20px;
}

header {
  margin-bottom: 30px;
}

header h1 {
  color: #17365d;
  margin-bottom: 8px;
}

header p {
  color: #68778a;
  margin-top: 3;
}

.form-card,
.table-card {
  background: white;
  padding: 25px;
  margin-bottom: 25px;
  border-radius: 10px;
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.06);
}

h2 {
  color: #17365d;
  margin-top: 0;
}

form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

input {
  flex: 1;
  min-width: 180px;
  padding: 12px;
  border: 1px solid #ccd5df;
  border-radius: 6px;
}

button {
  border: none;
  padding: 10px 15px;
  border-radius: 5px;
  cursor: pointer;
  color: white;
}

.primary-btn {
  background: #1f4e79;
}

.secondary-btn {
  background: #68778a;
}

.edit-btn {
  background: #0f8190;
  margin-right: 5px;
}

.delete-btn {
  background: #c0392b;
}

.success {
  color: #21804a;
}

.error {
  color: #c0392b;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 14px;
  text-align: left;
  border-bottom: 1px solid #e5eaf0;
}

th {
  background: #edf3f8;
  color: #17365d;
}

@media (max-width: 650px) {
  .table-card {
    overflow-x: auto;
  }

  table {
    min-width: 600px;
  }
}
</style>
