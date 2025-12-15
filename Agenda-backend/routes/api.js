import { Router } from "express";
import multer from "multer";
import path from "path";
import fs from "fs";
import ContactController from "../controllers/ContactController.js";

const router = Router();

// 📂 Asegurarse de que la carpeta exista
const uploadPath = "uploads/images";
if (!fs.existsSync(uploadPath)) {
  fs.mkdirSync(uploadPath, { recursive: true });
}

// 📂 Configuración de Multer para subir imágenes
const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    cb(null, uploadPath);
  },
  filename: (req, file, cb) => {
    const ext = path.extname(file.originalname); // conserva la extensión original
    cb(null, `${Date.now()}${ext}`);
  },
});

const upload = multer({ storage });

// 📝 Rutas CRUD
router.get("/contacts", ContactController.index);
router.get("/contacts/:id", ContactController.show);

// Crear contacto con imagen
router.post("/contacts", upload.single("image"), ContactController.store);

// Editar contacto (imagen opcional)
router.put("/contacts/:id", upload.single("image"), ContactController.update);

// Eliminar contacto
router.delete("/contacts/:id", ContactController.destroy);

export default router;
export { upload }; // para reutilizar Multer en otros controladores
