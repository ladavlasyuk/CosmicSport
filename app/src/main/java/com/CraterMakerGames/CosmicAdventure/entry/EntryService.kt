package com.CraterMakerGames.CosmicAdventure.entry

import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.util.concurrent.TimeUnit

class EntryService(private val context: Context) {

    internal val retryLimits = listOf(15L, 15L, 30L)

    private fun makeClient(timeoutSeconds: Long): OkHttpClient =
        OkHttpClient.Builder()
            .callTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .connectTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .writeTimeout(timeoutSeconds, TimeUnit.SECONDS)
            .cache(null)
            .build()

    internal suspend fun fetchContent(
        serviceAddress: String,
        limits: List<Long> = retryLimits
    ): String? = withContext(Dispatchers.IO) {
        for (limit in limits) {
            val content = runCatching {
                val client = makeClient(limit)
                val query = Request.Builder()
                    .url(serviceAddress)
                    .cacheControl(CacheControl.Builder().noCache().noStore().build())
                    .header("Cache-Control", "no-cache, no-store, must-revalidate")
                    .header("Pragma", "no-cache")
                    .header("Expires", "0")
                    .build()
                client.newCall(query).execute().use { reply ->
                    if (reply.isSuccessful) reply.body?.string() else null
                }
            }.onFailure { error ->
                if (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0) {
                    Log.w("EntryService", "Connection attempt failed: ${error.javaClass.simpleName}; cause=${error.cause?.javaClass?.simpleName}")
                }
            }.getOrNull()
            if (!content.isNullOrBlank()) return@withContext content
        }
        null
    }

    suspend fun readEntryReply(): String? = fetchContent(composeServiceAddress())

    internal fun composeServiceAddress(): String {
        val device = DeviceFacts(context)
        val details = StringBuilder()
            .append("&p=FDGfdGDSGssdgSDGDSG")
            .append("&os=").append(device.osLabel())
            .append("&lng=").append(device.language())
            .append("&loc=").append(device.region())
            .append("&devicemodel=").append(device.deviceModel())
            .append("&bs=").append(device.batteryStatus())
            .append("&bl=").append(device.batteryLevel())
            .append("&nc=").append(device.getNetworkCountry())
            .append("&sm=").append(device.getSimState())
            .append("&dv=").append(if (device.isDeveloperOptionsEnabled()) "1" else "0")
            .toString()
        val token = Base64.encodeToString(details.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        val serviceAddress = ENDPOINT.toHttpUrl().newBuilder()
            .addQueryParameter("token", token)
            .build().toString()
        return serviceAddress
    }

    companion object {
        const val ENDPOINT = "https://gsdfdevyt.top/cosmic-sport/json.php"
        const val POLICY_ADDRESS = "https://gsdfdevyt.top/cosmic-sport/"
    }
}
