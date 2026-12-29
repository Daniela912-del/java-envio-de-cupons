import { neon } from "@neondatabase/serverless";

let database;
let schemaInitialization;

export function getDatabase() {
    if (!process.env.DATABASE_URL) {
        throw new Error("DATABASE_URL não está configurada");
    }
    database ??= neon(process.env.DATABASE_URL);
    return database;
}

export async function ensureSchema() {
    schemaInitialization ??= createSchema().catch(error => {
        schemaInitialization = undefined;
        throw error;
    });
    return schemaInitialization;
}

async function createSchema() {
    const sql = getDatabase();
    await sql`CREATE TABLE IF NOT EXISTS clientes (
        id UUID PRIMARY KEY,
        nome VARCHAR(150) NOT NULL,
        email VARCHAR(255) NOT NULL UNIQUE,
        whatsapp VARCHAR(20) NOT NULL,
        whatsapp_opt_in BOOLEAN NOT NULL DEFAULT FALSE
    )`;
    await sql`CREATE TABLE IF NOT EXISTS cupons (
        id UUID PRIMARY KEY,
        codigo VARCHAR(50) NOT NULL UNIQUE,
        desconto_percentual NUMERIC(5, 2) NOT NULL,
        status VARCHAR(20) NOT NULL,
        titulo VARCHAR(100),
        mensagem VARCHAR(500),
        validade DATE
    )`;
    await sql`CREATE TABLE IF NOT EXISTS envios_cupom (
        id UUID PRIMARY KEY,
        cliente_id UUID NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
        cupom_id UUID NOT NULL REFERENCES cupons(id) ON DELETE RESTRICT,
        data_envio TIMESTAMP NOT NULL,
        status VARCHAR(20) NOT NULL
    )`;
    await sql`CREATE TABLE IF NOT EXISTS app_users (
        username VARCHAR(64) PRIMARY KEY,
        password_hash VARCHAR(100) NOT NULL
    )`;
    await sql`CREATE TABLE IF NOT EXISTS user_invitations (
        id UUID PRIMARY KEY,
        token_hash VARCHAR(64) NOT NULL UNIQUE,
        username VARCHAR(64) NOT NULL UNIQUE,
        whatsapp VARCHAR(20) NOT NULL,
        expires_at TIMESTAMPTZ NOT NULL
    )`;
}