import { createHash, randomBytes, randomUUID } from "node:crypto";
import bcrypt from "bcryptjs";
import { ensureSchema, getDatabase } from "./database.js";
import {
    CSRF_COOKIE,
    CSRF_HEADER,
    SESSION_COOKIE,
    cookie,
    cookieValue,
    createCsrfToken,
    createSession,
    readSession,
    safeEqual
} from "./security.js";
import {
    ValidationError,
    isSecurePublicUrl,
    normalizeBrazilianPhone,
    validateClient,
    validateCoupon,
    validateInvitation
} from "./validation.js";

const MAX_BODY_BYTES = 16 * 1024;

export async function handleApiRequest(request, response) {
    try {
        const path = requestPath(request);
        const method = String(request.method || "GET").toUpperCase();

        if (path === "/auth/csrf" && method === "GET") {
            const token = createCsrfToken();
            response.setHeader("Set-Cookie", cookie(CSRF_COOKIE, token, { httpOnly: false, maxAge: 60 * 60 }));
            return json(response, 200, { headerName: "X-CSRF-TOKEN", token });
        }

        if (isUnsafeMethod(method) && !validCsrf(request)) {
            return error(response, 403, "Token CSRF ausente ou inválido");
        }

        if (path === "/auth/login" && method === "POST") {
            return await login(request, response);
        }
        if (path === "/auth/logout" && method === "POST") {
            response.setHeader("Set-Cookie", cookie(SESSION_COOKIE, "", { maxAge: 0 }));
            return response.status(204).end();
        }
        if (path === "/auth/activate" && method === "POST") {
            return await activate(request, response);
        }

        const session = currentSession(request);
        if (!session) return error(response, 401, "Autenticação necessária");
        if (path === "/auth/me" && method === "GET") {
            return json(response, 200, session);
        }
        if (path === "/auth/invitations") {
            if (!session.administrator) return error(response, 403, "Apenas a pessoa administradora pode convidar usuários");
            if (method === "POST") return await invite(request, response);
            return methodNotAllowed(response, ["POST"]);
        }

        await ensureSchema();
        const sql = getDatabase();
        if (path === "/clientes") return await clientsRoute(request, response, sql, method);
        if (path === "/cupons") return await couponsRoute(request, response, sql, method);
        if (path === "/envios-cupons") return await sendsRoute(request, response, sql, method);
        if (path.startsWith("/clientes/")) return await clientByIdRoute(request, response, sql, method, path);
        if (path.startsWith("/cupons/")) return await couponByIdRoute(request, response, sql, method, path);
        if (path.startsWith("/envios-cupons/")) return await sendByIdRoute(request, response, sql, method, path);
        if (path === "/health" && method === "GET") return json(response, 200, { status: "ok" });
        return error(response, 404, "Rota não encontrada");
    } catch (exception) {
        if (exception instanceof ValidationError) return error(response, 400, exception.message);
        if (exception instanceof HttpError) return error(response, exception.status, exception.message);
        if (exception?.code === "23505") return error(response, 409, "Já existe um registro com esses dados");
        if (exception?.code === "23503") return error(response, 409, "O registro está relacionado a outros dados e não pode ser excluído");
        console.error("Falha na API Vercel", exception?.code || exception?.name || "erro desconhecido");
        return error(response, 500, "Não foi possível concluir a solicitação. Confira a configuração do Neon e os logs da função.");
    }
}

async function login(request, response) {
    await ensureSchema();
    const body = requestBody(request);
    const username = typeof body.username === "string" ? body.username : "";
    const password = typeof body.password === "string" ? body.password : "";
    if (!username || !password || username.length > 64 || password.length > 72) {
        return error(response, 401, "Usuário ou senha inválidos");
    }

    const adminUsername = process.env.APP_USERNAME;
    const adminPassword = process.env.APP_PASSWORD;
    if (!adminUsername || !adminPassword || adminPassword.length < 12) {
        throw new Error("APP_USERNAME e APP_PASSWORD precisam estar configuradas; a senha deve ter ao menos 12 caracteres");
    }

    let administrator = false;
    let authenticated = false;
    if (username === adminUsername) {
        authenticated = safeEqual(password, adminPassword);
        administrator = authenticated;
    } else {
        const users = await getDatabase().query(
            "SELECT password_hash FROM app_users WHERE username = $1",
            [username]
        );
        if (users[0]) {
            authenticated = await bcrypt.compare(password, users[0].password_hash);
        }
    }
    if (!authenticated) return error(response, 401, "Usuário ou senha inválidos");

    const sessionToken = createSession(username, administrator);
    response.setHeader("Set-Cookie", cookie(SESSION_COOKIE, sessionToken, { maxAge: 12 * 60 * 60 }));
    return json(response, 200, { username, administrator });
}

async function activate(request, response) {
    await ensureSchema();
    const body = requestBody(request);
    const token = typeof body.token === "string" ? body.token : "";
    const password = typeof body.password === "string" ? body.password : "";
    const confirmPassword = typeof body.confirmPassword === "string" ? body.confirmPassword : "";
    if (!token || password.length < 12 || password.length > 72 || Buffer.byteLength(password, "utf8") > 72) {
        return error(response, 400, "A senha deve ter entre 12 e 72 bytes em UTF-8");
    }
    if (password !== confirmPassword) return error(response, 400, "As senhas informadas não coincidem");

    const tokenHash = createHash("sha256").update(token).digest("hex");
    const passwordHash = await bcrypt.hash(password, 10);
    const rows = await getDatabase().query(
        `WITH convite AS (
            DELETE FROM user_invitations
            WHERE token_hash = $1 AND expires_at > NOW()
            RETURNING username
        ), conta AS (
            INSERT INTO app_users (username, password_hash)
            SELECT username, $2 FROM convite
            RETURNING username
        )
        SELECT username FROM conta`,
        [tokenHash, passwordHash]
    );
    if (!rows[0]) return error(response, 400, "Convite inválido ou expirado");
    return json(response, 200, { username: rows[0].username });
}

async function clientsRoute(request, response, sql, method) {
    if (method === "GET") {
        const rows = await sql.query("SELECT id, nome, email, whatsapp, whatsapp_opt_in FROM clientes ORDER BY nome", []);
        return json(response, 200, rows.map(toClient));
    }
    if (method !== "POST") return methodNotAllowed(response, ["GET", "POST"]);
    const client = validateClient(requestBody(request));
    const rows = await sql.query(
        `INSERT INTO clientes (id, nome, email, whatsapp, whatsapp_opt_in)
         VALUES ($1, $2, $3, $4, $5)
         RETURNING id, nome, email, whatsapp, whatsapp_opt_in`,
        [randomUUID(), client.nome, client.email, client.whatsapp, client.whatsappOptIn]
    );
    return json(response, 201, toClient(rows[0]));
}

async function clientByIdRoute(request, response, sql, method, path) {
    const id = routeId(path, "/clientes/");
    if (method === "GET") {
        const rows = await sql.query(
            "SELECT id, nome, email, whatsapp, whatsapp_opt_in FROM clientes WHERE id = $1",
            [id]
        );
        if (!rows[0]) return error(response, 404, "Cliente não encontrado");
        return json(response, 200, toClient(rows[0]));
    }
    if (method === "DELETE") {
        const rows = await sql.query("DELETE FROM clientes WHERE id = $1 RETURNING id", [id]);
        if (!rows[0]) return error(response, 404, "Cliente não encontrado");
        return response.status(204).end();
    }
    return methodNotAllowed(response, ["GET", "DELETE"]);
}

async function couponsRoute(request, response, sql, method) {
    if (method === "GET") {
        const rows = await sql.query(
            "SELECT id, codigo, desconto_percentual, status, titulo, mensagem, validade FROM cupons ORDER BY codigo",
            []
        );
        return json(response, 200, rows.map(toCoupon));
    }
    if (method !== "POST") return methodNotAllowed(response, ["GET", "POST"]);
    const coupon = validateCoupon(requestBody(request));
    const rows = await sql.query(
        `INSERT INTO cupons (id, codigo, desconto_percentual, status, titulo, mensagem, validade)
         VALUES ($1, $2, $3, $4, $5, $6, $7)
         RETURNING id, codigo, desconto_percentual, status, titulo, mensagem, validade`,
        [randomUUID(), coupon.codigo, coupon.descontoPercentual, coupon.status, coupon.titulo, coupon.mensagem, coupon.validade]
    );
    return json(response, 201, toCoupon(rows[0]));
}

async function couponByIdRoute(request, response, sql, method, path) {
    const encoded = path.slice("/cupons/".length);
    if (encoded.startsWith("codigo/")) {
        if (method !== "GET") return methodNotAllowed(response, ["GET"]);
        const codigo = decodeSegment(encoded.slice("codigo/".length));
        const rows = await sql.query(
            "SELECT id, codigo, desconto_percentual, status, titulo, mensagem, validade FROM cupons WHERE codigo = $1",
            [codigo]
        );
        if (!rows[0]) return error(response, 404, "Cupom não encontrado");
        return json(response, 200, toCoupon(rows[0]));
    }
    const id = routeId(path, "/cupons/");
    if (method === "GET") {
        const rows = await sql.query(
            "SELECT id, codigo, desconto_percentual, status, titulo, mensagem, validade FROM cupons WHERE id = $1",
            [id]
        );
        if (!rows[0]) return error(response, 404, "Cupom não encontrado");
        return json(response, 200, toCoupon(rows[0]));
    }
    if (method === "DELETE") {
        const rows = await sql.query("DELETE FROM cupons WHERE id = $1 RETURNING id", [id]);
        if (!rows[0]) return error(response, 404, "Cupom não encontrado");
        return response.status(204).end();
    }
    return methodNotAllowed(response, ["GET", "DELETE"]);
}

async function sendsRoute(request, response, sql, method) {
    if (method === "GET") {
        const rows = await sql.query(sendSelect("ORDER BY e.data_envio DESC"), []);
        return json(response, 200, rows.map(toSend));
    }
    if (method !== "POST") return methodNotAllowed(response, ["GET", "POST"]);
    const body = requestBody(request);
    const clienteId = validUuid(body.clienteId);
    const cupomId = validUuid(body.cupomId);
    const clients = await sql.query(
        "SELECT id, nome, email, whatsapp, whatsapp_opt_in FROM clientes WHERE id = $1",
        [clienteId]
    );
    if (!clients[0]) return error(response, 404, "Cliente não encontrado");
    if (!clients[0].whatsapp_opt_in) return error(response, 400, "O cliente precisa autorizar o recebimento de mensagens pelo WhatsApp");
    const coupons = await sql.query(
        "SELECT id, codigo, desconto_percentual, status, titulo, mensagem, validade FROM cupons WHERE id = $1",
        [cupomId]
    );
    if (!coupons[0]) return error(response, 404, "Cupom não encontrado");
    if (coupons[0].status !== "ATIVO") return error(response, 400, "O cupom precisa estar ativo para ser enviado");
    if (coupons[0].validade && String(coupons[0].validade).slice(0, 10) < new Date().toISOString().slice(0, 10)) {
        return error(response, 400, "O cupom está fora da validade");
    }

    const inserted = await sql.query(
        "INSERT INTO envios_cupom (id, cliente_id, cupom_id, data_envio, status) VALUES ($1, $2, $3, NOW(), 'PENDENTE') RETURNING id",
        [randomUUID(), clienteId, cupomId]
    );
    let status = "ENVIADO";
    try {
        await sendCouponWhatsApp(toClient(clients[0]), toCoupon(coupons[0]));
    } catch (exception) {
        status = "FALHA";
        console.error("Falha no envio WhatsApp", exception?.status || exception?.name || "erro desconhecido");
    }
    await sql.query("UPDATE envios_cupom SET status = $2 WHERE id = $1", [inserted[0].id, status]);
    const rows = await sql.query(sendSelect("WHERE e.id = $1"), [inserted[0].id]);
    return json(response, 201, toSend(rows[0]));
}

async function sendByIdRoute(request, response, sql, method, path) {
    const suffix = path.slice("/envios-cupons/".length);
    if (suffix.startsWith("cliente/")) {
        if (method !== "GET") return methodNotAllowed(response, ["GET"]);
        const clientId = validUuid(decodeSegment(suffix.slice("cliente/".length)));
        const rows = await sql.query(sendSelect("WHERE e.cliente_id = $1 ORDER BY e.data_envio DESC"), [clientId]);
        return json(response, 200, rows.map(toSend));
    }
    const id = routeId(path, "/envios-cupons/");
    if (method === "GET") {
        const rows = await sql.query(sendSelect("WHERE e.id = $1"), [id]);
        if (!rows[0]) return error(response, 404, "Envio de cupom não encontrado");
        return json(response, 200, toSend(rows[0]));
    }
    if (method === "DELETE") {
        const rows = await sql.query("DELETE FROM envios_cupom WHERE id = $1 RETURNING id", [id]);
        if (!rows[0]) return error(response, 404, "Envio de cupom não encontrado");
        return response.status(204).end();
    }
    return methodNotAllowed(response, ["GET", "DELETE"]);
}

async function invite(request, response) {
    await ensureSchema();
    const invitation = validateInvitation(requestBody(request));
    const adminUsername = process.env.APP_USERNAME || "";
    if (invitation.username === adminUsername.toLowerCase()) {
        return error(response, 409, "Esse nome de usuário já está em uso");
    }
    const publicUrl = String(process.env.APP_PUBLIC_URL || "").trim().replace(/\/+$/, "");
    if (!publicUrl) return error(response, 400, "Configure APP_PUBLIC_URL antes de enviar convites");
    if (!isSecurePublicUrl(publicUrl)) return error(response, 400, "APP_PUBLIC_URL deve usar HTTPS");

    const sql = getDatabase();
    await sql.query("DELETE FROM user_invitations WHERE expires_at <= NOW()", []);
    const existing = await sql.query(
        "SELECT username FROM app_users WHERE username = $1 UNION ALL SELECT username FROM user_invitations WHERE username = $1 LIMIT 1",
        [invitation.username]
    );
    if (existing[0]) return error(response, 409, "Esse nome de usuário já está em uso ou tem convite pendente");

    const token = randomBytes(32).toString("base64url");
    const tokenHash = createHash("sha256").update(token).digest("hex");
    const expiresAt = new Date(Date.now() + 30 * 60 * 1000);
    const id = randomUUID();
    await sql.query(
        "INSERT INTO user_invitations (id, token_hash, username, whatsapp, expires_at) VALUES ($1, $2, $3, $4, $5)",
        [id, tokenHash, invitation.username, invitation.whatsapp, expiresAt.toISOString()]
    );
    try {
        await sendInvitationWhatsApp(invitation.username, invitation.whatsapp, `${publicUrl}/setup.html#token=${token}`);
    } catch (exception) {
        await sql.query("DELETE FROM user_invitations WHERE id = $1", [id]);
        throw new HttpError(502, exception.message || "Não foi possível enviar o convite pelo WhatsApp");
    }
    return json(response, 201, { username: invitation.username, expiresAt: expiresAt.toISOString() });
}

async function sendCouponWhatsApp(client, coupon) {
    const parameters = [client.nome, coupon.codigo, String(coupon.descontoPercentual)];
    await sendTemplateMessage(
        client.whatsapp,
        process.env.WHATSAPP_TEMPLATE_NAME,
        process.env.WHATSAPP_TEMPLATE_LANGUAGE || "pt_BR",
        parameters
    );
}

async function sendInvitationWhatsApp(username, whatsapp, link) {
    await sendTemplateMessage(
        whatsapp,
        process.env.WHATSAPP_INVITE_TEMPLATE_NAME,
        process.env.WHATSAPP_INVITE_TEMPLATE_LANGUAGE || "pt_BR",
        [username, link]
    );
}

async function sendTemplateMessage(phone, templateName, language, parameters) {
    const accessToken = process.env.WHATSAPP_ACCESS_TOKEN;
    const phoneNumberId = process.env.WHATSAPP_PHONE_NUMBER_ID;
    const apiVersion = process.env.WHATSAPP_API_VERSION || "v25.0";
    if (!accessToken || !phoneNumberId || !templateName) {
        throw new HttpError(400, "Configure as variáveis de integração WhatsApp no Vercel");
    }
    if (!/^v\d+\.\d+$/.test(apiVersion)) throw new HttpError(400, "WHATSAPP_API_VERSION precisa seguir o formato vNN.N");
    const to = normalizeBrazilianPhone(phone);
    const response = await fetch(`https://graph.facebook.com/${apiVersion}/${encodeURIComponent(phoneNumberId)}/messages`, {
        method: "POST",
        headers: {
            "Authorization": `Bearer ${accessToken}`,
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            messaging_product: "whatsapp",
            recipient_type: "individual",
            to,
            type: "template",
            template: {
                name: templateName,
                language: { code: language },
                components: [{
                    type: "body",
                    parameters: parameters.map(text => ({ type: "text", text: String(text) }))
                }]
            }
        }),
        signal: AbortSignal.timeout(12_000)
    });
    if (!response.ok) throw new HttpError(502, `A Meta recusou a solicitação (HTTP ${response.status})`);
}

function sendSelect(clause) {
    return `SELECT e.id, e.data_envio, e.status,
        c.id AS cliente_id, c.nome AS cliente_nome, c.email AS cliente_email,
        c.whatsapp AS cliente_whatsapp, c.whatsapp_opt_in AS cliente_whatsapp_opt_in,
        p.id AS cupom_id, p.codigo AS cupom_codigo, p.desconto_percentual AS cupom_desconto_percentual,
        p.status AS cupom_status, p.titulo AS cupom_titulo, p.mensagem AS cupom_mensagem, p.validade AS cupom_validade
        FROM envios_cupom e
        JOIN clientes c ON c.id = e.cliente_id
        JOIN cupons p ON p.id = e.cupom_id ${clause}`;
}

function toClient(row) {
    return {
        id: row.id,
        nome: row.nome,
        email: row.email,
        whatsapp: row.whatsapp,
        whatsappOptIn: Boolean(row.whatsapp_opt_in)
    };
}

function toCoupon(row) {
    return {
        id: row.id,
        codigo: row.codigo,
        descontoPercentual: Number(row.desconto_percentual),
        status: row.status,
        titulo: row.titulo,
        mensagem: row.mensagem,
        validade: row.validade ? String(row.validade).slice(0, 10) : null
    };
}

function toSend(row) {
    return {
        id: row.id,
        cliente: toClient({
            id: row.cliente_id,
            nome: row.cliente_nome,
            email: row.cliente_email,
            whatsapp: row.cliente_whatsapp,
            whatsapp_opt_in: row.cliente_whatsapp_opt_in
        }),
        cupom: toCoupon({
            id: row.cupom_id,
            codigo: row.cupom_codigo,
            desconto_percentual: row.cupom_desconto_percentual,
            status: row.cupom_status,
            titulo: row.cupom_titulo,
            mensagem: row.cupom_mensagem,
            validade: row.cupom_validade
        }),
        dataEnvio: row.data_envio,
        status: row.status
    };
}

function currentSession(request) {
    return readSession(cookieValue(request.headers?.cookie, SESSION_COOKIE));
}

function validCsrf(request) {
    const cookieToken = cookieValue(request.headers?.cookie, CSRF_COOKIE);
    const headerToken = request.headers?.[CSRF_HEADER];
    return typeof headerToken === "string" && safeEqual(cookieToken, headerToken);
}

function requestPath(request) {
    const queryPath = request.query?.path;
    const raw = Array.isArray(queryPath) ? queryPath.join("/") : queryPath;
    if (typeof raw === "string") return `/${raw.replace(/^\/+/, "").replace(/\/+$/, "")}`;
    const pathname = new URL(request.url || "/", "http://localhost").pathname;
    return pathname.replace(/^\/api\/?/, "/").replace(/\/$/, "") || "/";
}

function requestBody(request) {
    let body;
    try {
        body = request.body;
    } catch {
        throw new HttpError(400, "O corpo da solicitação não contém JSON válido");
    }
    if (body && typeof body === "object" && !Buffer.isBuffer(body)) return body;
    if (typeof body !== "string") return {};
    if (Buffer.byteLength(body, "utf8") > MAX_BODY_BYTES) throw new HttpError(413, "A solicitação é muito grande");
    try {
        const parsed = JSON.parse(body);
        return parsed && typeof parsed === "object" && !Array.isArray(parsed) ? parsed : {};
    } catch {
        throw new HttpError(400, "O corpo da solicitação não contém JSON válido");
    }
}

function routeId(path, prefix) {
    const suffix = path.slice(prefix.length);
    if (suffix.includes("/")) throw new HttpError(404, "Rota não encontrada");
    return validUuid(decodeSegment(suffix));
}

function validUuid(value) {
    const id = String(value || "");
    if (!/^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(id)) {
        throw new ValidationError("Identificador inválido");
    }
    return id;
}

function decodeSegment(value) {
    try {
        return decodeURIComponent(value);
    } catch {
        throw new ValidationError("Parâmetro inválido");
    }
}

function isUnsafeMethod(method) {
    return !["GET", "HEAD", "OPTIONS"].includes(method);
}

function json(response, status, value) {
    response.setHeader("Content-Type", "application/json; charset=utf-8");
    response.setHeader("Cache-Control", "no-store");
    return response.status(status).json(value);
}

function error(response, status, message) {
    return json(response, status, { status, error: statusName(status), message });
}

function methodNotAllowed(response, allowed) {
    response.setHeader("Allow", allowed.join(", "));
    return error(response, 405, "Método não permitido");
}

function statusName(status) {
    return ({ 400: "Bad Request", 401: "Unauthorized", 403: "Forbidden", 404: "Not Found", 405: "Method Not Allowed", 409: "Conflict", 413: "Payload Too Large", 500: "Internal Server Error", 502: "Bad Gateway" })[status] || "Error";
}

class HttpError extends Error {
    constructor(status, message) {
        super(message);
        this.status = status;
    }
}