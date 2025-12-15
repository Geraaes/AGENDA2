package com.drt.agendaapp.ui.create

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.drt.agendaapp.R
import com.drt.agendaapp.api.ApiService
import com.drt.agendaapp.model.Contact
import com.google.android.material.textfield.TextInputEditText
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File

class CreateContactActivity : AppCompatActivity() {

    private lateinit var edtName: TextInputEditText
    private lateinit var edtEmail: TextInputEditText
    private lateinit var edtPhone: TextInputEditText
    private lateinit var imgContact: ImageView
    private var imageUri: Uri? = null
    private var contactId: Int = -1
    private lateinit var api: ApiService

    // URL base del backend
    private val BASE_URL = "http://10.0.2.2:3000/"

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
        imgContact.setImageURI(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_contact)

        edtName = findViewById(R.id.edtName)
        edtEmail = findViewById(R.id.edtEmail)
        edtPhone = findViewById(R.id.edtPhone)
        imgContact = findViewById(R.id.imgContact)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val imgCamera = findViewById<ImageView>(R.id.imgCamera)
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        // Retrofit
        api = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        // Si viene ID, estamos editando
        contactId = intent.getIntExtra("id", -1)
        if (contactId != -1) {
            btnSave.text = "Actualizar contacto"
            loadContact(contactId)
        }

        // Selección de imagen
        imgContact.setOnClickListener { pickImage.launch("image/*") }
        imgCamera.setOnClickListener { pickImage.launch("image/*") }

        btnSave.setOnClickListener { saveOrUpdateContact() }
    }

    private fun saveOrUpdateContact() {
        val name = edtName.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val phone = edtPhone.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        // Preparar imagen opcional
        val imagePart = imageUri?.let { uri ->
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val tempFile = File(cacheDir, "contact_${System.currentTimeMillis()}.jpg")
                tempFile.outputStream().use { output -> inputStream.copyTo(output) }
                MultipartBody.Part.createFormData(
                    "image",
                    tempFile.name,
                    tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                )
            }
        }

        if (contactId == -1) {
            // Crear contacto
            api.createContact(
                name.toRequestBody("text/plain".toMediaTypeOrNull()),
                email.toRequestBody("text/plain".toMediaTypeOrNull()),
                phone.toRequestBody("text/plain".toMediaTypeOrNull()),
                imagePart
            ).enqueue(createOrUpdateCallback("Contacto guardado"))
        } else {
            // Actualizar contacto
            updateContactWithImage(name, email, phone, imagePart)
        }
    }

    private fun updateContactWithImage(name: String, email: String, phone: String, imagePart: MultipartBody.Part?) {
        api.updateContact(
            contactId,
            name.toRequestBody("text/plain".toMediaTypeOrNull()),
            email.toRequestBody("text/plain".toMediaTypeOrNull()),
            phone.toRequestBody("text/plain".toMediaTypeOrNull()),
            imagePart
        ).enqueue(createOrUpdateCallback("Contacto actualizado"))
    }

    private fun loadContact(id: Int) {
        api.getContact(id).enqueue(object : Callback<Contact> {
            override fun onResponse(call: Call<Contact>, response: Response<Contact>) {
                if (response.isSuccessful && response.body() != null) {
                    val contact = response.body()!!
                    edtName.setText(contact.name)
                    edtEmail.setText(contact.email)
                    edtPhone.setText(contact.phone)
                    val imageUrl = contact.images.firstOrNull()?.url
                    loadImage(imageUrl)
                }
            }

            override fun onFailure(call: Call<Contact>, t: Throwable) {
                Toast.makeText(this@CreateContactActivity, "Error al cargar contacto", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun createOrUpdateCallback(msg: String) = object : Callback<Contact> {
        override fun onResponse(call: Call<Contact>, response: Response<Contact>) {
            if (response.isSuccessful && response.body() != null) {
                val updatedContact = response.body()!!
                val imageUrl = updatedContact.images.firstOrNull()?.url
                loadImage(imageUrl)
                Toast.makeText(this@CreateContactActivity, msg, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this@CreateContactActivity, "Error al actualizar", Toast.LENGTH_SHORT).show()
            }
        }

        override fun onFailure(call: Call<Contact>, t: Throwable) {
            Toast.makeText(this@CreateContactActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadImage(url: String?) {
        if (!url.isNullOrEmpty()) {
            Glide.with(this)
                .load(url) // URL completa enviada por backend
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .circleCrop()
                .skipMemoryCache(true)
                .into(imgContact)
        } else {
            imgContact.setImageResource(R.drawable.ic_person)
        }
    }
}
