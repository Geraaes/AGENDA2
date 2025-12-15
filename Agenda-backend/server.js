import dotenv from "dotenv";
dotenv.config();
import app from "./app.js";

app.listen(process.env.PORT || 3000, "0.0.0.0", () => {
  console.log("Servidor corriendo en puerto", process.env.PORT || 3000);
});
