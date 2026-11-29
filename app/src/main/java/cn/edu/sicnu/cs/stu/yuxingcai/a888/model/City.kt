package cn.edu.sicnu.cs.stu.yuxingcai.a888.model

import com.google.gson.annotations.SerializedName

/**
 * 本地城市列表 citycode.json 中的单条记录。
 * 该文件是一个“省 -> 市”的树形结构：
 *  - pid == 0 且 city_code 为空  表示省/直辖市；
 *  - pid 指向上级省份 id，city_code 非空 表示可查询天气的城市。
 */
data class City(
    @SerializedName("id") val id: Long,
    @SerializedName("pid") val pid: Long,
    @SerializedName("city_code") val cityCode: String?,
    @SerializedName("city_name") val cityName: String?,
    @SerializedName("post_code") val postCode: String?,
    @SerializedName("area_code") val areaCode: String?,
    @SerializedName("ctime") val ctime: String?
) {
    /** 是否是可以查询天气的城市（拥有 101 开头的城市编码） */
    val isWeatherCity: Boolean
        get() = !cityCode.isNullOrBlank()
}
