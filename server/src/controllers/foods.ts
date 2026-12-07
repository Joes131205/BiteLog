import { type Response } from "express";
import { db, foods, stalls } from "../db";
import { eq, and } from "drizzle-orm";
import type { AuthRequest } from "../middleware/authMiddleware";
import {
    foodInsertSchema,
    foodUpdateSchema,
    idSchema,
} from "../validators/models";

// CREATE
export const createFood = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsed = foodInsertSchema
            .omit({ userId: true })
            .safeParse(req.body);

        if (!parsed.success) {
            res.status(400).json({
                success: false,
                errors: parsed.error.flatten().fieldErrors,
            });
            return;
        }

        const [ownedStall] = await db
            .select({ id: stalls.id })
            .from(stalls)
            .where(
                and(
                    eq(stalls.id, parsed.data.stallId),
                    eq(stalls.userId, userId),
                ),
            )
            .limit(1);

        if (!ownedStall) {
            res.status(404).json({
                success: false,
                message: "Stall not found",
            });
            return;
        }

        const [newFood] = await db
            .insert(foods)
            .values({ ...parsed.data, userId })
            .returning();

        res.status(201).json({ success: true, food: newFood });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// READ ALL (for current user)
export const getFoodLogs = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const userFood = await db
            .select()
            .from(foods)
            .where(eq(foods.userId, userId))
            .leftJoin(stalls, eq(foods.stallId, stalls.id));

        res.status(200).json({ success: true, foods: userFood });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

export const getFoodById = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsedId = idSchema.safeParse(req.params.id);

        if (!parsedId.success) {
            res.status(400).json({
                success: false,
                message: "Invalid food ID",
            });
            return;
        }

        const id = parsedId.data;

        const [foodItem] = await db
            .select()
            .from(foods)
            .where(and(eq(foods.id, id), eq(foods.userId, userId)))
            .limit(1);

        if (!foodItem) {
            res.status(404).json({
                success: false,
                message: "Food log not found",
            });
            return;
        }

        res.status(200).json({ success: true, food: foodItem });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// UPDATE
export const updateFood = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsedId = idSchema.safeParse(req.params.id);

        if (!parsedId.success) {
            res.status(400).json({
                success: false,
                message: "Invalid food ID",
            });
            return;
        }

        const id = parsedId.data;
        const parsed = foodUpdateSchema.safeParse(req.body);

        if (!parsed.success) {
            res.status(400).json({
                success: false,
                errors: parsed.error.flatten().fieldErrors,
            });
            return;
        }

        const [updatedFood] = await db
            .update(foods)
            .set({ ...parsed.data, updatedAt: new Date() })
            .where(and(eq(foods.id, id), eq(foods.userId, userId)))
            .returning();

        if (!updatedFood) {
            res.status(404).json({
                success: false,
                message: "Food log not found",
            });
            return;
        }

        res.status(200).json({ success: true, food: updatedFood });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// DELETE
export const deleteFood = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsedId = idSchema.safeParse(req.params.id);

        if (!parsedId.success) {
            res.status(400).json({
                success: false,
                message: "Invalid food ID",
            });
            return;
        }

        const id = parsedId.data;

        const [deletedFood] = await db
            .delete(foods)
            .where(and(eq(foods.id, id), eq(foods.userId, userId)))
            .returning();

        if (!deletedFood) {
            res.status(404).json({
                success: false,
                message: "Food log not found",
            });
            return;
        }

        res.status(200).json({
            success: true,
            message: "Food log deleted successfully",
        });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};
