package com.example.myweatherpauerapp.ui.adapter

import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myweatherpauerapp.data.model.Hour
import com.example.myweatherpauerapp.ui.theme.AppColors
import com.example.myweatherpauerapp.ui.theme.AppDimens
import com.example.myweatherpauerapp.ui.theme.AppStrings

class HourlyAdapter(private val hours: List<Hour>) : RecyclerView.Adapter<HourlyAdapter.HourlyViewHolder>() {

    inner class HourlyViewHolder(val view: TextView) : RecyclerView.ViewHolder(view)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyViewHolder {
        val textView = TextView(parent.context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setPadding(AppDimens.hourlyItemPadding, AppDimens.hourlyItemPadding, 
                          AppDimens.hourlyItemPadding, AppDimens.hourlyItemPadding)
                marginEnd = AppDimens.hourlyItemMarginEnd
            }
            setBackgroundColor(AppColors.hourlyItemBackground)
            setTextColor(AppColors.hourlyItemText)
            textSize = AppDimens.hourlyTextSize
            gravity = AppDimens.hourlyTextGravity
        }
        return HourlyViewHolder(textView)
    }

    override fun onBindViewHolder(holder: HourlyViewHolder, position: Int) {
        val hour = hours[position]
        val time = hour.time.split(" ")[1].substring(0, 5)
        holder.view.text = AppStrings.formatHourlyItem(time, hour.temp_c)
    }

    override fun getItemCount() = hours.size
}