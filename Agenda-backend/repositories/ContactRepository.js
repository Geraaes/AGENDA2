import { pool } from "../database/db.js";
import ImageRepository from "./ImageRepository.js";

export default class ContactRepository {
  // 🔹 Obtener todos los contactos con sus imágenes
  static async findAll() {
    const { rows } = await pool.query(`
      SELECT id, name, email, phone
      FROM contacts
      ORDER BY name ASC
    `);

    // agregar imágenes a cada contacto
    for (let contact of rows) {
      contact.images = await ImageRepository.findByContact(contact.id);
    }

    return rows;
  }

  // 🔹 Obtener un contacto por id con sus imágenes
  static async findById(id) {
    const { rows } = await pool.query(
      `SELECT id, name, email, phone FROM contacts WHERE id = $1`,
      [id]
    );

    const contact = rows[0];
    if (!contact) return null;

    contact.images = await ImageRepository.findByContact(id);
    return contact;
  }

  // 🔹 Crear contacto
  static async create(contact) {
    const client = await pool.connect();
    try {
      await client.query("BEGIN");

      const result = await client.query(
        `INSERT INTO contacts (name, email, phone)
         VALUES ($1, $2, $3) RETURNING id`,
        [contact.name, contact.email, contact.phone]
      );

      await client.query("COMMIT");
      return result.rows[0].id;
    } catch (e) {
      await client.query("ROLLBACK");
      throw e;
    } finally {
      client.release();
    }
  }

  // 🔹 Actualizar contacto
  static async update(id, contact) {
    await pool.query(
      `UPDATE contacts SET name=$1, email=$2, phone=$3 WHERE id=$4`,
      [contact.name, contact.email, contact.phone, id]
    );
  }

  // 🔹 Eliminar contacto y sus imágenes
  static async delete(id) {
    await pool.query(
      `DELETE FROM images WHERE imageable_id=$1 AND imageable_type='Contact'`,
      [id]
    );
    await pool.query(`DELETE FROM contacts WHERE id=$1`, [id]);
  }
}
