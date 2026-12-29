const loginForm = document.querySelector("#login-form");
const loginNotice = document.querySelector("#login-notice");

loginForm.addEventListener("submit", async event => {
    event.preventDefault();
    const submit = loginForm.querySelector('button[type="submit"]');
    submit.disabled = true;
    loginNotice.hidden = true;
    try {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (!csrfResponse.ok) throw new Error("Não foi possível iniciar uma sessão segura.");
        const csrf = await csrfResponse.json();
        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: { "Content-Type": "application/json", [csrf.headerName]: csrf.token },
            body: JSON.stringify({
                username: loginForm.elements.username.value,
                password: loginForm.elements.password.value
            })
        });
        const result = await response.json().catch(() => null);
        if (!response.ok) throw new Error(result?.message || "Não foi possível entrar.");
        window.location.assign("/");
    } catch (error) {
        loginNotice.textContent = error.message || "Não foi possível entrar.";
        loginNotice.hidden = false;
    } finally {
        submit.disabled = false;
    }
});