package com.alananasss.kittytune.data.network

import com.alananasss.kittytune.BuildConfig
import com.alananasss.kittytune.core.Brand
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class GithubRelease(
    @SerializedName("tag_name") val tagName: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("html_url") val htmlUrl: String? = null,
    @SerializedName("assets") val assets: List<GithubAsset>? = null,
    @SerializedName("draft") val draft: Boolean = false,
    @SerializedName("prerelease") val prerelease: Boolean = false,
) {
    val versionName: String
        get() = tagName?.takeIf { it.isNotBlank() }
            ?: name?.takeIf { it.isNotBlank() }
            ?: ""

    val releaseUrl: String
        get() = htmlUrl?.takeIf { it.isNotBlank() }
            ?: tagName?.let { "${Brand.UPSTREAM_URL}/releases/tag/$it" }
            ?: Brand.releasesUrl
}

data class GithubAsset(
    @SerializedName("name") val name: String,
    @SerializedName("url") val apiUrl: String,
    @SerializedName("browser_download_url") val browserDownloadUrl: String,
    @SerializedName("content_type") val contentType: String,
    @SerializedName("size") val size: Long
)

interface GithubApiService {
    @GET("repos/{repo}/releases/latest")
    suspend fun getLatestRelease(@Path(value = "repo", encoded = true) repo: String): GithubRelease

    /**
     * Every recent release, newest first. GitHub's "latest" flag stays on the 1.9 JVM bridge, so that 1.8 and
     * older (which only read /latest) go through it before reaching 2.x: the native line must therefore pick
     * its own newest release from this list, or it would never see 2.0.1.
     */
    @GET("repos/{repo}/releases?per_page=30")
    suspend fun getReleases(@Path(value = "repo", encoded = true) repo: String): List<GithubRelease>
}

object GithubClient {
    private const val BASE_URL = "https://api.github.com/"

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Accept", "application/vnd.github.v3+json")
            .build()
        chain.proceed(request)
    }

    // Shares ProxyManager's pool and dispatcher; the auth interceptor is this API's own.
    private val baseOkHttpClient by lazy {
        ProxyManager.getOkHttpClient().newBuilder()
            .addInterceptor(authInterceptor)
            .build()
    }

    private val okHttpClient: OkHttpClient
        get() = ProxyManager.configureOkHttpClient(baseOkHttpClient.newBuilder()).build()

    val api: GithubApiService
        get() = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GithubApiService::class.java)
}