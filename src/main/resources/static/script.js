const API_URL = '/api/tasks';

const token = localStorage.getItem('token');
if (!token) {
    window.location.href = 'login.html';
}

document.addEventListener('DOMContentLoaded', () => {
    fetchTasks();
});

async function authFetch(url, options = {}) {
    const headers = {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
        ...options.headers
    };

    const response = await fetch(url, { ...options, headers });

    if (response.status === 401 || response.status === 403) {
        logout();
        return null;
    }

    return response;
}

function logout() {
    localStorage.removeItem('token');
    window.location.href = 'login.html';
}

async function fetchTasks(filter = 'all') {
    let url = API_URL;
    if (filter === 'pending') url += '/pending';
    if (filter === 'finished') url += '/finished';

    try {
        const response = await authFetch(url);

        if (response) {
            const tasks = await response.json();
            renderTasks(tasks);
        }
    } catch (error) {
        console.error('Erro ao buscar tarefas:', error);
    }
}

async function createTask() {
    const nameInput = document.getElementById('taskName');
    const descInput = document.getElementById('taskDesc');

    if (!nameInput.value.trim()) {
        alert("O nome da tarefa é obrigatório!");
        return;
    }

    const newTask = {
        name: nameInput.value,
        description: descInput.value,
        isFinished: false
    };

    try {
        const response = await authFetch(API_URL, {
            method: 'POST',
            body: JSON.stringify(newTask)
        });

        if (response && response.ok) {
            nameInput.value = '';
            descInput.value = '';
            fetchTasks(getCurrentFilter());
        } else if (response) {
            const errorData = await response.json();
            if(errorData.errors) {
                alert(errorData.errors[0].message);
            } else {
                alert('Erro ao criar tarefa.');
            }
        }
    } catch (error) {
        console.error('Erro:', error);
    }
}

async function toggleTask(id) {
    try {
        const response = await authFetch(`${API_URL}/${id}/toggle`, {
            method: 'PATCH'
        });
        if (response && response.ok) fetchTasks(getCurrentFilter());
    } catch (error) {
        console.error('Erro ao mudar status:', error);
    }
}

async function deleteTask(id) {
    if(!confirm("Tem certeza que deseja excluir esta tarefa?")) return;

    try {
        const response = await authFetch(`${API_URL}/${id}`, {
            method: 'DELETE'
        });
        if (response && (response.ok || response.status === 204)) {
            fetchTasks(getCurrentFilter());
        }
    } catch (error) {
        console.error('Erro ao deletar:', error);
    }
}

async function saveEdit() {
    const id = document.getElementById('editId').value;
    const name = document.getElementById('editName').value;
    const description = document.getElementById('editDesc').value;

    const updatedTask = {
        name: name,
        description: description,
        creationDate: null
    };

    try {
        const response = await authFetch(`${API_URL}/${id}`, {
            method: 'PUT',
            body: JSON.stringify(updatedTask)
        });

        if (response && response.ok) {
            closeModal();
            fetchTasks(getCurrentFilter());
        } else if (response) {
            alert("Erro ao atualizar tarefa");
        }
    } catch (error) {
        console.error(error);
    }
}

function renderTasks(tasks) {
    const list = document.getElementById('taskList');
    list.innerHTML = '';

    if(tasks.length === 0) {
        list.innerHTML = '<li style="text-align:center; padding: 20px; color: #999;">Nenhuma tarefa encontrada.</li>';
        return;
    }

    tasks.forEach(task => {
        const li = document.createElement('li');
        // Mantendo a correção do isFinished
        li.className = `task-item ${task.isFinished ? 'finished' : ''}`;

        const date = new Date(task.creationDate).toLocaleDateString('pt-BR');

        li.innerHTML = `
            <div class="task-info">
                <span class="task-name">${task.name}</span>
                <span class="task-desc">${task.description || ''}</span>
                <span class="task-date"><i class="far fa-clock"></i> ${date}</span>
            </div>
            <div class="actions">
                <button class="btn-icon btn-check" onclick="toggleTask(${task.id})" title="${task.isFinished ? 'Reabrir' : 'Concluir'}">
                    <i class="fas ${task.isFinished ? 'fa-undo' : 'fa-check'}"></i>
                </button>
                <button class="btn-icon btn-edit" onclick="openModal(${task.id}, '${escapeHtml(task.name)}', '${escapeHtml(task.description || '')}')" title="Editar">
                    <i class="fas fa-pen"></i>
                </button>
                <button class="btn-icon btn-delete" onclick="deleteTask(${task.id})" title="Excluir">
                    <i class="fas fa-trash"></i>
                </button>
            </div>
        `;
        list.appendChild(li);
    });
}

function filterTasks(type, btnElement) {
    if(btnElement) {
        document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
        btnElement.classList.add('active');
    }
    fetchTasks(type);
}

function getCurrentFilter() {
    const activeBtn = document.querySelector('.filter-btn.active');
    if (activeBtn && activeBtn.innerText === 'Pendentes') return 'pending';
    if (activeBtn && activeBtn.innerText === 'Concluídas') return 'finished';
    return 'all';
}

function openModal(id, name, desc) {
    document.getElementById('editId').value = id;
    document.getElementById('editName').value = name;
    document.getElementById('editDesc').value = desc;

    const modal = document.getElementById('editModal');
    modal.style.display = 'flex';
}

function closeModal() {
    document.getElementById('editModal').style.display = 'none';
}

window.onclick = function(event) {
    const modal = document.getElementById('editModal');
    if (event.target == modal) {
        closeModal();
    }
}

function escapeHtml(text) {
    if(!text) return "";
    return text
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}