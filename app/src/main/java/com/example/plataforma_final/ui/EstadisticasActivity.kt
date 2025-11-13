package com.example.plataforma_final.ui

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.plataforma_final.api.RetrofitClient
import com.example.plataforma_final.api.RetrofitGeoref
import com.example.plataforma_final.model.UsuariosResponse   // ✅ correcto   // 🔹 clase correcta del paquete api
import com.example.plataforma_final.model.Usuario         // 🔹 tu entidad de usuario
import com.example.plataforma_final.api.Localidad         // 🔹 clase Localidad definida en api
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.XAxis
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.text.Normalizer
import com.example.plataforma_final.R

// 🔧 Función auxiliar para normalizar nombres de localidades
fun normalizarNombre(nombre: String): String {
    val normalized = Normalizer.normalize(nombre, Normalizer.Form.NFD)
    return normalized.replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase()
        .trim()
}

class EstadisticasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_estadisticas)

        val pieChart = findViewById<PieChart>(R.id.pieChart)
        val barChart = findViewById<BarChart>(R.id.barChart)
        val webView = findViewById<WebView>(R.id.webViewMap)

        webView.settings.javaScriptEnabled = true
        webView.loadUrl("file:///android_asset/map.html")

        // 🔧 Ajuste para que el mapa no se pelee con el scroll general
        webView.isVerticalScrollBarEnabled = false
        webView.isHorizontalScrollBarEnabled = false
        webView.setOnTouchListener { v, _ ->
            v.parent.requestDisallowInterceptTouchEvent(true)
            false
        }

        lifecycleScope.launch {
            try {
                // 🔹 UsuariosResponse debe tener success y data: List<Usuario>
                val usuariosResp: UsuariosResponse = RetrofitClient.instance.listarUsuarios()
                val usuarios: List<Usuario> = usuariosResp.data

                Log.e("EstadisticasActivity", "Success: ${usuariosResp.success}, cantidad: ${usuarios.size}")
                usuarios.forEach { u ->
                    Log.e("EstadisticasActivity", "Usuario: ${u.id_usuario} - ${u.nombre} (${u.rol})")
                }

                val agrupado = usuarios.groupBy { Pair(it.provincia.trim(), it.departamento.trim()) }
                val cacheLocalidades = mutableMapOf<Pair<String, String>, List<Localidad>>()
                val usuariosConCoord = mutableListOf<Map<String, Any>>()

                for ((provDepto, listaUsuarios) in agrupado) {
                    val (provincia, departamento) = provDepto
                    val localidades = cacheLocalidades.getOrPut(provDepto) {
                        RetrofitGeoref.instance.localidades(provincia, departamento).localidades
                    }

                    listaUsuarios.forEach { u ->
                        val match = localidades.firstOrNull {
                            normalizarNombre(it.nombre) == normalizarNombre(u.ciudad)
                        }
                        if (match != null) {
                            Log.d("EstadisticasActivity", "✔ Match: ${u.ciudad} → ${match.centroide.lat}, ${match.centroide.lon}")
                            usuariosConCoord += mapOf(
                                "nombre" to u.nombre,
                                "rol" to u.rol,
                                "lat" to match.centroide.lat,
                                "lon" to match.centroide.lon
                            )
                        } else {
                            Log.d("EstadisticasActivity", "✘ No se encontró localidad para: ${u.ciudad} (provincia: ${u.provincia}, depto: ${u.departamento})")
                        }
                    }
                }

                // PieChart: tutores vs alumnos
                val tutores = usuarios.count { it.rol.lowercase() == "tutor" }
                val alumnos = usuarios.count { it.rol.lowercase() == "alumno" }

                val pieEntries = listOf(
                    PieEntry(tutores.toFloat(), "Tutores"),
                    PieEntry(alumnos.toFloat(), "Alumnos")
                )
                val pieDataSet = PieDataSet(pieEntries, "Usuarios")
                pieDataSet.colors = listOf(
                    Color.parseColor("#6A0DAD"),
                    Color.parseColor("#CBA6F7")
                )
                pieChart.data = PieData(pieDataSet)
                pieChart.invalidate()

                pieChart.setUsePercentValues(true)
                pieChart.description.isEnabled = false
                pieChart.setEntryLabelColor(Color.BLACK)
                pieChart.setEntryLabelTextSize(14f)
                pieChart.setHoleColor(Color.TRANSPARENT)
                pieChart.setTransparentCircleAlpha(0)
                pieChart.setDrawCenterText(true)
                pieChart.centerText = "Distribución de roles"
                pieChart.animateY(1000, Easing.EaseInOutQuad)

                // BarChart: usuarios por provincia
                val usuariosPorProvincia = usuarios.groupBy { it.provincia.trim() }
                val provincias = usuariosPorProvincia.keys.sorted()
                val barEntries = provincias.mapIndexed { index, prov ->
                    BarEntry(index.toFloat(), usuariosPorProvincia[prov]?.size?.toFloat() ?: 0f)
                }
                val barDataSet = BarDataSet(barEntries, "Usuarios por provincia")
                barDataSet.color = Color.parseColor("#A78BFA")
                val barData = BarData(barDataSet)

                barChart.data = barData
                barChart.xAxis.valueFormatter = IndexAxisValueFormatter(provincias)
                barChart.xAxis.granularity = 1f
                barChart.xAxis.labelRotationAngle = -45f
                barChart.invalidate()

                barChart.description.isEnabled = false
                barChart.setFitBars(true)
                barChart.setDrawGridBackground(false)
                barChart.setDrawBarShadow(false)
                barChart.setDrawValueAboveBar(true)
                barChart.animateY(1000)

                barChart.axisLeft.textColor = Color.DKGRAY
                barChart.axisRight.isEnabled = false
                barChart.xAxis.textColor = Color.DKGRAY
                barChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
                barChart.xAxis.setDrawGridLines(false)

                barChart.legend.isEnabled = true
                barChart.legend.textColor = Color.DKGRAY

                // Mapa: enviar coordenadas al WebView
                val json = Gson().toJson(usuariosConCoord)
                val safeJson = json.replace("'", "\\'")
                webView.evaluateJavascript("loadUsuarios('$safeJson')", null)

            } catch (e: Exception) {
                Log.e("EstadisticasActivity", "Error en estadísticas", e)
            }
        }
    }
}