package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.PaletteEntity
import kotlinx.coroutines.launch

class FavActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: PaletteAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fav)

        recyclerView = findViewById(R.id.recyclerViewFav)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val db = (application as MyApp).database
        val paletteDao = db.paletteDao()

        lifecycleScope.launch {
            val palettes: List<PaletteEntity> = paletteDao.getAll()
            adapter = PaletteAdapter(palettes)
            recyclerView.adapter = adapter
        }

        val button_to_main: Button = findViewById(R.id.button_to_main)
        button_to_main.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
}