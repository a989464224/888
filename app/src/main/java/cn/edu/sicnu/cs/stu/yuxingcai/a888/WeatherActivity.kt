package cn.edu.sicnu.cs.stu.yuxingcai.a888

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import cn.edu.sicnu.cs.stu.yuxingcai.a888.model.Forecast
import cn.edu.sicnu.cs.stu.yuxingcai.a888.model.WeatherResponse
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson

/**
 * 第二个界面：根据城市编码请求天气接口，展示该城市的详细天气信息。
 */
class WeatherActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CITY_CODE = "city_code"
        const val EXTRA_CITY_NAME = "city_name"
        private const val WEATHER_URL = "http://t.weather.itboy.net/api/weather/city/%s"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather)

        val cityCode = intent.getStringExtra(EXTRA_CITY_CODE).orEmpty()
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME).orEmpty()

        findViewById<TextView>(R.id.tvCityName).text = cityName

        requestWeather(cityCode)
    }

    /** 使用 Volley 发起网络请求获取天气 JSON，并用 Gson 解析。 */
    private fun requestWeather(cityCode: String) {
        val url = String.format(WEATHER_URL, cityCode)
        val queue = Volley.newRequestQueue(this)

        val request = StringRequest(
            url,
            Response.Listener { response -> renderWeather(response) },
            Response.ErrorListener {
                Toast.makeText(this, R.string.weather_failed, Toast.LENGTH_SHORT).show()
            }
        )

        queue.add(request)
    }

    private fun renderWeather(json: String) {
        try {
            val result = Gson().fromJson(json, WeatherResponse::class.java)
            val data = result.data
            val today = data?.forecast?.firstOrNull()

            if (data == null || today == null) {
                Toast.makeText(this, R.string.weather_failed, Toast.LENGTH_SHORT).show()
                return
            }

            // 更新时间
            findViewById<TextView>(R.id.tvUpdateTime).text = result.cityInfo?.updateTime ?: result.time ?: ""

            // 当前天气
            findViewById<ImageView>(R.id.ivIcon).setImageResource(weatherIcon(today.type))
            findViewById<TextView>(R.id.tvWendu).text = "${data.wendu ?: "--"}°"
            findViewById<TextView>(R.id.tvType).text = today.type ?: ""
            findViewById<TextView>(R.id.tvHighLow).text = "${today.low ?: ""} / ${today.high ?: ""}"

            // 详细信息
            findViewById<TextView>(R.id.tvShidu).text = "${getString(R.string.humidity)} ${data.shidu ?: "--"}"
            findViewById<TextView>(R.id.tvPm25).text = "${getString(R.string.pm25)} ${data.pm25 ?: "--"}"
            findViewById<TextView>(R.id.tvQuality).text = "${getString(R.string.air_quality)} ${data.quality ?: "--"}"
            findViewById<TextView>(R.id.tvWind).text =
                "${getString(R.string.wind)} ${today.fx ?: "--"} ${today.fl ?: ""}"
            findViewById<TextView>(R.id.tvSunrise).text = "${getString(R.string.sunrise)} ${today.sunrise ?: "--"}"
            findViewById<TextView>(R.id.tvSunset).text = "${getString(R.string.sunset)} ${today.sunset ?: "--"}"
            findViewById<TextView>(R.id.tvGanmao).text =
                "${getString(R.string.cold_tip)}：${data.ganmao ?: "无"}"

            // 未来 7 天预报（跳过今天，展示明天起 7 天）
            val forecast = data.forecast.drop(1).take(7)
            renderForecast(forecast)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, R.string.weather_failed, Toast.LENGTH_SHORT).show()
        }
    }

    /** 动态生成未来天气预报列表项。 */
    private fun renderForecast(forecast: List<Forecast>) {
        val container = findViewById<LinearLayout>(R.id.forecastContainer)
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)

        forecast.forEach { item ->
            val row = inflater.inflate(R.layout.item_forecast, container, false)
            row.findViewById<TextView>(R.id.tvWeek).text =
                "${item.week} ${item.ymd?.substringAfter("-", "") ?: item.date}"
            row.findViewById<ImageView>(R.id.ivIcon).setImageResource(weatherIcon(item.type))
            row.findViewById<TextView>(R.id.tvType).text = item.type ?: ""
            row.findViewById<TextView>(R.id.tvTemp).text =
                "${item.low?.replace("低温 ", "") ?: ""} / ${item.high?.replace("高温 ", "") ?: ""}"
            container.addView(row)
        }
    }

    /** 根据天气类型文字映射到对应的天气图标资源。 */
    private fun weatherIcon(type: String?): Int {
        return when {
            type.isNullOrBlank() -> R.drawable.sun
            type.contains("雷") -> R.drawable.thunder
            type.contains("雪") -> R.drawable.snow
            type.contains("雨") -> R.drawable.rain
            type.contains("阴") -> R.drawable.mcloud
            type.contains("云") -> R.drawable.cloud
            type.contains("晴") -> R.drawable.sun
            else -> R.drawable.sun
        }
    }
}
