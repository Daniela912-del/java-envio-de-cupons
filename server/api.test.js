import assert from "node:assert/strict";
import test from "node:test";
import { handleApiRequest } from "./api.js";

test("serves a CSRF token without requiring a session", async () => {
    const response = createResponse();
    await handleApiRequest({ method: "GET", query: { path: "auth/csrf" }, headers: {} }, response);
    assert.equal(response.statusCode, 200);
    assert.equal(response.body.headerName, "X-CSRF-TOKEN");
    assert.equal(typeof response.body.token, "string");
    assert.match(response.headers["Set-Cookie"], /cupons_csrf=/);
});

test("rejects unauthenticated data reads before accessing the database", async () => {
    const response = createResponse();
    await handleApiRequest({ method: "GET", query: { path: "cupons" }, headers: {} }, response);
    assert.equal(response.statusCode, 401);
    assert.equal(response.body.message, "Autenticação necessária");
});

test("rejects writes without a valid CSRF cookie and header", async () => {
    const response = createResponse();
    await handleApiRequest({ method: "POST", query: { path: "cupons" }, headers: {}, body: {} }, response);
    assert.equal(response.statusCode, 403);
    assert.equal(response.body.message, "Token CSRF ausente ou inválido");
});

function createResponse() {
    return {
        headers: {},
        setHeader(name, value) {
            this.headers[name] = value;
        },
        status(statusCode) {
            this.statusCode = statusCode;
            return this;
        },
        json(body) {
            this.body = body;
            return this;
        },
        end() {
            this.ended = true;
            return this;
        }
    };
}