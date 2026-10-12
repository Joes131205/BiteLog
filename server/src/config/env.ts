import dotenv from "dotenv";

dotenv.config();

export const jwtSecret = (() => {
    const value = process.env.JWT_SECRET;

    if (!value) {
        throw new Error("JWT_SECRET is required");
    }

    return value;
})();
