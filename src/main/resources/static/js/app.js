// ======================
// VARIABLES GLOBALES
// ======================
let currentToken = null;
let currentUser = null;

// ======================
// ELEMENTOS DEL DOM
// ======================
const loginSection = document.getElementById('login-section');
const personasSection = document.getElementById('personas-section');
const loginForm = document.getElementById('login-form');
const personaForm = document.getElementById('persona-form');
const personasTableBody = document.getElementById('personas-table-body');
const logoutBtn = document.getElementById('logout-btn');
const cancelBtn = document.getElementById('cancel-btn');
const userInfoSpan = document.getElementById('user-info');
const loginErrorDiv = document.getElementById('login-error');

// ======================
// CONFIGURACIÓN
// ======================
const API_BASE = 'http://localhost:8080';

// ======================
// FUNCIONES AUXILIARES
// ======================

// Muestra un mensaje de error
function showError(message) {
    loginErrorDiv.textContent = message;
    loginErrorDiv.classList.remove('d-none');
    setTimeout(() => {
        loginErrorDiv.classList.add('d-none');
    }, 3000);
}

// Realiza una solicitud fetch con el token JWT
async function fetchWithToken(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers
    };
    if (currentToken) {
        headers['Authorization'] = `Bearer ${currentToken}`;
    }
    const response = await fetch(url, {
        ...options,
        headers
    });
    if (response.status === 401) {
        logout();
        showError('Sesión expirada. Por favor, inicia sesión nuevamente.');
        throw new Error('Unauthorized');
    }
    return response;
}

// Obtiene el color del badge según el rol
function getBadgeColor(rol) {
    switch (rol) {
        case 'ADMIN': return 'bg-danger';
        case 'ASESOR': return 'bg-primary';
        default: return 'bg-secondary';
    }
}

// ======================
// FUNCIONES DE PERSONAS
// ======================

// Carga la lista de personas
async function cargarPersonas() {
    try {
        const response = await fetchWithToken(`${API_BASE}/api/personas`);
        if (!response.ok) throw new Error('No se pudieron cargar las personas');
        const personas = await response.json();
        personasTableBody.innerHTML = '';
        personas.forEach(persona => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${persona.id}</td>
                <td>${persona.nombre}</td>
                <td>${persona.correo}</td>
                <td><span class="badge ${getBadgeColor(persona.rol)}">${persona.rol}</span></td>
                <td>
                    <button class="btn btn-sm btn-info edit-btn" data-id="${persona.id}">Editar</button>
                    <button class="btn btn-sm btn-danger delete-btn" data-id="${persona.id}">Eliminar</button>
                </td>
            `;
            personasTableBody.appendChild(row);
        });
        // Agregar event listeners a los botones de editar y eliminar
        document.querySelectorAll('.edit-btn').forEach(btn => {
            btn.addEventListener('click', () => editarPersona(btn.dataset.id));
        });
        document.querySelectorAll('.delete-btn').forEach(btn => {
            btn.addEventListener('click', () => eliminarPersona(btn.dataset.id));
        });
    } catch (error) {
        console.error('Error al cargar personas:', error);
        showError('Error al cargar personas');
    }
}

// Edita una persona
async function editarPersona(id) {
    try {
        const response = await fetchWithToken(`${API_BASE}/api/personas/${id}`);
        if (!response.ok) throw new Error('No se pudo cargar la persona');
        const persona = await response.json();
        document.getElementById('persona-id').value = persona.id;
        document.getElementById('nombre').value = persona.nombre;
        document.getElementById('direccion').value = persona.direccion || '';
        document.getElementById('telefono').value = persona.telefono || '';
        document.getElementById('correo').value = persona.correo;
        document.getElementById('rol').value = persona.rol;
        document.getElementById('password').value = '';
    } catch (error) {
        console.error('Error al editar persona:', error);
        showError('Error al editar persona');
    }
}

// Elimina una persona
async function eliminarPersona(id) {
    if (!confirm('¿Estás seguro de que deseas eliminar esta persona?')) return;
    try {
        const response = await fetchWithToken(`${API_BASE}/api/personas/${id}`, {
            method: 'DELETE'
        });
        if (!response.ok) throw new Error('No se pudo eliminar la persona');
        cargarPersonas();
    } catch (error) {
        console.error('Error al eliminar persona:', error);
        showError('Error al eliminar persona');
    }
}

// Limpia el formulario de persona
function limpiarFormulario() {
    document.getElementById('persona-id').value = '';
    document.getElementById('nombre').value = '';
    document.getElementById('direccion').value = '';
    document.getElementById('telefono').value = '';
    document.getElementById('correo').value = '';
    document.getElementById('password').value = '';
    document.getElementById('rol').value = 'USUARIO';
}

// ======================
// FUNCIONES DE AUTENTICACIÓN
// ======================

// Maneja el login
async function handleLogin(event) {
    event.preventDefault();
    const correo = document.getElementById('correo-login').value;
    const password = document.getElementById('password-login').value;
    try {
        const response = await fetch(`${API_BASE}/home/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ correo, password })
        });
        if (!response.ok) {
            const errorData = await response.json();
            showError(errorData.message || 'Correo o contraseña incorrectos');
            return;
        }
        const data = await response.json();
        currentToken = data.token;
        currentUser = { correo: data.correo, rol: data.rol };
        loginSection.classList.add('d-none');
        personasSection.classList.remove('d-none');
        userInfoSpan.textContent = `${data.correo} (${data.rol})`;
        cargarPersonas();
    } catch (error) {
        showError('Error al iniciar sesión');
        console.error('Error:', error);
    }
}

// Maneja el formulario de persona
async function handlePersonaForm(event) {
    event.preventDefault();
    const id = document.getElementById('persona-id').value;
    const persona = {
        nombre: document.getElementById('nombre').value,
        direccion: document.getElementById('direccion').value,
        telefono: document.getElementById('telefono').value,
        correo: document.getElementById('correo').value,
        password: document.getElementById('password').value,
        rol: document.getElementById('rol').value
    };
    try {
        let response;
        if (id) {
            response = await fetchWithToken(`${API_BASE}/api/personas/${id}`, {
                method: 'PUT',
                body: JSON.stringify(persona)
            });
        } else {
            response = await fetchWithToken(`${API_BASE}/api/personas`, {
                method: 'POST',
                body: JSON.stringify(persona)
            });
        }
        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.message || 'No se pudo guardar la persona');
        }
        limpiarFormulario();
        cargarPersonas();
    } catch (error) {
        console.error('Error al guardar persona:', error);
        showError(error.message || 'Error al guardar persona');
    }
}

// Cierra la sesión
function logout() {
    currentToken = null;
    currentUser = null;
    loginSection.classList.remove('d-none');
    personasSection.classList.add('d-none');
    limpiarFormulario();
    userInfoSpan.textContent = '';
}

// ======================
// EVENT LISTENERS
// ======================
loginForm.addEventListener('submit', handleLogin);
personaForm.addEventListener('submit', handlePersonaForm);
logoutBtn.addEventListener('click', logout);
cancelBtn.addEventListener('click', limpiarFormulario);

// ======================
// INICIALIZACIÓN
// ======================
document.addEventListener('DOMContentLoaded', () => {
    if (!currentToken) {
        loginSection.classList.remove('d-none');
        personasSection.classList.add('d-none');
    }
});