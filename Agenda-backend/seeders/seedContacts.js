import dotenv from "dotenv";
dotenv.config();

import { pool } from "../database/db.js";

const nombres = [
  "Ana",
  "Bruno",
  "Carlos",
  "Daniel",
  "Eduardo",
  "Fernanda",
  "Gabriel",
  "Hugo",
  "Isabel",
  "Jorge",
  "Karen",
  "Luis",
  "Maria",
  "Natalia",
  "Oscar",
  "Patricia",
  "Raul",
  "Sofia",
  "Tania",
  "Victor",
  "Wendy",
  "Ximena",
  "Yahir",
  "Zoe",
];

async function seedContacts() {
  const client = await pool.connect();

  try {
    await client.query("BEGIN");

    for (let i = 1; i <= 50; i++) {
      const nombre = nombres[i % nombres.length] + " " + i;

      const email = `contact${i}@mail.com`;
      const phone = `55${Math.floor(10000000 + Math.random() * 90000000)}`;
      const imagePath = `images/photo${i}.jpg`;

      const contactResult = await client.query(
        `INSERT INTO contacts (name, email, phone)
         VALUES ($1, $2, $3)
         RETURNING id`,
        [nombre, email, phone]
      );

      const contactId = contactResult.rows[0].id;

      await client.query(
        `INSERT INTO images (path, imageable_id, imageable_type)
         VALUES ($1, $2, 'Contact')`,
        [imagePath, contactId]
      );
    }

    await client.query("COMMIT");
    console.log("✅ 50 contactos creados correctamente");
  } catch (error) {
    await client.query("ROLLBACK");
    console.error("❌ Error en seeder:", error);
  } finally {
    client.release();
    process.exit();
  }
}

seedContacts();
