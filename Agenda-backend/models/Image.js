export default class Image {
  constructor({ id, url, imageable_id, imageable_type }) {
    this.id = id;
    this.url = url; // usar 'url' para coincidir con la migración
    this.imageable_id = imageable_id;
    this.imageable_type = imageable_type;
  }
}
