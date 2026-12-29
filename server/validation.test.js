import assert from "node:assert/strict";
import test from "node:test";
import {
    ValidationError,
    isSecurePublicUrl,
    normalizeBrazilianPhone,
    validateClient,
    validateCoupon,
    validateInvitation
} from "./validation.js";

test("validates coupon values and applies the draft default", () => {
    assert.deepEqual(validateCoupon({ codigo: "BEMVINDO", descontoPercentual: 10 }), {
        codigo: "BEMVINDO",
        descontoPercentual: 10,
        status: "RASCUNHO",
        titulo: null,
        mensagem: null,
        validade: null
    });
});

test("rejects missing and out-of-range coupon discounts", () => {
    assert.throws(() => validateCoupon({ codigo: "SEM-DESCONTO" }), ValidationError);
    assert.throws(() => validateCoupon({ codigo: "ACIMA", descontoPercentual: 100.01 }), ValidationError);
});

test("rejects invalid coupon statuses and dates", () => {
    assert.throws(() => validateCoupon({ codigo: "STATUS", descontoPercentual: 10, status: "PUBLICADO" }), ValidationError);
    assert.throws(() => validateCoupon({ codigo: "DATA", descontoPercentual: 10, validade: "2025-02-30" }), ValidationError);
});

test("requires a valid email and treats WhatsApp consent as explicit", () => {
    assert.throws(() => validateClient({ nome: "Ana", email: "inválido", whatsapp: "11999999999" }), ValidationError);
    assert.equal(validateClient({ nome: "Ana", email: "ana@example.com", whatsapp: "11999999999" }).whatsappOptIn, false);
    assert.equal(validateClient({ nome: "Ana", email: "ana@example.com", whatsapp: "11999999999", whatsappOptIn: true }).whatsappOptIn, true);
});

test("requires consent for invitations and normalizes Brazilian phone numbers", () => {
    assert.throws(() => validateInvitation({ username: "ana", whatsapp: "11999999999" }), ValidationError);
    assert.equal(normalizeBrazilianPhone("(11) 99999-9999"), "5511999999999");
    assert.throws(() => normalizeBrazilianPhone("123"), ValidationError);
});

test("only permits secure public invitation URLs", () => {
    assert.equal(isSecurePublicUrl("https://cupons.example.com"), true);
    assert.equal(isSecurePublicUrl("http://localhost:3000"), true);
    assert.equal(isSecurePublicUrl("http://cupons.example.com"), false);
    assert.equal(isSecurePublicUrl("https://cupons.example.com/path"), false);
});