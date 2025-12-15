package com.drt.agendaapp.ui.detail

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.bumptech.glide.Glide
import com.drt.agendaapp.R
import com.drt.agendaapp.api.ApiService
import com.drt.agendaapp.model.Contact
import com.drt.agendaapp.model.Image
import com.drt.agendaapp.ui.create.CreateContactActivity
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class DetailActivity : AppCompatActivity() {

    private lateinit var api: ApiService
    private var contactId: Int = -1

    // Ya no necesitamos concatenar BASE_URL
    private val BASE_URL = "http://10.0.2.2:3000/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // TOOLBAR
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Contacto"

        // Obtener ID del contacto
        contactId = intent.getIntExtra("id", -1)
        if (contactId == -1) {
            Toast.makeText(this, "Contacto inválido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Inicializar Retrofit
        api = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        loadContact(contactId)

        // ELIMINAR CONTACTO
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            api.deleteContact(contactId).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Toast.makeText(this@DetailActivity, "Contacto eliminado", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@DetailActivity, "Error al eliminar", Toast.LENGTH_SHORT).show()
                    }
                }
                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Toast.makeText(this@DetailActivity, "Error de conexión", Toast.LENGTH_SHORT).show()
                }
            })
        }

        // ACCIONES RÁPIDAS
        findViewById<ImageButton>(R.id.btnMessage).setOnClickListener { showToast("Enviar mensaje") }
        findViewById<ImageButton>(R.id.btnCall).setOnClickListener { showToast("Llamar") }
        findViewById<ImageButton>(R.id.btnVideo).setOnClickListener { showToast("Videollamada") }
        findViewById<ImageButton>(R.id.btnEmail).setOnClickListener { showToast("Enviar correo") }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        loadContact(contactId)
    }

    private fun loadContact(id: Int) {
        api.getContact(id).enqueue(object : Callback<Contact> {
            override fun onResponse(call: Call<Contact>, response: Response<Contact>) {
                val contact = response.body()
                if (!response.isSuccessful || contact == null) {
                    Toast.makeText(this@DetailActivity, "Error al cargar contacto", Toast.LENGTH_SHORT).show()
                    return
                }

                // Mostrar datos
                findViewById<TextView>(R.id.txtName).text = contact.name
                findViewById<TextView>(R.id.txtEmail).text = contact.email
                findViewById<TextView>(R.id.txtPhone).text = contact.phone

                // Mostrar imagen
                val imageView = findViewById<ImageView>(R.id.imgContact)
                val firstImage: Image? = contact.images.firstOrNull()

                val imageUrl = firstImage?.url?.takeIf { it.isNotEmpty() }

                if (!imageUrl.isNullOrEmpty()) {
                    Log.d("DetailActivity", "Cargando imagen: $imageUrl")
                    Glide.with(this@DetailActivity)
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_person)
                        .error(R.drawable.ic_person)
                        .circleCrop()
                        .into(imageView)
                } else {
                    imageView.setImageResource(R.drawable.ic_person)
                }
            }

            override fun onFailure(call: Call<Contact>, t: Throwable) {
                Toast.makeText(this@DetailActivity, "Error de conexión: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_detail, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { finish(); true }
            R.id.action_edit -> {
                val intent = Intent(this, CreateContactActivity::class.java)
                intent.putExtra("id", contactId)
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
