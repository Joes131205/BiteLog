import dotenv from "dotenv";
import { neon } from "@neondatabase/serverless";
import { drizzle } from "drizzle-orm/neon-http";

import * as schema from "./schema";

dotenv.config();

const databaseUrl = process.env.DATABASE_URL;

if (!databaseUrl) {
    throw new Error("DATABASE_URL is required to connect to Neon PostgreSQL");
}

const sql = neon(databaseUrl);

export const db = drizzle({ client: sql, schema });

export * from "./schema";
