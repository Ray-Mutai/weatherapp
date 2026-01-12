package com.example.weatherforecast

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var cityTextView: TextView
    private lateinit var temperatureTextView: TextView
    private lateinit var conditionTextView: TextView
    private lateinit var fetchWeatherButton: Button
    private lateinit var cityEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cityTextView = findViewById(R.id.cityTextView)
        temperatureTextView = findViewById(R.id.temperatureTextView)
        conditionTextView = findViewById(R.id.conditionTextView)
        fetchWeatherButton = findViewById(R.id.fetchWeatherButton)
        cityEditText = findViewById(R.id.cityEditText)

        fetchWeatherButton.setOnClickListener {
            fetchWeatherData()
        }
    }

    private fun fetchWeatherData() {
        val apiKey = "e2414aae4c32fb6f247dde7ba0a6c7f7"
        val city = cityEditText.text.toString()

        if (city.isNotEmpty()) {
            val encodedCity = try {
                URLEncoder.encode(city, "UTF-8")
            } catch (e: Exception) {
                e.printStackTrace()
                city
            }
            val url = "https://api.openweathermap.org/data/2.5/weather?q=$encodedCity&appid=$apiKey&units=metric"

            val queue = Volley.newRequestQueue(this)
            val jsonObjectRequest = JsonObjectRequest(
                Request.Method.GET, url, null,
                {
                    response ->
                    updateUI(response)
                },
                {
                    error ->
                    cityTextView.text = "City not found"
                    temperatureTextView.text = ""
                    conditionTextView.text = ""
                }
            )
            queue.add(jsonObjectRequest)
        } else {
            cityTextView.text = "Please enter a city"
            temperatureTextView.text = ""
            conditionTextView.text = ""
        }
    }

    private fun updateUI(response: JSONObject) {
        val main = response.getJSONObject("main")
        val weather = response.getJSONArray("weather").getJSONObject(0)

        val cityName = response.getString("name")
        val temperature = main.getString("temp")
        val condition = weather.getString("main")

        cityTextView.text = cityName
        temperatureTextView.text = "$temperature°C"
        conditionTextView.text = condition
    }
}
