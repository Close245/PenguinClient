package cn.huohuas001.bot.events.commands

import com.alibaba.fastjson.JSON
import java.net.HttpURLConnection
import java.net.URL

/** 本地首检；配置了 OpenAI 兼容地址时执行 AI 二审，失败回退本地替换。 */
object SensitiveFilter {
    private val defaults = listOf("傻逼", "操你", "色情", "反动", "赌博")

    private fun redact(value: String, words: List<String>): String =
        (defaults + words).filter(String::isNotEmpty).distinct().fold(value) { text, word ->
            text.replace(word, "*".repeat(word.length), ignoreCase = true)
        }

    fun filter(value: String, baseUrl: String? = null, apiKey: String? = null, model: String? = null, words: List<String> = emptyList()): String {
        val local = redact(value, words)
        if (local == value || baseUrl.isNullOrBlank() || apiKey.isNullOrBlank()) return local
        // 仅向已显式配置的审核接口发送本地替换后的文本，不泄露已命中的原始敏感词。
        val connection = try {
            URL(baseUrl.trimEnd('/') + "/chat/completions").openConnection() as HttpURLConnection
        } catch (_: Exception) { return local }
        return try {
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.connectTimeout = 5000
            connection.readTimeout = 10000
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            val body = JSON.toJSONString(mapOf(
                "model" to (model ?: "gpt-4o-mini"),
                "messages" to listOf(
                    mapOf("role" to "system", "content" to "你是敏感词二审工具，只输出替换敏感内容后的完整原文。"),
                    mapOf("role" to "user", "content" to local)
                ),
                "temperature" to 0.1
            ))
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val reviewed = JSON.parseObject(response).getJSONArray("choices")
                ?.getJSONObject(0)?.getJSONObject("message")?.getString("content")?.trim()
            // AI 不能恢复本地已遮蔽的敏感词；不可信的生成结果继续经过本地词库。
            reviewed?.takeIf(String::isNotEmpty)?.let { redact(it, words) } ?: local
        } catch (_: Exception) { local }
        finally { connection.disconnect() }
    }
}
