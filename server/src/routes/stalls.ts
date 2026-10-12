import { Router } from "express";
import {
    createStall,
    getStalls,
    getStallById,
    updateStall,
    deleteStall,
} from "../controllers/stalls";
import { authMiddleware } from "../middleware/authMiddleware";

const router = Router();
router.use(authMiddleware);

router.post("/", createStall);
router.get("/", getStalls);
router.get("/:id", getStallById);
router.put("/:id", updateStall);
router.delete("/:id", deleteStall);

export default router;
