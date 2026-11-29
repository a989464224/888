package cn.edu.sicnu.cs.stu.yuxingcai.a888

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import cn.edu.sicnu.cs.stu.yuxingcai.a888.model.City
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type

/**
 * 主界面：多线程读取本地城市列表 JSON 并用 Gson 解析后展示。
 */
class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var adapter: CityAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        etSearch = findViewById(R.id.etSearch)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // 初始为空列表，加载完成后填充
        adapter = CityAdapter(emptyList())
        recyclerView.adapter = adapter

        adapter.onItemClick = { item ->
            // 选择城市后进入第二个界面查看天气详情
            val intent = Intent(this, WeatherActivity::class.java)
            intent.putExtra(WeatherActivity.EXTRA_CITY_CODE, item.cityCode)
            intent.putExtra(WeatherActivity.EXTRA_CITY_NAME, item.cityName)
            startActivity(intent)
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 多线程：在后台线程读取并解析本地 JSON，避免阻塞 UI
        loadCityList()
    }

    /**
     * 开启一条后台线程读取 raw 中的城市列表 JSON，并用 Gson 解析。
     */
    private fun loadCityList() {
        Thread {
            val items = try {
                val json = readFileFromRaw(R.raw.citycode)
                parseCityList(json)
            } catch (e: Exception) {
                e.printStackTrace()
                emptyList()
            }
            runOnUiThread {
                if (items.isEmpty()) {
                    Toast.makeText(this, R.string.load_city_failed, Toast.LENGTH_SHORT).show()
                } else {
                    adapter = CityAdapter(items)
                    adapter.onItemClick = { item ->
                        val intent = Intent(this, WeatherActivity::class.java)
                        intent.putExtra(WeatherActivity.EXTRA_CITY_CODE, item.cityCode)
                        intent.putExtra(WeatherActivity.EXTRA_CITY_NAME, item.cityName)
                        startActivity(intent)
                    }
                    recyclerView.adapter = adapter
                }
            }
        }.start()
    }

    /**
     * 从 raw 资源读取文件内容。
     */
    private fun readFileFromRaw(rawId: Int): String {
        return resources.openRawResource(rawId).bufferedReader().use { it.readText() }
    }

    /**
     * 用 Gson 解析城市 JSON，并整理为带省份名称的城市列表。
     */
    private fun parseCityList(json: String): List<CityItem> {
        val type: Type = object : TypeToken<List<City>>() {}.type
        val all: List<City> = Gson().fromJson(json, type) ?: emptyList()

        // 省份 id -> 省份名称
        val provinceMap = all
            .filter { !it.isWeatherCity }
            .associate { it.id to (it.cityName ?: "") }

        return all
            .filter { it.isWeatherCity }
            .map { city ->
                val province = if (city.pid == 0L) null else provinceMap[city.pid]
                CityItem(
                    cityCode = city.cityCode ?: "",
                    cityName = city.cityName ?: "",
                    provinceName = province
                )
            }
            .filter { it.cityCode.isNotBlank() && it.cityName.isNotBlank() }
    }
}
