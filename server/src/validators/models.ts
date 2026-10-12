import { z } from "zod";

export const idSchema = z.string().uuid();
const timestampSchema = z.coerce.date();
const optionalText = (max: number) => z.string().max(max).nullable().optional();
const nullableText = (max: number) => z.string().max(max).nullable();
const nonEmptyUpdate = <T extends z.ZodRawShape>(schema: z.ZodObject<T>) =>
    schema.partial().refine((value) => Object.keys(value).length > 0, {
        message: "At least one field is required",
    });

export const userInsertSchema = z.object({
    name: z.string().min(1).max(255),
    email: z.string().email().max(255),
    password: z.string().min(1).max(255),
});

export const userLoginSchema = z.object({
    email: z.string().email().max(255),
    password: z.string().min(1).max(255),
});

export const userDataSchema = z.object({
    id: idSchema,
    name: z.string().min(1).max(255),
    email: z.string().email().max(255),
    password: z.string().min(1).max(255),
    createdAt: timestampSchema,
    updatedAt: timestampSchema,
});

export const userUpdateSchema = nonEmptyUpdate(
    z.object({
        name: z.string().min(1).max(255),
        email: z.string().email().max(255),
        password: z.string().min(1).max(255),
    }),
);

export const stallInsertSchema = z.object({
    userId: idSchema,
    name: z.string().min(1).max(255),
    stallNote: optionalText(1000),
    locationNote: optionalText(1000),
    latitude: z.number().finite().nullable().optional(),
    longitude: z.number().finite().nullable().optional(),
    imageUrl: z.string().url().max(2048).nullable().optional(),
});

export const stallDataSchema = z.object({
    id: idSchema,
    userId: idSchema,
    name: z.string().min(1).max(255),
    stallNote: nullableText(1000),
    locationNote: nullableText(1000),
    latitude: z.number().finite().nullable(),
    longitude: z.number().finite().nullable(),
    imageUrl: z.string().url().max(2048).nullable(),
    createdAt: timestampSchema,
    updatedAt: timestampSchema,
});

export const stallUpdateSchema = nonEmptyUpdate(
    z.object({
        name: z.string().min(1).max(255),
        stallNote: z.string().max(1000).nullable(),
        locationNote: z.string().max(1000).nullable(),
        latitude: z.number().finite().nullable(),
        longitude: z.number().finite().nullable(),
        imageUrl: z.string().url().max(2048).nullable(),
    }),
);

export const foodInsertSchema = z.object({
    userId: idSchema,
    stallId: idSchema,
    name: z.string().min(1).max(255),
    note: optionalText(2000),
    price: z.number().finite().nonnegative().nullable().optional(),
    rating: z.number().int().min(1).max(5).nullable().optional(),
    imageUrl: z.string().url().max(2048).nullable().optional(),
});

export const foodDataSchema = z.object({
    id: idSchema,
    userId: idSchema,
    stallId: idSchema,
    name: z.string().min(1).max(255),
    note: nullableText(2000),
    price: z.number().finite().nonnegative().nullable(),
    rating: z.number().int().min(1).max(5).nullable(),
    imageUrl: z.string().url().max(2048).nullable(),
    createdAt: timestampSchema,
    updatedAt: timestampSchema,
});

export const foodUpdateSchema = nonEmptyUpdate(
    z.object({
        name: z.string().min(1).max(255),
        note: z.string().max(2000).nullable(),
        price: z.number().finite().nonnegative().nullable(),
        rating: z.number().int().min(1).max(5).nullable(),
        imageUrl: z.string().url().max(2048).nullable(),
    }),
);

export type UserInsert = z.infer<typeof userInsertSchema>;
export type UserLogin = z.infer<typeof userLoginSchema>;
export type UserData = z.infer<typeof userDataSchema>;
export type UserUpdate = z.infer<typeof userUpdateSchema>;
export type StallInsert = z.infer<typeof stallInsertSchema>;
export type StallData = z.infer<typeof stallDataSchema>;
export type StallUpdate = z.infer<typeof stallUpdateSchema>;
export type FoodInsert = z.infer<typeof foodInsertSchema>;
export type FoodData = z.infer<typeof foodDataSchema>;
export type FoodUpdate = z.infer<typeof foodUpdateSchema>;
