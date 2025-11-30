package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.graphics.Color
import android.view.View
import android.widget.TextView
import android.content.Intent
import com.example.myapplication.data.PaletteDao
import com.example.myapplication.data.PaletteEntity
import androidx.lifecycle.lifecycleScope
import android.widget.Toast
import kotlinx.coroutines.launch

import com.example.myapplication.network.ApiClient
import com.example.myapplication.network.Palette
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MainActivity : AppCompatActivity() {
    private lateinit var paletteDao: PaletteDao

    private var currentColors: List<String> = emptyList()
    private var currentTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val db = (application as MyApp).database
        paletteDao = db.paletteDao()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val buttonGenerate: Button = findViewById(R.id.button_generate)
        buttonGenerate.setOnClickListener {
            loadRandomPalette { colors, title ->
                val views = listOf(
                    findViewById<View>(R.id.view1),
                    findViewById<View>(R.id.view2),
                    findViewById<View>(R.id.view3),
                    findViewById<View>(R.id.view4),
                    findViewById<View>(R.id.view5)
                )

                views.forEachIndexed { index, view ->
                    val hex = colors.getOrNull(index) ?: return@forEachIndexed
                    val parsed = runCatching { Color.parseColor("#$hex") }.getOrNull()
                        ?: return@forEachIndexed
                    view.setBackgroundColor(parsed)
                }

                val paletteTitle = findViewById<TextView>(R.id.paletteTitle)
                paletteTitle.text = title

                currentColors = colors
                currentTitle = title
            }
        }

        val buttonFav: Button = findViewById(R.id.button_fav)
        buttonFav.setOnClickListener {
            val intent = Intent(this, FavActivity::class.java)
            startActivity(intent)
        }

        val buttonAddFav: Button = findViewById(R.id.button_add_fav)
        buttonAddFav.setOnClickListener {
            if (currentColors.isNotEmpty()) {
                val colorsString = currentColors.joinToString(",") // сохраняем список HEX через запятую
                lifecycleScope.launch {
                    paletteDao.insert(
                        PaletteEntity(
                            title = currentTitle,
                            colors = colorsString
                        )
                    )
                    Toast.makeText(this@MainActivity, "Палитра сохранена", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Сначала сгенерируйте палитру", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadRandomPalette(onResult: (List<String>, String) -> Unit) {
        ApiClient.instance.getRandomPalette().enqueue(object : Callback<List<Palette>> {
            override fun onResponse(
                call: Call<List<Palette>>,
                response: Response<List<Palette>>
            ) {
                if (response.isSuccessful) {
                    val palette = response.body()?.firstOrNull()
                    palette?.let {
                        onResult(it.colors, it.title)
                    }
                }
            }

            override fun onFailure(call: Call<List<Palette>>, t: Throwable) {
                println("Error: ${t.message}")
            }
        })
    }
}