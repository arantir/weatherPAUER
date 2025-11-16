package com.example.myweatherpauerapp

import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myweatherpauerapp.data.WeatherApiClient
import com.example.myweatherpauerapp.data.model.WeatherResponse
import com.example.myweatherpauerapp.ui.adapter.HourlyAdapter
import com.example.myweatherpauerapp.ui.theme.AppColors
import com.example.myweatherpauerapp.ui.theme.AppDimens
import com.example.myweatherpauerapp.ui.theme.AppStrings
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var scrollView: ScrollView
    private lateinit var mainLayout: LinearLayout
    private lateinit var currentWeatherLayout: LinearLayout
    private lateinit var hourlyRecyclerView: RecyclerView
    private lateinit var forecastLayout: LinearLayout

    private val weatherApi = WeatherApiClient.create()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createUI()
        loadWeatherData()
    }

    private fun createUI() {
        scrollView = ScrollView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(AppColors.background)
        }

        mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(AppDimens.mainPadding)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val title = TextView(this).apply {
            text = AppStrings.title
            textSize = AppDimens.titleTextSize
            setTextColor(AppColors.textPrimary)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, AppDimens.itemSpacing)
        }

        progressBar = ProgressBar(this).apply {
            visibility = LinearLayout.VISIBLE
        }

        currentWeatherLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, AppDimens.itemSpacing)
        }

        val hourlyLabel = TextView(this).apply {
            text = AppStrings.hourlyForecast
            textSize = AppDimens.sectionTitleTextSize
            setTextColor(AppColors.textPrimary)
            setPadding(0, 0, 0, AppDimens.smallSpacing)
        }

        hourlyRecyclerView = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = AppDimens.itemSpacing
            }
        }

        val forecastLabel = TextView(this).apply {
            text = AppStrings.threeDayForecast
            textSize = AppDimens.sectionTitleTextSize
            setTextColor(AppColors.textPrimary)
            setPadding(0, 0, 0, AppDimens.smallSpacing)
        }

        forecastLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        mainLayout.addView(title)
        mainLayout.addView(progressBar)
        mainLayout.addView(currentWeatherLayout)
        mainLayout.addView(hourlyLabel)
        mainLayout.addView(hourlyRecyclerView)
        mainLayout.addView(forecastLabel)
        mainLayout.addView(forecastLayout)

        scrollView.addView(mainLayout)
        setContentView(scrollView)
    }

    private fun loadWeatherData() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                progressBar.visibility = LinearLayout.VISIBLE
                val weather = withContext(Dispatchers.IO) {
                    weatherApi.getForecast(
                        key = "fa8b3df74d4042b9aa7135114252304",
                        query = "55.7569,37.6151",
                        days = 3
                    )
                }
                progressBar.visibility = LinearLayout.GONE
                displayWeatherData(weather)
            } catch (e: Exception) {
                progressBar.visibility = LinearLayout.GONE
                showErrorDialog(AppStrings.getErrorMessage(e.message ?: ""))
            }
        }
    }

    private fun displayWeatherData(weather: WeatherResponse) {
        displayCurrentWeather(weather.current)
        displayHourlyForecast(weather.forecast.forecastday.first().hour)
        displayThreeDayForecast(weather.forecast.forecastday)
    }

    private fun displayCurrentWeather(current: com.example.myweatherpauerapp.data.model.CurrentWeather) {
        currentWeatherLayout.removeAllViews()

        val tempText = TextView(this).apply {
            text = "${current.temp_c}°C"
            textSize = AppDimens.currentTempTextSize
            setTextColor(AppColors.accent)
            gravity = Gravity.CENTER
        }

        val conditionText = TextView(this).apply {
            text = current.condition.text
            textSize = AppDimens.bodyTextSize
            setTextColor(AppColors.textSecondary)
            gravity = Gravity.CENTER
        }

        val detailsText = TextView(this).apply {
            text = AppStrings.formatCurrentDetails(current.feelslike_c, current.wind_kph, current.humidity)
            textSize = AppDimens.bodyTextSize
            setTextColor(AppColors.textTertiary)
            gravity = Gravity.CENTER
        }

        currentWeatherLayout.addView(tempText)
        currentWeatherLayout.addView(conditionText)
        currentWeatherLayout.addView(detailsText)
    }

    private fun displayHourlyForecast(hours: List<com.example.myweatherpauerapp.data.model.Hour>) {
        val currentHour = hours.first { it.time.contains("00:00") }
        val todayHours = hours.filter { it.time > currentHour.time }.take(12)

        hourlyRecyclerView.adapter = HourlyAdapter(todayHours)
    }

    private fun displayThreeDayForecast(forecastDays: List<com.example.myweatherpauerapp.data.model.ForecastDay>) {
        forecastLayout.removeAllViews()

        forecastDays.forEach { day ->
            val dayLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, AppDimens.tinySpacing, 0, AppDimens.tinySpacing)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }

            val dateText = TextView(this).apply {
                text = day.date
                textSize = AppDimens.bodyTextSize
                setTextColor(AppColors.textPrimary)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val conditionText = TextView(this).apply {
                text = day.day.condition.text
                textSize = AppDimens.bodyTextSize
                setTextColor(AppColors.textSecondary)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val tempText = TextView(this).apply {
                text = AppStrings.formatDailyTemp(day.day.mintemp_c, day.day.maxtemp_c)
                textSize = AppDimens.bodyTextSize
                setTextColor(AppColors.accent)
                gravity = Gravity.END
            }

            dayLayout.addView(dateText)
            dayLayout.addView(conditionText)
            dayLayout.addView(tempText)
            forecastLayout.addView(dayLayout)
        }
    }

    private fun showErrorDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle(AppStrings.errorTitle)
            .setMessage(message)
            .setPositiveButton(AppStrings.retryButton) { _, _ -> loadWeatherData() }
            .setCancelable(false)
            .show()
    }
}