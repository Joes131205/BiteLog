import {
    doublePrecision,
    integer,
    pgTable,
    timestamp,
    uuid,
    varchar,
} from "drizzle-orm/pg-core";

import { stalls } from "./stalls";
import { users } from "./users";

export const foods = pgTable("foods", {
    id: uuid("id").defaultRandom().primaryKey(),
    userId: uuid("user_id")
        .notNull()
        .references(() => users.id, { onDelete: "cascade" }),
    stallId: uuid("stall_id")
        .notNull()
        .references(() => stalls.id, { onDelete: "cascade" }),
    name: varchar("name", { length: 255 }).notNull(),
    note: varchar("note", { length: 2000 }),
    price: doublePrecision("price"),
    rating: integer("rating"),
    imageUrl: varchar("image_url", { length: 2048 }),
    createdAt: timestamp("created_at", { withTimezone: true })
        .defaultNow()
        .notNull(),
    updatedAt: timestamp("updated_at", { withTimezone: true })
        .defaultNow()
        .notNull()
        .$onUpdate(() => new Date()),
});
