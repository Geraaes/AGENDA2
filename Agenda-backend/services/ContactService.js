import ContactRepository from "../repositories/ContactRepository.js";
import ImageRepository from "../repositories/ImageRepository.js"; // nuevo repo para Images

export default class ContactService {
  // 📋 LISTAR TODOS CON IMÁGENES
  static getAllWithImages() {
    return ContactRepository.findAll({
      includeImages: true, // parámetro opcional que indica traer imágenes
    });
  }

  // 🔍 OBTENER UNO CON IMÁGENES
  static getByIdWithImages(id) {
    return ContactRepository.findById(id, { includeImages: true });
  }

  // ➕ CREAR CONTACTO
  static create(data) {
    return ContactRepository.create(data);
  }

  // ✏️ ACTUALIZAR CONTACTO
  static update(id, data) {
    return ContactRepository.update(id, data);
  }

  // 🗑 ELIMINAR CONTACTO
  static delete(id) {
    return ContactRepository.delete(id);
  }

  // ➕ AGREGAR IMAGEN
  static addImage(contactId, imageData) {
    return ImageRepository.create({
      ...imageData,
      imageable_id: contactId,
      imageable_type: "Contact",
    });
  }

  // 🗑 ELIMINAR IMÁGENES DE UN CONTACTO
  static deleteImages(contactId) {
    return ImageRepository.deleteByContact(contactId);
  }
}
