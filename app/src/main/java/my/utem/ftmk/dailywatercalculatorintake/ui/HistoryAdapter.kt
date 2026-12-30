package my.utem.ftmk.dailywatercalculatorintake.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import my.utem.ftmk.dailywatercalculatorintake.R
import my.utem.ftmk.dailywatercalculatorintake.data.local.WaterHistoryEntity

class HistoryAdapter(
    private var historyList: List<WaterHistoryEntity>
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tv_history_date)
        val tvAmount: TextView = itemView.findViewById(R.id.tv_history_amount)
        val tvPercentage: TextView = itemView.findViewById(R.id.tv_history_percentage)
        val progressBar: ProgressBar = itemView.findViewById(R.id.progress_bar_history)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = historyList[position]
        val context = holder.itemView.context

        holder.tvDate.text = item.date
        holder.tvAmount.text = "${String.format("%,d", item.amountMl)}ml / ${String.format("%,d", item.goalMl)}ml"
        val pct = item.percentage
        holder.tvPercentage.text = "$pct%"
        holder.progressBar.progress = pct.coerceAtMost(100)

        // Dynamic Color Coding:
        // 100%+ -> Success Green, 75-99% -> Water Blue, <75% -> Warning Amber
        when {
            pct >= 100 -> {
                holder.tvPercentage.setTextColor(ContextCompat.getColor(context, R.color.success_green))
                holder.tvPercentage.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.success_green_light))
            }
            pct >= 75 -> {
                holder.tvPercentage.setTextColor(ContextCompat.getColor(context, R.color.water_blue))
                holder.tvPercentage.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.water_blue_light))
            }
            else -> {
                holder.tvPercentage.setTextColor(ContextCompat.getColor(context, R.color.warning_amber))
                holder.tvPercentage.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.warning_amber_light))
            }
        }
    }

    override fun getItemCount(): Int = historyList.size

    fun updateData(newList: List<WaterHistoryEntity>) {
        this.historyList = newList
        notifyDataSetChanged()
    }
}
