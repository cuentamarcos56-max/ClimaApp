package com.example.climaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Image
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClimaApp()
        }
    }
}

@Composable
fun ClimaApp() {

    var ciudad by remember { mutableStateOf("") }

    var nombre by remember { mutableStateOf("") }
    var pais by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf(0.0) }
    var descripcion by remember { mutableStateOf("") }
    var icono by remember { mutableStateOf("") }

    val apiKey = "0b7a13a19d8b8568cda641b0979cbbfa"

    val fondo = when {
        temp > 30 -> MaterialTheme.colorScheme.errorContainer
        temp > 20 -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = fondo
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text("🌦️ Clima APP", style = MaterialTheme.typography.headlineMedium)

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(10.dp)
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    TextField(
                        value = ciudad,
                        onValueChange = { ciudad = it },
                        label = { Text("Ciudad") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            obtenerClima(ciudad, apiKey) { data ->
                                nombre = data.name
                                pais = data.sys.country
                                temp = data.main.temp
                                descripcion = data.weather[0].description
                                icono = data.weather[0].icon
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buscar")
                    }
                }
            }

            Spacer(modifier = Modifier.height(25.dp))

            if (nombre.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(25.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text("$nombre, $pais", style = MaterialTheme.typography.titleLarge)

                        Spacer(modifier = Modifier.height(10.dp))

                        Image(
                            painter = rememberAsyncImagePainter(
                                "https://openweathermap.org/img/wn/${icono}@2x.png"
                            ),
                            contentDescription = "clima",
                            modifier = Modifier.size(100.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text("${temp} °C", style = MaterialTheme.typography.headlineLarge)

                        Text(descripcion, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

// API
fun obtenerClima(
    ciudad: String,
    apiKey: String,
    onResult: (WeatherResponse) -> Unit
) {
    RetrofitClient.instance.getWeather(ciudad, apiKey)
        .enqueue(object : Callback<WeatherResponse> {

            override fun onResponse(
                call: Call<WeatherResponse>,
                response: Response<WeatherResponse>
            ) {
                if (response.isSuccessful) {
                    response.body()?.let { onResult(it) }
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                println("Error: ${t.message}")
            }
        })
}