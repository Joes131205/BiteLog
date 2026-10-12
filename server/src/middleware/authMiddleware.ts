import type { NextFunction, Request, Response } from "express";
import jwt from "jsonwebtoken";
import { z } from "zod";
import { jwtSecret } from "../config/env";
import { idSchema } from "../validators/models";

export interface AuthRequest extends Request {
    userId?: string;
}

export const authMiddleware = async (
    req: AuthRequest,
    res: Response,
    next: NextFunction,
): Promise<void> => {
    try {
        const authHeader = req.headers.authorization;

        if (!authHeader || !authHeader.startsWith("Bearer ")) {
            res.status(401).json({
                success: false,
                message: "Unauthorized",
            });
            return;
        }

        const token = authHeader.split(" ")[1];
        if (!token) {
            res.status(401).json({
                success: false,
                message: "Unauthorized",
            });
            return;
        }
        const decoded = jwt.verify(token, jwtSecret);
        const payload = decoded && typeof decoded === "object" ? decoded : {};
        const parsedPayload = z.object({ userId: idSchema }).safeParse(payload);

        if (!parsedPayload.success) {
            res.status(403).json({
                success: false,
                message: "Invalid or expired token.",
            });
            return;
        }

        req.userId = parsedPayload.data.userId;

        next();
    } catch (error) {
        res.status(403).json({
            success: false,
            message: "Invalid or expired token.",
        });
    }
};
