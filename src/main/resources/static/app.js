const routes = {
    clientes: "/api/clientes",
    cupons: "/api/cupons",
    envios: "/api/envios-cupons",
    invitations: "/api/auth/invitations"
};

const data = { clientes: [], cupons: [], envios: [] };
const notice = document.querySelector("#notice");
const demoMode = window.location.hostname.endsWith(".github.io")
    || new URLSearchParams(window.location.search).get("demo") === "1";
const defaultCouponTitle = "Uma oferta especial para você!";
const defaultCouponMessage = "Aproveite {desconto}% de desconto usando o código {codigo}.";

function localDateString(date = new Date()) {
    return new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
}

function setDefaultCouponValidity() {
    const validity = document.querySelector('#coupon-form [name="validade"]');
    const defaultDate = new Date();
    defaultDate.setDate(defaultDate.getDate() + 7);
    validity.value = localDateString(defaultDate);
}

function couponPreviewText() {
    const form = document.querySelector("#coupon-form");
    const code = form.elements.codigo.value.trim() || "BEMVINDO10";
    const discount = form.elements.descontoPercentual.value
        ? Number(form.elements.descontoPercentual.value).toLocaleString("pt-BR")
        : "10";
    const message = (form.elements.mensagem.value.trim() || defaultCouponMessage)
        .replaceAll("{codigo}", code)
        .replaceAll("{desconto}", discount);
    const title = form.elements.titulo.value.trim() || defaultCouponTitle;
    const validity = form.elements.validade.value
        ? new Date(`${form.elements.validade.value}T00:00:00`).toLocaleDateString("pt-BR")
        : "Escolha a data de validade";

    return { title, message, validity, text: `${title}\n${message}\nVálido até ${validity}` };
}

function updateCouponPreview() {
    const preview = couponPreviewText();
    document.querySelector("#coupon-preview-title").textContent = preview.title;
    document.querySelector("#coupon-preview-message").textContent = preview.message;
    document.querySelector("#coupon-preview-validity").textContent = `Válido até ${preview.validity}`;
}

function copyCouponText() {
    const text = couponPreviewText().text;
    if (navigator.clipboard?.writeText) {
        navigator.clipboard.writeText(text)
            .then(() => showNotice("Texto do cupom copiado.", true))
            .catch(() => showNotice("Não foi possível copiar o texto do cupom."));
        return;
    }

    const temporary = document.createElement("textarea");
    temporary.value = text;
    temporary.style.position = "fixed";
    temporary.style.opacity = "0";
    document.body.append(temporary);
    temporary.select();
    const copied = document.execCommand("copy");
    temporary.remove();
    showNotice(copied ? "Texto do cupom copiado." : "Não foi possível copiar o texto do cupom.", copied);
}

function showDemo() {
    const now = new Date();
    data.clientes = [
        { id: "demo-client-1", nome: "Ana Silva", email: "ana@example.com", whatsapp: "11999999999", whatsappOptIn: true },
        { id: "demo-client-2", nome: "Lucas Costa", email: "lucas@example.com", whatsapp: "11988888888", whatsappOptIn: true },
        { id: "demo-client-3", nome: "Marina Alves", email: "marina@example.com", whatsapp: "11977777777", whatsappOptIn: true }
    ];
    data.cupons = [
        { id: "demo-coupon-1", codigo: "BEMVINDO10", descontoPercentual: 10, status: "ATIVO" },
        { id: "demo-coupon-2", codigo: "VERAO25", descontoPercentual: 25, status: "ATIVO" },
        { id: "demo-coupon-3", codigo: "RASCUNHO5", descontoPercentual: 5, status: "RASCUNHO" }
    ];
    data.envios = [
        { id: "demo-send-1", cliente: data.clientes[0], cupom: data.cupons[0], dataEnvio: now.toISOString(), status: "SIMULADO" },
        { id: "demo-send-2", cliente: data.clientes[1], cupom: data.cupons[1], dataEnvio: new Date(now.getTime() - 3600000).toISOString(), status: "SIMULADO" }
    ];

    document.querySelector("#current-user").textContent = "Demonstração";
    document.querySelector("#current-user").hidden = false;
    document.querySelector("#logout-button").hidden = true;
    document.querySelector("#stats").hidden = false;
    document.querySelector("#workspace").hidden = false;
    document.querySelector("#refresh-button").hidden = false;
    render();
    showNotice("Modo demonstração: use dados fictícios. As alterações ficam só nesta página e nenhum WhatsApp é enviado.", true);
}

async function request(path, options = {}) {
    const method = (options.method || "GET").toUpperCase();
    const unsafe = !["GET", "HEAD", "OPTIONS", "TRACE"].includes(method);
    let csrfHeaders = {};
    if (unsafe) {
        const csrfResponse = await fetch("/api/auth/csrf");
        if (!csrfResponse.ok) throw new Error("Não foi possível validar a sessão. Entre novamente.");
        const csrf = await csrfResponse.json();
        csrfHeaders = { [csrf.headerName]: csrf.token };
    }

    const response = await fetch(path, {
        ...options,
        method,
        headers: {
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...csrfHeaders,
            ...options.headers
        }
    });

    if (response.status === 204) return null;

    const result = await response.json().catch(() => null);
    if (!response.ok) {
        const apiMessage = result?.message || result?.detail;
        const detail = response.status === 401
            ? "Sua sessão expirou. Entre novamente para continuar."
            : apiMessage || `Erro HTTP ${response.status}`;
        const error = new Error(detail);
        error.status = response.status;
        error.hasApiMessage = Boolean(apiMessage);
        throw error;
    }
    return result;
}

function showNotice(message, success = false, action = null) {
    document.querySelector("#notice-message").textContent = message;
    document.querySelector("#login-action").hidden = action !== "login";
    notice.classList.toggle("success", success);
    notice.hidden = false;
}

function clearNotice() {
    notice.hidden = true;
    document.querySelector("#notice-message").textContent = "";
    document.querySelector("#login-action").hidden = true;
    notice.classList.remove("success");
}

function cell(row, value) {
    const element = document.createElement("td");
    element.textContent = value ?? "—";
    row.append(element);
    return element;
}

function makeBadge(value) {
    const badge = document.createElement("span");
    badge.className = `badge ${String(value || "").toLowerCase()}`;
    badge.textContent = value || "—";
    return badge;
}

function makeDeleteButton(resource, id, label) {
    const button = document.createElement("button");
    button.className = "delete-button";
    button.type = "button";
    button.textContent = "Excluir";
    button.setAttribute("aria-label", `Excluir ${label}`);
    button.addEventListener("click", async () => {
        if (!window.confirm(`Deseja excluir ${label}?`)) return;
        if (demoMode) {
            data[resource] = data[resource].filter(item => item.id !== id);
            render();
            showNotice("Registro fictício excluído.", true);
            return;
        }
        try {
            await request(`${routes[resource]}/${encodeURIComponent(id)}`, { method: "DELETE" });
            showNotice("Registro excluído.", true);
            await loadData();
        } catch (error) {
            showNotice(error.message);
        }
    });
    const wrapper = document.createElement("td");
    wrapper.append(button);
    return wrapper;
}

function renderClients() {
    const table = document.querySelector("#clients-table");
    table.replaceChildren();
    for (const client of data.clientes) {
        const row = document.createElement("tr");
        const person = document.createElement("td");
        const personWrap = document.createElement("div");
        personWrap.className = "person-cell";
        const avatar = document.createElement("span");
        avatar.className = "avatar";
        avatar.textContent = (client.nome || "?").trim().charAt(0).toUpperCase();
        const details = document.createElement("span");
        details.append(document.createTextNode(client.nome || "Sem nome"));
        const email = document.createElement("span");
        email.className = "subtle";
        email.textContent = client.email || "";
        details.append(email);
        personWrap.append(avatar, details);
        person.append(personWrap);
        row.append(person);
        cell(row, client.whatsapp);
        cell(row, client.whatsappOptIn ? "Autorizado" : "Sem autorização");
        row.append(makeDeleteButton("clientes", client.id, client.nome || "cliente"));
        table.append(row);
    }
    document.querySelector("#clients-empty").hidden = data.clientes.length > 0;
}

function renderCoupons() {
    const table = document.querySelector("#coupons-table");
    table.replaceChildren();
    for (const coupon of data.cupons) {
        const row = document.createElement("tr");
        cell(row, coupon.titulo || defaultCouponTitle);
        cell(row, coupon.codigo);
        cell(row, `${coupon.descontoPercentual}%`);
        cell(row, coupon.validade ? new Date(`${coupon.validade}T00:00:00`).toLocaleDateString("pt-BR") : "—");
        const status = document.createElement("td");
        status.append(makeBadge(coupon.status));
        row.append(status);
        row.append(makeDeleteButton("cupons", coupon.id, `cupom ${coupon.codigo}`));
        table.append(row);
    }
    document.querySelector("#coupons-empty").hidden = data.cupons.length > 0;
}

function renderSends() {
    const table = document.querySelector("#sends-table");
    table.replaceChildren();
    for (const send of data.envios) {
        const row = document.createElement("tr");
        cell(row, send.cliente?.nome);
        cell(row, send.cupom?.codigo);
        cell(row, send.dataEnvio ? new Date(send.dataEnvio).toLocaleString("pt-BR") : "—");
        const status = document.createElement("td");
        status.append(makeBadge(send.status));
        row.append(status);
        row.append(makeDeleteButton("envios", send.id, "envio"));
        table.append(row);
    }
    document.querySelector("#sends-empty").hidden = data.envios.length > 0;
}

function renderOptions(select, items, placeholder, labelFor) {
    const previous = select.value;
    select.replaceChildren(new Option(placeholder, ""));
    for (const item of items) {
        select.add(new Option(labelFor(item), item.id));
    }
    if (items.some(item => item.id === previous)) select.value = previous;
}

function updateSendGuidance() {
    const hasAuthorizedClient = data.clientes.some(client => client.whatsappOptIn);
    const hasActiveCoupon = data.cupons.some(coupon =>
        coupon.status === "ATIVO" && (!coupon.validade || coupon.validade >= localDateString())
    );
    const guidance = document.querySelector("#send-guidance");
    const clientShortcut = document.querySelector("#add-client-shortcut");
    const couponShortcut = document.querySelector("#add-coupon-shortcut");

    guidance.hidden = hasAuthorizedClient && hasActiveCoupon;
    clientShortcut.hidden = hasAuthorizedClient;
    couponShortcut.hidden = hasActiveCoupon;

    if (!hasAuthorizedClient && !hasActiveCoupon) {
        document.querySelector("#send-guidance-text").textContent =
            "Para começar, cadastre um cliente que autorizou receber mensagens e crie um cupom com status ativo.";
    } else if (!hasAuthorizedClient) {
        document.querySelector("#send-guidance-text").textContent =
            "Cadastre um cliente e confirme a autorização para receber ofertas pelo WhatsApp.";
    } else if (!hasActiveCoupon) {
        document.querySelector("#send-guidance-text").textContent =
            "Crie um cupom e marque o status como ativo para disponibilizá-lo para envio.";
    }
}

function render() {
    document.querySelector("#client-count").textContent = data.clientes.length;
    document.querySelector("#coupon-count").textContent =
        data.cupons.filter(coupon =>
            coupon.status === "ATIVO" && (!coupon.validade || coupon.validade >= localDateString())
        ).length;
    document.querySelector("#send-count").textContent = data.envios.length;
    renderClients();
    renderCoupons();
    renderSends();
    const clientesAutorizados = data.clientes.filter(client => client.whatsappOptIn);
    renderOptions(
        document.querySelector("#send-client"),
        clientesAutorizados,
        clientesAutorizados.length ? "Selecione um cliente autorizado" : "Nenhum cliente autorizou WhatsApp",
        client => `${client.nome} · ${client.email}`
    );
    renderOptions(
        document.querySelector("#send-coupon"),
        data.cupons.filter(coupon => coupon.status === "ATIVO" && (!coupon.validade || coupon.validade >= localDateString())),
        "Selecione um cupom ativo",
        coupon => `${coupon.codigo} · ${coupon.descontoPercentual}%`
    );
    updateSendGuidance();
}

async function loadData() {
    if (demoMode) {
        render();
        return;
    }
    const [clientes, cupons, envios] = await Promise.all([
        request(routes.clientes),
        request(routes.cupons),
        request(routes.envios)
    ]);
    data.clientes = clientes;
    data.cupons = cupons;
    data.envios = envios;
    render();
}

async function submitForm(form, path, transform, successMessage) {
    const submit = form.querySelector('button[type="submit"]');
    submit.disabled = true;
    clearNotice();
    try {
        const payload = transform(new FormData(form));
        const result = demoMode
            ? saveDemoRecord(path, payload)
            : await request(path, { method: "POST", body: JSON.stringify(payload) });
        form.reset();
        if (form.id === "coupon-form") {
            setDefaultCouponValidity();
            updateCouponPreview();
        }
        if (path === routes.envios && demoMode) {
            showNotice("Envio simulado. Nenhuma mensagem foi enviada pelo WhatsApp.", true);
        } else if (path === routes.envios && result?.status === "FALHA") {
            showNotice("A Meta recusou a solicitação. Confira o modelo aprovado e a configuração do WhatsApp.");
        } else if (path === routes.envios) {
            showNotice("Solicitação aceita pela Meta. Isso não confirma a entrega ou leitura da mensagem.", true);
        } else {
            showNotice(successMessage, true);
        }
        await loadData();
    } catch (error) {
        showNotice(error.message);
    } finally {
        submit.disabled = false;
    }
}

function saveDemoRecord(path, payload) {
    const id = `demo-${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    if (path === routes.clientes) {
        data.clientes.push({ id, ...payload });
        return {};
    }
    if (path === routes.cupons) {
        data.cupons.push({ id, ...payload });
        return {};
    }
    if (path === routes.envios) {
        const cliente = data.clientes.find(item => item.id === payload.clienteId);
        const cupom = data.cupons.find(item => item.id === payload.cupomId);
        if (!cliente || !cupom) throw new Error("Escolha um cliente e um cupom disponíveis para simular o envio.");
        data.envios.unshift({ id, cliente, cupom, dataEnvio: new Date().toISOString(), status: "SIMULADO" });
        return { status: "SIMULADO" };
    }
    throw new Error("Ação indisponível na demonstração.");
}

document.querySelector("#client-form").addEventListener("submit", event => {
    event.preventDefault();
    submitForm(event.currentTarget, routes.clientes, form => ({
        nome: form.get("nome"),
        email: form.get("email"),
        whatsapp: form.get("whatsapp"),
        whatsappOptIn: form.get("whatsappOptIn") === "on"
    }), "Cliente cadastrado.");
});

document.querySelector("#coupon-form").addEventListener("submit", event => {
    event.preventDefault();
    submitForm(event.currentTarget, routes.cupons, form => ({
        codigo: form.get("codigo"),
        descontoPercentual: Number(form.get("descontoPercentual")),
        status: form.get("status"),
        titulo: form.get("titulo"),
        mensagem: form.get("mensagem"),
        validade: form.get("validade")
    }), "Cupom criado.");
});

document.querySelector("#send-form").addEventListener("submit", event => {
    event.preventDefault();
    submitForm(event.currentTarget, routes.envios, form => ({
        clienteId: form.get("clienteId"),
        cupomId: form.get("cupomId")
    }), "Cupom enviado pelo WhatsApp.");
});

document.querySelector("#invitation-form").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const submit = form.querySelector('button[type="submit"]');
    submit.disabled = true;
    clearNotice();
    try {
        const invitation = await request(routes.invitations, {
            method: "POST",
            body: JSON.stringify({
                username: form.elements.username.value,
                whatsapp: form.elements.whatsapp.value,
                whatsappOptIn: form.elements.whatsappOptIn.checked
            })
        });
        form.reset();
        showNotice(`Convite enviado para ${invitation.username}. O link expira em 30 minutos.`, true);
    } catch (error) {
        showNotice(error.message);
    } finally {
        submit.disabled = false;
    }
});

document.querySelectorAll('#coupon-form input, #coupon-form textarea').forEach(field => {
    field.addEventListener("input", updateCouponPreview);
});
document.querySelector('#coupon-form [name="validade"]').addEventListener("change", updateCouponPreview);
document.querySelector("#coupon-copy-button").addEventListener("click", copyCouponText);

document.querySelectorAll(".tab").forEach(tab => {
    tab.addEventListener("click", () => {
        document.querySelectorAll(".tab").forEach(item => {
            const active = item === tab;
            item.classList.toggle("is-active", active);
            item.setAttribute("aria-selected", String(active));
        });
        document.querySelectorAll(".panel").forEach(panel => {
            const active = panel.dataset.panel === tab.dataset.tab;
            panel.classList.toggle("is-active", active);
            panel.hidden = !active;
        });
        clearNotice();
    });
});

document.querySelectorAll("[data-open-tab]").forEach(button => {
    button.addEventListener("click", () => {
        document.querySelector(`.tab[data-tab="${button.dataset.openTab}"]`).click();
    });
});

document.querySelector("#refresh-button").addEventListener("click", async () => {
    clearNotice();
    if (demoMode) {
        showDemo();
        return;
    }
    try {
        await loadData();
        showNotice("Dados atualizados.", true);
    } catch (error) {
        showNotice(error.message);
    }
});

document.querySelector("#logout-button").addEventListener("click", async () => {
    try {
        await request("/logout", { method: "POST" });
        window.location.assign("/");
    } catch (error) {
        showNotice(error.message);
    }
});

async function initialize() {
    try {
        const user = await request("/api/auth/me");
        document.querySelector("#current-user").textContent = user.username;
        document.querySelector("#users-tab").hidden = !user.administrator;
        document.querySelector("#current-user").hidden = false;
        document.querySelector("#logout-button").hidden = false;
        document.querySelector("#stats").hidden = false;
        document.querySelector("#workspace").hidden = false;
        document.querySelector("#refresh-button").hidden = false;
        await loadData();
    } catch (error) {
        if (error.status === 401) {
            showNotice("O backend respondeu, mas o painel exige autenticação.", false, "login");
            return;
        }
        if (error.status === 400 && !error.hasApiMessage) {
            showNotice("A API retornou HTTP 400 sem detalhes. Confira a configuração do serviço e do banco de dados.");
            return;
        }
        if (error.status >= 500) {
            showNotice(`O backend está indisponível no momento (HTTP ${error.status}). Tente novamente mais tarde ou confira os logs do serviço.`);
            return;
        }
        if (!error.status) {
            showNotice("Não foi possível alcançar a API. Confira se o serviço está ativo e conectado ao banco de dados.");
            return;
        }
        showNotice(`Não foi possível carregar o painel: ${error.message}`);
    }
}

if (demoMode) showDemo();
else initialize();
setDefaultCouponValidity();
updateCouponPreview();
