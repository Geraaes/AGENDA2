package com.drt.agendaapp.ui.main

import android.content.Intent
import android.os.Bundle
import android.widget.SearchView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.drt.agendaapp.R
import com.drt.agendaapp.api.ApiService
import com.drt.agendaapp.model.Contact
import com.drt.agendaapp.ui.create.CreateContactActivity
import com.drt.agendaapp.ui.detail.DetailActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: ContactAdapter
    private lateinit var api: ApiService
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 🔹 Toolbar
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // 🔹 RecyclerView
        recycler = findViewById(R.id.recyclerContacts)
        recycler.layoutManager = LinearLayoutManager(this)

        // 🔹 Inicializar adapter vacío
        adapter = ContactAdapter(emptyList()) { contact ->
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("id", contact.id)
            startActivity(intent)
        }
        recycler.adapter = adapter

        // 🔹 FAB
        findViewById<FloatingActionButton>(R.id.btnAdd).setOnClickListener {
            startActivity(Intent(this, CreateContactActivity::class.java))
        }

        // 🔍 SearchView
        val searchView = findViewById<SearchView>(R.id.searchView)
        searchView.queryHint = "Buscar contactos"
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                adapter.filter(newText.orEmpty())
                return true
            }
        })

        // 🔹 Retrofit
        api = Retrofit.Builder()
            .baseUrl("http://10.0.2.2:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    override fun onResume() {
        super.onResume()
        loadContacts()
    }

    private fun loadContacts() {
        api.getContacts().enqueue(object : Callback<List<Contact>> {
            override fun onResponse(call: Call<List<Contact>>, response: Response<List<Contact>>) {
                if (response.isSuccessful && response.body() != null) {
                    val contacts = response.body()!!
                    // 🔹 Actualizar lista en el adapter
                    adapter.updateList(contacts)
                } else {
                    Toast.makeText(this@MainActivity, "Error al cargar contactos", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<List<Contact>>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Error de conexión: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
