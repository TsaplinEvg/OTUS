import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mongodb.client.MongoClients
import okhttp3.OkHttpClient
import okhttp3.Request

data class University(
    val name: String,
    val country: String,
    val web_pages: List<String>
)

fun main() {
    val client = OkHttpClient()
    val gson = Gson()
    val mongoClient = MongoClients.create("mongodb://localhost:27017")
    val collection = mongoClient.getDatabase("universities_db").getCollection("universities")

    var universities: List<University> = emptyList()

    while (universities.isEmpty()) {
        print("Введите страну (например: Russian Federation): ")
        val country = readLine() ?: continue

        println("Загружаю список университетов...")
        val url = "http://universities.hipolabs.com/search?country=${country.replace(" ", "%20")}"
        val request = Request.Builder().url(url).build()
        val response = client.newCall(request).execute()
        val json = response.body?.string() ?: continue

        val type = object : TypeToken<List<University>>() {}.type
        universities = gson.fromJson(json, type)

        if (universities.isEmpty()) {
            println("Ничего не найдено для '$country'. Попробуйте ещё раз.")
        }
    }

    println("Найдено: ${universities.size} университетов")

    collection.drop()
    universities.forEach { uni ->
        val doc = org.bson.Document("name", uni.name)
            .append("country", uni.country)
            .append("web_pages", uni.web_pages)
        collection.insertOne(doc)
    }
    println("Данные сохранены в БД!")

    while (true) {
        print("\nВведите название( или его часть) для поиска (или 'выход'): ")
        val query = readLine() ?: break
        if (query == "выход") break

        val results = collection.find(
            org.bson.Document("name", org.bson.Document("\$regex", query).append("\$options", "i"))
        )

        val found = results.toList()
        if (found.isEmpty()) {
            println("Ничего не найдено")
        } else {
            found.forEach { println("- ${it["name"]} | ${it["web_pages"]}") }
        }
    }

    mongoClient.close()
}