package com.example.myweatherpauerapp.ui.theme

object AppStrings {
    const val appName = "Weather App"
    const val title = "Погода в Москве"
    const val hourlyForecast = "Почасовой прогноз"
    const val threeDayForecast = "Прогноз на 3 дня"
    const val errorTitle = "Ошибка"
    const val retryButton = "Повторить"
    const val unknownError = "Неизвестная ошибка"
    
    fun formatCurrentDetails(feelsLike: Double, wind: Double, humidity: Int): String {
        return "Ощущается как: ${feelsLike}°C\nВетер: ${wind} км/ч\nВлажность: ${humidity}%"
    }
    
    fun formatDailyTemp(min: Double, max: Double): String {
        return "${min}° / ${max}°"
    }
    
    fun formatHourlyItem(time: String, temp: Double): String {
        return "$time\n${temp}°C"
    }
    
    fun getErrorMessage(message: String): String {
        return message.ifEmpty { unknownError }
    }
}