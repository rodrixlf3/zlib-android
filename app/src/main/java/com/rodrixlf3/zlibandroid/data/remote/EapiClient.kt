package com.rodrixlf3.zlibandroid.data.remote

import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

const val DEFAULT_DOMAIN = "https://z-lib.gd"
const val DEFAULT_USER_AGENT = "zlib-android/0.1 (Kotlin/OkHttp)"

private const val MAX_RESPONSE_BYTES = 32L * 1024 * 1024
private const val LOGIN_PATH = "/eapi/user/login"
private const val SEARCH_PATH = "/eapi/book/search"

fun normalizeDomain(domain: String): String = domain.trim().trimEnd('/')

fun defaultHttpClient(): OkHttpClient =
    OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

class EapiClient(
    private val http: OkHttpClient = defaultHttpClient(),
) {
    var domain: String = DEFAULT_DOMAIN
    var session: Session? = null

    fun login(domain: String, email: String, password: String): Session {
        this.domain = normalizeDomain(domain)
        val form = FormBody.Builder()
            .add("email", email)
            .add("password", password)
            .build()
        val json = eapiRequest(LOGIN_PATH, form, isLogin = true)
        if (json.optInt("success", 0) != 1) {
            throw LoginFailedException(json.optString("error").ifEmpty { "login was rejected" })
        }
        val user = json.optJSONObject("user")
        val userId = user?.opt("id")?.toString().orEmpty()
        val userKey = user?.optString("remix_userkey").orEmpty()
            .ifEmpty { user?.optString("remix_user_key").orEmpty() }
        if (userId.isEmpty() || userKey.isEmpty()) {
            throw LoginFailedException("EAPI response did not contain remix credentials")
        }
        return Session(userId, userKey).also { session = it }
    }

    fun search(query: String, page: Int, limit: Int): SearchResult {
        val form = FormBody.Builder()
            .add("message", query)
            .add("page", page.toString())
            .add("limit", limit.toString())
            .build()
        val json = eapiRequest(SEARCH_PATH, form, isLogin = false)
        if (json.optInt("success", 0) != 1) {
            throw ApiException(json.optString("error").ifEmpty { "search was rejected" })
        }
        val booksJson = json.optJSONArray("books") ?: JSONArray()
        val books = (0 until booksJson.length()).map { mapBook(booksJson.getJSONObject(it)) }
        val pagination = json.optJSONObject("pagination")
        val current = pagination?.optInt("current", 0) ?: 0
        return SearchResult(
            books = books,
            page = if (current == 0) page else current,
            totalPages = pagination?.optInt("total_pages", 0) ?: 0,
        )
    }

    fun probeDomain(domain: String): DomainProbe {
        val normalized = normalizeDomain(domain)
        val client = http.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder().get().url(normalized).build()
        val start = System.nanoTime()
        return try {
            client.newCall(request).execute().use { response ->
                DomainProbe(
                    domain = normalized,
                    reachable = true,
                    statusCode = response.code,
                    latencyMs = (System.nanoTime() - start) / 1_000_000,
                )
            }
        } catch (e: Exception) {
            DomainProbe(
                domain = normalized,
                reachable = false,
                statusCode = 0,
                latencyMs = (System.nanoTime() - start) / 1_000_000,
                error = e.message ?: e.javaClass.simpleName,
            )
        }
    }

    private fun eapiRequest(path: String, form: FormBody, isLogin: Boolean): JSONObject {
        val builder = Request.Builder()
            .url("$domain$path")
            .post(form)
            .header("Accept", "application/json")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .header("source", "android")
            .header("User-Agent", DEFAULT_USER_AGENT)
        val s = session
        if (s != null) {
            builder.header("remix-userid", s.userId)
            builder.header("remix-userkey", s.userKey)
            builder.header("Cookie", "remix_userid=${s.userId}; remix_userkey=${s.userKey}")
        }
        val response = http.newCall(builder.build()).execute()
        val contentType = response.header("Content-Type").orEmpty()
        val bytes = response.body.byteStream().use { input ->
            val cap = MAX_RESPONSE_BYTES + 1
            val buffer = ByteArray(cap.toInt())
            var total = 0
            while (total < buffer.size) {
                val read = input.read(buffer, total, buffer.size - total)
                if (read == -1) break
                total += read
            }
            if (total > MAX_RESPONSE_BYTES) {
                throw ApiException("EAPI response too large from ${response.request.url.host}")
            }
            buffer.copyOf(total)
        }
        response.close()
        if (contentType.contains("text/html", ignoreCase = true)) {
            throw BotProtectionException(response.code)
        }
        val text = bytes.toString(Charsets.UTF_8)
        val json = try {
            JSONObject(text)
        } catch (e: Exception) {
            if (!response.isSuccessful) throw HttpException(response.code)
            throw ApiException("invalid EAPI response")
        }
        if (!response.isSuccessful && !json.has("success")) {
            throw HttpException(response.code)
        }
        if (!isLogin && session != null && json.optInt("success", 1) == 0) {
            when (json.optString("error").trim().lowercase()) {
                "invalid credentials", "please login" -> throw SessionExpiredException()
            }
        }
        return json
    }

    private fun mapBook(item: JSONObject): Book {
        val id = item.opt("id")?.toString().orEmpty()
        val hash = item.optString("hash")
        val author = item.optString("author")
        val size = item.optString("filesizeString").ifEmpty { item.opt("filesize")?.toString().orEmpty() }
        val downloadUrl = if (id.isNotEmpty() && hash.isNotEmpty()) {
            "$domain/eapi/book/$id/$hash/file"
        } else {
            item.optString("dl")
        }
        return Book(
            id = id,
            hash = hash,
            name = item.optString("title"),
            authors = if (author.isEmpty()) emptyList() else listOf(author),
            publisher = item.optString("publisher"),
            year = item.opt("year")?.toString().orEmpty(),
            language = item.optString("language"),
            extension = item.optString("extension"),
            size = size,
            cover = item.optString("cover"),
            isbn = item.optString("identifier").ifEmpty { item.optString("isbn") },
            description = item.optString("description"),
            downloadUrl = downloadUrl,
        )
    }
}
