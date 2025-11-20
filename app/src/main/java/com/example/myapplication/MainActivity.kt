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

import com.example.myapplication.network.ApiClient
import com.example.myapplication.network.Palette
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val buttonGenerate: Button = findViewById(R.id.button_generate)     // Кнопка вызывает функцию, которая делает запрос
        buttonGenerate.setOnClickListener {                                     // В результате получаем одну случайную палитру
            loadRandomPalette { colors, title ->                                // Затем меняются цвета пяти элементов экрана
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
            }
        }

        val buttonFav: Button = findViewById(R.id.button_fav)
        buttonFav.setOnClickListener {
            val intent = Intent(this, FavActivity::class.java)
            startActivity(intent)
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