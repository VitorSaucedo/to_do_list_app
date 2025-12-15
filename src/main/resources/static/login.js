async function login() {
    const login = document.getElementById('loginUser').value;
    const password = document.getElementById('loginPass').value;

    const response = await fetch('/auth/login', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({login, password})
    });

    if(response.ok) {
        const data = await response.json();
        localStorage.setItem('token', data.token); // Salva token
        window.location.href = 'index.html'; // Vai pro app
    } else {
        alert('Login inválido');
    }
}