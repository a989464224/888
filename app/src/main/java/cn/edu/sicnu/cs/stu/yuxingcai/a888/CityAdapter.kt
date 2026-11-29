package cn.edu.sicnu.cs.stu.yuxingcai.a888

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/**
 * 城市列表适配器。
 * 展示城市名称，并在右侧显示所属省份，方便区分同名城市。
 */
class CityAdapter(
    private val items: List<CityItem>
) : RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    private var filtered: List<CityItem> = items
    var onItemClick: ((CityItem) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_city, parent, false)
        return CityViewHolder(view)
    }

    override fun getItemCount(): Int = filtered.size

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        holder.bind(filtered[position])
    }

    fun filter(keyword: String) {
        val k = keyword.trim()
        filtered = if (k.isEmpty()) {
            items
        } else {
            items.filter { it.cityName.contains(k, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    inner class CityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvCity = itemView.findViewById<TextView>(R.id.tvCityName)
        private val tvProvince = itemView.findViewById<TextView>(R.id.tvProvince)

        fun bind(item: CityItem) {
            tvCity.text = item.cityName
            tvProvince.text = item.provinceName ?: ""
            tvProvince.visibility = if (item.provinceName.isNullOrBlank()) View.GONE else View.VISIBLE
            itemView.setOnClickListener { onItemClick?.invoke(item) }
        }
    }
}

/** 适配器使用的城市展示模型 */
data class CityItem(
    val cityCode: String,
    val cityName: String,
    val provinceName: String?
)
