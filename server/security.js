import { createHmac, randomBytes, timingSafeEqual } from "node:crypto";

export const SESSION_COOKIE = "cupons_session";
export const CSRF_COOKIE = "cupons_csrf";
export const CSRF_HEADER = "x-csrf-token";
const SESSION_LIFETIME_MS = 12 * 60 * 60 * 1000;

export function createCsrfToken() {
    return randomBytes(32).toString("base64url");
}

export function createSession(username, administrator, now = Date.now()) {
    const payload = Buffer.from(JSON.stringify({
        username,
        administrator,
        expiresAt: now + SESSION_LIFETIME_MS
    })).toString("base64url");
    return `${payload}.${sign(payload)}`;
}

export function readSession(token, now = Date.now()) {
    if (typeof token !== "string") return null;
    const separator = token.lastIndexOf(".");
    if (separator <= 0) return null;
    const payload = token.slice(0, separator);
    if (!safeEqual(token.slice(separator + 1), sign(payload))) return null;
    try {
        const session = JSON.parse(Buffer.from(payload, "base64url").toString("utf8"));
        if (typeof session.username !== "string" || typeof session.administrator !== "boolean"
            || !Number.isFinite(session.expiresAt) || session.expiresAt <= now) return null;
        return { username: session.username, administrator: session.administrator };
    } catch {
        return null;
    }
}

export function safeEqual(left, right) {
    if (typeof left !== "string" || typeof right !== "string") return false;
    const leftBytes = Buffer.from(left);
    const rightBytes = Buffer.from(right);
    return leftBytes.length === rightBytes.length && timingSafeEqual(leftBytes, rightBytes);
}

export function cookieValue(header, name) {
    for (const pair of String(header || "").split(";")) {
        const index = pair.indexOf("=");
        if (index < 0) continue;
        if (pair.slice(0, index).trim() === name) {
            try {
                return decodeURIComponent(pair.slice(index + 1).trim());
            } catch {
                return null;
            }
        }
    }
    return null;
}

export function cookie(name, value, { httpOnly = true, maxAge } = {}) {
    const secure = process.env.VERCEL === "1" || process.env.NODE_ENV === "production";
    const parts = [`${name}=${encodeURIComponent(value)}`, "Path=/", "SameSite=Lax"];
    if (httpOnly) parts.push("HttpOnly");
    if (secure) parts.push("Secure");
    if (maxAge !== undefined) parts.push(`Max-Age=${maxAge}`);
    return parts.join("; ");
}

function sign(payload) {
    const secret = process.env.SESSION_SECRET;
    if (typeof secret !== "string" || Buffer.byteLength(secret, "utf8") < 32) {
        throw new Error("SESSION_SECRET precisa ter pelo menos 32 bytes");
    }
    return createHmac("sha256", secret).update(payload).digest("base64url");
}