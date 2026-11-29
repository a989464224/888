package cn.edu.sicnu.cs.stu.yuxingcai.a888.model

import com.google.gson.annotations.SerializedName

/**
 * 天气接口返回的整体结构。
 * 接口: http://t.weather.itboy.net/api/weather/city/{city_code}
 */
data class WeatherResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("status") val status: Int?,
    @SerializedName("date") val date: String?,
    @SerializedName("time") val time: String?,
    @SerializedName("cityInfo") val cityInfo: CityInfo?,
    @SerializedName("data") val data: WeatherData?
)

data class CityInfo(
    @SerializedName("city") val city: String?,
    @SerializedName("citykey") val citykey: String?,
    @SerializedName("parent") val parent: String?,
    @SerializedName("updateTime") val updateTime: String?
)

data class WeatherData(
    @SerializedName("shidu") val shidu: String?,
    @SerializedName("pm25") val pm25: Double?,
    @SerializedName("pm10") val pm10: Double?,
    @SerializedName("quality") val quality: String?,
    @SerializedName("wendu") val wendu: String?,
    @SerializedName("ganmao") val ganmao: String?,
    @SerializedName("forecast") val forecast: List<Forecast>?,
    @SerializedName("yesterday") val yesterday: Forecast?
)

data class Forecast(
    @SerializedName("date") val date: String?,
    @SerializedName("high") val high: String?,
    @SerializedName("low") val low: String?,
    @SerializedName("ymd") val ymd: String?,
    @SerializedName("week") val week: String?,
    @SerializedName("sunrise") val sunrise: String?,
    @SerializedName("sunset") val sunset: String?,
    @SerializedName("aqi") val aqi: Int?,
    @SerializedName("fx") val fx: String?,
    @SerializedName("fl") val fl: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("notice") val notice: String?
)
