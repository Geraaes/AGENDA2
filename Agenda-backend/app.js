import express from "express";
import cors from "cors";
import path from "path";
import apiRoutes from "./routes/api.js";

const app = express();

// ✅ CORS
app.use(cors());

// ✅ JSON middleware
app.use(express.json());

// ✅ Servir imágenes de forma correcta
app.use("/images", express.static(path.join(process.cwd(), "uploads/images")));

// ✅ Rutas de la API
app.use("/api", apiRoutes);

// ✅ Manejo de rutas no encontradas (opcional)
app.use((req, res) => {
  res.status(404).json({ message: "Ruta no encontrada" });
});

export default app;
