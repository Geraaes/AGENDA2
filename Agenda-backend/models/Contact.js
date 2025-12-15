export default class Contact {
  constructor({ id, name, email, phone, images = [] }) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.phone = phone;
    this.images = images; // array de imágenes polimórficas
  }
}
