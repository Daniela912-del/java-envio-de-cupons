import assert from "node:assert/strict";
import test from "node:test";
import { cookieValue, createSession, readSession, safeEqual } from "./security.js";

process.env.SESSION_SECRET = "test-secret-with-at-least-32-bytes-long";

test("accepts a signed session and rejects expired or modified sessions", () => {
    const now = 1_800_000_000_000;
    const token = createSession("admin", true, now);
    assert.deepEqual(readSession(token, now + 1), { username: "admin", administrator: true });
    assert.equal(readSession(token, now + 12 * 60 * 60 * 1000), null);
    assert.equal(readSession(`${token}x`, now), null);
    assert.equal(readSession("not-a-session", now), null);
});

test("compares CSRF values safely and reads cookie values", () => {
    assert.equal(safeEqual("token", "token"), true);
    assert.equal(safeEqual("token", "other"), false);
    assert.equal(cookieValue("one=1; cupons_csrf=abc%2Fdef", "cupons_csrf"), "abc/def");
    assert.equal(cookieValue("one=1", "cupons_csrf"), null);
});