enum class HttpMethod { GET, POST, PUT, DELETE }

data class HttpRequest(
    val method: HttpMethod,
    val url: String,
    val headers: Map<String, String>,
    val body: String? = null
) {
    override fun toString(): String = buildString {
        appendLine("$method $url")
        if (headers.isNotEmpty()) {
            appendLine("Headers:")
            headers.forEach { (k, v) -> appendLine("  $k: $v") }
        }
        if (body != null) appendLine("Body: $body")
    }
}

class HeaderBuilder {
    private val headers = mutableMapOf<String, String>()
    fun contentType(value: String) { headers["Content-Type"] = value }
    fun authorization(value: String) { headers["Authorization"] = value }
    fun custom(name: String, value: String) { headers[name] = value }
    fun build(): Map<String, String> = headers.toMap()
}

class RequestBuilder(private val method: HttpMethod) {
    private var url: String = ""
    private var headers: Map<String, String> = emptyMap()
    private var body: String? = null

    fun url(value: String) { url = value }
    fun header(block: HeaderBuilder.() -> Unit) { headers = HeaderBuilder().apply(block).build() }
    fun body(value: String) { body = value }

    fun build(): HttpRequest {
        require(url.isNotBlank()) { "URL must be specified" }
        return HttpRequest(method, url, headers, body)
    }
}

fun get(block: RequestBuilder.() -> Unit) = RequestBuilder(HttpMethod.GET).apply(block).build()
fun post(block: RequestBuilder.() -> Unit) = RequestBuilder(HttpMethod.POST).apply(block).build()
fun put(block: RequestBuilder.() -> Unit) = RequestBuilder(HttpMethod.PUT).apply(block).build()
fun delete(block: RequestBuilder.() -> Unit) = RequestBuilder(HttpMethod.DELETE).apply(block).build()

fun main() {
    val postRequest = post {
        url("https://example.com/api")
        header {
            contentType("application/json")
            authorization("Bearer token")
            custom("X-Trace-Id", "12345")
        }
        body("""{"name": "John", "age": 30}""")
    }

    println(postRequest)

    val getRequest = get {
        url("https://example.com/users")
        header { authorization("Bearer token") }
    }

    println(getRequest)
}