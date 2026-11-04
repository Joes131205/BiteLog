import express from "express";
import cors from "cors";
import dotenv from "dotenv";
import authRouter from "./routes/auth";
import foodsRouter from "./routes/foods";
import stallsRouter from "./routes/stalls";

dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

app.get("/", (req, res) => {
    res.json({ message: "BiteLog API is running!" });
});

app.use("/auth", authRouter);
app.use("/foods", foodsRouter);
app.use("/stalls", stallsRouter);

app.listen(PORT, () => {
    console.log(`Server running on http://localhost:${PORT}`);
});
