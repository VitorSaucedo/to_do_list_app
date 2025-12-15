async function register() {
    const loginInput = document.getElementById('regUser');
    const passInput = document.getElementById('regPass');

    const loginValue = loginInput.value;
    const passwordValue = passInput.value;

    if (!loginValue || !passwordValue) {
        alert("Por favor, preencha usuário e senha.");
        return;
    }

    try {
        const response = await fetch('/auth/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                login: loginValue,
                password: passwordValue
            })
        });

        if (response.ok) {
            alert("Conta criada com sucesso! Você será redirecionado para o login.");
            window.location.href = 'login.html';
        } else {
            // Se o backend retornar erro (ex: usuário já existe)
            // O ideal seria o backend retornar uma mensagem JSON, mas se for 400 genérico:
            if (response.status === 400) {
                alert("Erro: Usuário já existe ou dados inválidos.");
            } else {
                alert("Erro ao criar conta. Tente novamente.");
            }
        }
    } catch (error) {
        console.error("Erro de conexão:", error);
        alert("Não foi possível conectar ao servidor.");
    }
}async function register() {
    const loginInput = document.getElementById('regUser');
    const passInput = document.getElementById('regPass');

    const loginValue = loginInput.value;
    const passwordValue = passInput.value;

    if (!loginValue || !passwordValue) {
        alert("Por favor, preencha usuário e senha.");
        return;
    }

    try {
        const response = await fetch('/auth/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                login: loginValue,
                password: passwordValue
            })
        });

        if (response.ok) {
            alert("Conta criada com sucesso! Você será redirecionado para o login.");
            window.location.href = 'login.html';
        } else {
            // Se o backend retornar erro (ex: usuário já existe)
            // O ideal seria o backend retornar uma mensagem JSON, mas se for 400 genérico:
            if (response.status === 400) {
                alert("Erro: Usuário já existe ou dados inválidos.");
            } else {
                alert("Erro ao criar conta. Tente novamente.");
            }
        }
    } catch (error) {
        console.error("Erro de conexão:", error);
        alert("Não foi possível conectar ao servidor.");
    }
}