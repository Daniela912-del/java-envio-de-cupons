export class ValidationError extends Error {
    constructor(message) {
        super(message);
        this.name = "ValidationError";
    }
}

export const COUPON_STATUSES = new Set(["RASCUNHO", "ATIVO", "INATIVO", "EXPIRADO", "ESGOTADO"]);

export function validateClient(input) {
    const nome = requiredText(input?.nome, "Nome", 150);
    const email = requiredText(input?.email, "E-mail", 255);
    const whatsapp = requiredText(input?.whatsapp, "WhatsApp", 20);
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        throw new ValidationError("Informe um e-mail válido");
    }
    return { nome, email, whatsapp, whatsappOptIn: input?.whatsappOptIn === true };
}

export function validateCoupon(input) {
    const codigo = requiredText(input?.codigo, "Código", 50);
    if (input?.descontoPercentual === undefined || input?.descontoPercentual === null || input?.descontoPercentual === "") {
        throw new ValidationError("O desconto é obrigatório");
    }
    const descontoPercentual = Number(input?.descontoPercentual);
    if (!Number.isFinite(descontoPercentual) || descontoPercentual < 0 || descontoPercentual > 100) {
        throw new ValidationError("O desconto deve estar entre 0 e 100");
    }
    const status = input?.status || "RASCUNHO";
    if (!COUPON_STATUSES.has(status)) {
        throw new ValidationError("Status de cupom inválido");
    }
    const titulo = optionalText(input?.titulo, "Título", 100);
    const mensagem = optionalText(input?.mensagem, "Mensagem", 500);
    const validade = input?.validade || null;
    if (validade !== null && (!/^\d{4}-\d{2}-\d{2}$/.test(validade) || !isRealDate(validade))) {
        throw new ValidationError("Informe uma data de validade válida");
    }
    if (validade && validade < new Date().toISOString().slice(0, 10)) {
        throw new ValidationError("A validade não pode estar no passado");
    }
    return { codigo, descontoPercentual, status, titulo, mensagem, validade };
}

export function validateInvitation(input) {
    const username = requiredText(input?.username, "Usuário", 64).toLowerCase();
    const whatsapp = requiredText(input?.whatsapp, "WhatsApp", 20);
    if (!/^[A-Za-z0-9._-]+$/.test(username)) {
        throw new ValidationError("O usuário só pode conter letras, números, ponto, hífen e sublinhado");
    }
    if (input?.whatsappOptIn !== true) {
        throw new ValidationError("É necessário confirmar a autorização para receber o convite pelo WhatsApp");
    }
    return { username, whatsapp };
}

export function normalizeBrazilianPhone(phone) {
    let digits = String(phone || "").replace(/\D/g, "");
    if (digits.length === 10 || digits.length === 11) digits = `55${digits}`;
    if (!/^55\d{10,11}$/.test(digits)) {
        throw new ValidationError("O WhatsApp precisa ter DDD e número válidos do Brasil");
    }
    return digits;
}

export function isSecurePublicUrl(value) {
    try {
        const url = new URL(value);
        const localHttp = url.protocol === "http:" && ["localhost", "127.0.0.1", "[::1]"].includes(url.hostname);
        return (url.protocol === "https:" || localHttp)
            && !url.username && !url.password && !url.search && !url.hash
            && (url.pathname === "/" || url.pathname === "");
    } catch {
        return false;
    }
}

function requiredText(value, label, maxLength) {
    if (typeof value !== "string" || !value.trim()) {
        throw new ValidationError(`${label} é obrigatório`);
    }
    const result = value.trim();
    if (result.length > maxLength) {
        throw new ValidationError(`${label} deve ter no máximo ${maxLength} caracteres`);
    }
    return result;
}

function optionalText(value, label, maxLength) {
    if (value === undefined || value === null || value === "") return null;
    if (typeof value !== "string" || value.length > maxLength) {
        throw new ValidationError(`${label} deve ter no máximo ${maxLength} caracteres`);
    }
    return value;
}

function isRealDate(value) {
    const date = new Date(`${value}T00:00:00.000Z`);
    return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value;
}