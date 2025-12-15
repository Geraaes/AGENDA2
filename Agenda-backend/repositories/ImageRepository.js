import { pool } from "../database/db.js";

export default class ImageRepository {
  // crear nueva imagen
  static async create({ url, imageable_id, imageable_type }) {
    const { rows } = await pool.query(
      `INSERT INTO images (url, imageable_id, imageable_type)
       VALUES ($1, $2, $3) RETURNING *`,
      [url, imageable_id, imageable_type]
    );
    return rows[0];
  }

  // actualizar imagen de un contacto
  static async updateByContact(contactId, { url }) {
    const { rows } = await pool.query(
      `UPDATE images SET url=$1
       WHERE imageable_id=$2 AND imageable_type='Contact'
       RETURNING *`,
      [url, contactId]
    );
    return rows[0];
  }

  // eliminar todas las imágenes de un contacto
  static async deleteByContact(contactId) {
    await pool.query(
      `DELETE FROM images WHERE imageable_id=$1 AND imageable_type='Contact'`,
      [contactId]
    );
  }

  // obtener imágenes por contacto
  static async findByContact(contactId) {
    const { rows } = await pool.query(
      `SELECT * FROM images
       WHERE imageable_id=$1 AND imageable_type='Contact'`,
      [contactId]
    );
    return rows;
  }
}
