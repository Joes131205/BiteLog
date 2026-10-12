import { Router } from "express";
import {
    createFood,
    getFoodLogs,
    getFoodById,
    updateFood,
    deleteFood,
} from "../controllers/foods";
import { authMiddleware } from "../middleware/authMiddleware";

const router = Router();
router.use(authMiddleware);

router.post("/", createFood);
router.get("/", getFoodLogs);
router.get("/:id", getFoodById);
router.put("/:id", updateFood);
router.delete("/:id", deleteFood);

export default router;
