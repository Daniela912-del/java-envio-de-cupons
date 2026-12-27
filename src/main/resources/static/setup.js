const setupForm = document.querySelector("#setup-form");
const setupNotice = document.querySelector("#setup-notice");
const invitationToken = new URLSearchParams(window.location.hash.slice(1)).get("token");

history.replaceState(null, "", window.location.pathname + window.location.search);

function showSetupNotice(message, success = false) {
    setupNotice.textContent = message;
    setupNotice.classList.toggle("success", success);
    setupNotice.hidden = false;
}

if (!invitationToken) {
    setupForm.hidden = true;
    showSetupNotice("O convite está inválido ou expirou. Peça um novo convite à pessoa administradora.");
}

setupForm.addEventListener("submit", async event => {
    event.preventDefault();
    const submit = setupForm.querySelector('button[type="submit"]');
    submit.disabled = true;
    try {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (!csrfResponse.ok) throw new Error("Não foi possível iniciar a configuração da senha.");
        const csrf = await csrfResponse.json();
        const response = await fetch("/api/auth/activate", {
            method: "POST",
            headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
            body: JSON.stringify({
                token: invitationToken,
                password: setupForm.elements.password.value,
                confirmPassword: setupForm.elements.confirmPassword.value
            })
        });
        const result = await response.json().catch(() => null);
        if (!response.ok) throw new Error(result?.message || "Não foi possível ativar o acesso.");
        setupForm.hidden = true;
        showSetupNotice("Acesso ativado. Agora você pode entrar com seu nome de usuário e senha.", true);
        const login = document.createElement("a");
        login.className = "button button-primary";
        login.href = "/login";
        login.textContent = "Entrar";
        setupNotice.append(document.createElement("br"), login);
    } catch (error) {
        showSetupNotice(error.message);
    } finally {
        submit.disabled = false;
    }
});