import { type Response } from "express";
import { db, stalls } from "../db";
import { eq, and } from "drizzle-orm";
import type { AuthRequest } from "../middleware/authMiddleware";
import {
    idSchema,
    stallInsertSchema,
    stallUpdateSchema,
} from "../validators/models";

// CREATE
export const createStall = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsed = stallInsertSchema
            .omit({ userId: true })
            .safeParse(req.body);

        if (!parsed.success) {
            res.status(400).json({
                success: false,
                errors: parsed.error.flatten().fieldErrors,
            });
            return;
        }

        const [newStall] = await db
            .insert(stalls)
            .values({ ...parsed.data, userId })
            .returning();

        res.status(201).json({ success: true, stall: newStall });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// READ ALL (for current user)
export const getStalls = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const userStalls = await db
            .select()
            .from(stalls)
            .where(eq(stalls.userId, userId));
        res.status(200).json({ success: true, stalls: userStalls });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// READ ONE
export const getStallById = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsedId = idSchema.safeParse(req.params.id);

        if (!parsedId.success) {
            res.status(400).json({
                success: false,
                message: "Invalid stall ID",
            });
            return;
        }

        const id = parsedId.data;

        const [stall] = await db
            .select()
            .from(stalls)
            .where(and(eq(stalls.id, id), eq(stalls.userId, userId)))
            .limit(1);

        if (!stall) {
            res.status(404).json({
                success: false,
                message: "Stall not found",
            });
            return;
        }

        res.status(200).json({ success: true, stall });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// UPDATE
export const updateStall = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsedId = idSchema.safeParse(req.params.id);

        if (!parsedId.success) {
            res.status(400).json({
                success: false,
                message: "Invalid stall ID",
            });
            return;
        }

        const id = parsedId.data;
        const parsed = stallUpdateSchema.safeParse(req.body);

        if (!parsed.success) {
            res.status(400).json({
                success: false,
                errors: parsed.error.flatten().fieldErrors,
            });
            return;
        }

        const [updatedStall] = await db
            .update(stalls)
            .set({ ...parsed.data, updatedAt: new Date() })
            .where(and(eq(stalls.id, id), eq(stalls.userId, userId)))
            .returning();

        if (!updatedStall) {
            res.status(404).json({
                success: false,
                message: "Stall not found",
            });
            return;
        }

        res.status(200).json({ success: true, stall: updatedStall });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};

// DELETE
export const deleteStall = async (
    req: AuthRequest,
    res: Response,
): Promise<void> => {
    try {
        const userId = req.userId!;
        const parsedId = idSchema.safeParse(req.params.id);

        if (!parsedId.success) {
            res.status(400).json({
                success: false,
                message: "Invalid stall ID",
            });
            return;
        }

        const id = parsedId.data;

        const [deletedStall] = await db
            .delete(stalls)
            .where(and(eq(stalls.id, id), eq(stalls.userId, userId)))
            .returning();

        if (!deletedStall) {
            res.status(404).json({
                success: false,
                message: "Stall not found",
            });
            return;
        }

        res.status(200).json({
            success: true,
            message: "Stall deleted successfully",
        });
    } catch (error) {
        console.error(error);
        res.status(500).json({ success: false, message: "Server error" });
    }
};
