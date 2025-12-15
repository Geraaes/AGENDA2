import ContactService from "../services/ContactService.js";
import fs from "fs";
import path from "path";

const BASE_URL = "http://10.0.2.2:3000/images/"; // apunta directamente a la ruta estática

export default class ContactController {
  // 📋 LISTAR TODOS CON IMÁGENES
  static async index(req, res) {
    try {
      const contacts = await ContactService.getAllWithImages();

      const contactsWithUrls = contacts.map((contact) => ({
        ...contact,
        images: contact.images
          ? contact.images.map((img) => ({
              ...img,
              url: `${BASE_URL}${path.basename(img.url)}`, // solo el nombre del archivo
            }))
          : [],
      }));

      res.json(contactsWithUrls);
    } catch (error) {
      console.error("Error en index:", error);
      res.status(500).json({ message: "Error al obtener contactos", error });
    }
  }

  // 🔍 VER UN CONTACTO
  static async show(req, res) {
    try {
      const contact = await ContactService.getByIdWithImages(req.params.id);
      if (!contact) return res.status(404).json({ message: "No encontrado" });

      contact.images = contact.images
        ? contact.images.map((img) => ({
            ...img,
            url: `${BASE_URL}${path.basename(img.url)}`,
          }))
        : [];

      res.json(contact);
    } catch (error) {
      console.error("Error en show:", error);
      res.status(500).json({ message: "Error al obtener contacto", error });
    }
  }

  // ➕ CREAR CONTACTO
  static async store(req, res) {
    try {
      const id = await ContactService.create(req.body);

      if (req.file) {
        await ContactService.addImage(id, {
          url: req.file.filename, // solo el nombre del archivo
          imageable_type: "Contact",
        });
      }

      let newContact = await ContactService.getByIdWithImages(id);

      newContact.images = newContact.images
        ? newContact.images.map((img) => ({
            ...img,
            url: `${BASE_URL}${path.basename(img.url)}`,
          }))
        : [];

      res.status(201).json(newContact);
    } catch (error) {
      console.error("Error en store:", error);
      res.status(500).json({ message: "Error al crear contacto", error });
    }
  }

  // ✏️ EDITAR CONTACTO
  static async update(req, res) {
    try {
      const contact = await ContactService.getByIdWithImages(req.params.id);
      if (!contact) return res.status(404).json({ message: "No encontrado" });

      await ContactService.update(req.params.id, req.body);

      if (req.file) {
        // Eliminar imágenes antiguas
        if (contact.images && contact.images.length) {
          contact.images.forEach((img) => {
            const imagePath = path.join(
              process.cwd(),
              "uploads/images",
              path.basename(img.url)
            );
            fs.unlink(imagePath, (err) => {
              if (err)
                console.log("No se pudo eliminar la imagen antigua:", err);
            });
          });
        }

        await ContactService.deleteImages(contact.id);
        await ContactService.addImage(contact.id, {
          url: req.file.filename, // solo nombre del archivo
          imageable_type: "Contact",
        });
      }

      let updatedContact = await ContactService.getByIdWithImages(contact.id);

      updatedContact.images = updatedContact.images
        ? updatedContact.images.map((img) => ({
            ...img,
            url: `${BASE_URL}${path.basename(img.url)}`,
          }))
        : [];

      res.json(updatedContact);
    } catch (error) {
      console.error("Error en update:", error);
      res.status(500).json({ message: "Error al actualizar contacto", error });
    }
  }

  // 🗑 ELIMINAR CONTACTO
  static async destroy(req, res) {
    try {
      const contact = await ContactService.getByIdWithImages(req.params.id);
      if (!contact) return res.status(404).json({ message: "No encontrado" });

      if (contact.images && contact.images.length) {
        contact.images.forEach((img) => {
          const imagePath = path.join(
            process.cwd(),
            "uploads/images",
            path.basename(img.url)
          );
          fs.unlink(imagePath, (err) => {
            if (err) console.log("No se pudo eliminar la imagen:", err);
          });
        });
        await ContactService.deleteImages(contact.id);
      }

      await ContactService.delete(contact.id);
      res.json({ message: "Contacto eliminado" });
    } catch (error) {
      console.error("Error en destroy:", error);
      res.status(500).json({ message: "Error al eliminar contacto", error });
    }
  }
}
