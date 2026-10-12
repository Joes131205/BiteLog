import { type Request, type Response } from "express";
import bcrypt from "bcrypt";
import { db, users } from "../db";
import { eq } from "drizzle-orm";
import jwt from "jsonwebtoken";
import { userInsertSchema, userLoginSchema } from "../validators";
import type { AuthRequest } from "../middleware/authMiddleware";
import { jwtSecret } from "../config/env";

export const login = async (req: Request, res: Response) => {
    try {
        const parsedBody = userLoginSchema.safeParse(req.body);

        if (!parsedBody.success) {
            res.status(400).json({
                success: false,
                message: "Invalid request body",
                errors: parsedBody.error.flatten().fieldErrors,
            });
            return;
        }

        const { email, password } = parsedBody.data;
        const [user] = await db
            .select()
            .from(users)
            .where(eq(users.email, email))
            .limit(1);

        if (!user) {
            res.status(400).json({
                success: false,
                message: "Invalid credentials",
            });
            return;
        }

        const isPasswordValid = await bcrypt.compare(password, user.password);

        if (!isPasswordValid) {
            res.status(400).json({
                success: false,
                message: "Invalid credentials",
            });
            return;
        }

        const token = jwt.sign(
            { userId: user.id, email: user.email },
            jwtSecret!,
            { expiresIn: "7d" },
        );

        res.status(200).json({
            success: true,
            message: "Login successful",
            token,
            user: { id: user.id, name: user.name, email: user.email },
        });
    } catch (error) {
        console.error(error);
        res.status(500).json({
            success: false,
            message: "Server error",
            error,
        });
    }
};

export const register = async (req: Request, res: Response): Promise<void> => {
    try {
        const parsedBody = userInsertSchema.safeParse(req.body);

        if (!parsedBody.success) {
            res.status(400).json({
                success: false,
                message: "Invalid request body",
                errors: parsedBody.error.flatten().fieldErrors,
            });
            return;
        }

        const { name, email, password } = parsedBody.data;

        const existingUser = await db
            .select()
            .from(users)
            .where(eq(users.email, email));

        if (existingUser.length > 0) {
            res.status(400).json({
                success: false,
                message: "Email is already registered",
            });
            return;
        }

        const hashedPassword = await bcrypt.hash(password, 10);

        const [newUser] = await db
            .insert(users)
            .values({
                name,
                email,
                password: hashedPassword,
            })
            .returning({ id: users.id, name: users.name, email: users.email });

        const token = jwt.sign({ userId: newUser?.id }, jwtSecret!, {
            expiresIn: "7d",
        });

        res.status(201).json({
            success: true,
            message: "User registered successfully",
            token,
            user: newUser,
        });
    } catch (error) {
        console.error(error);
        res.status(500).json({
            success: false,
            message: "Server error",
            error,
        });
    }
};

export const getMe = async (req: AuthRequest, res: Response): Promise<void> => {
    try {
        const userId = req.userId;

        if (!userId) {
            res.status(401).json({ success: false, message: "Unauthorized" });
            return;
        }

        const [user] = await db
            .select({
                id: users.id,
                name: users.name,
                email: users.email,
                createdAt: users.createdAt,
            })
            .from(users)
            .where(eq(users.id, userId))
            .limit(1);

        if (!user) {
            res.status(404).json({ success: false, message: "User not found" });
            return;
        }

        res.status(200).json({ success: true, user });
    } catch (error) {
        console.error(error);
        res.status(500).json({
            success: false,
            message: "Server error",
            error,
        });
    }
};
