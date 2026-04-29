package com.letmein.infrastructure

import com.letmein.domain.visitor.port.VisitorMindPort
import com.letmein.domain.visitor.vo.DepartureResult
import com.letmein.domain.visitor.vo.VisitorContext
import com.letmein.domain.visitor.vo.VisitorReaction
import java.net.HttpURLConnection
import java.net.URI

class OllamaVisitorMind(
    private val baseUrl: String,
    private val model: String,
) : VisitorMindPort {

    override fun respond(context: VisitorContext): VisitorReaction {
        val messages = listOf(
            """{"role":"system","content":${escapeJson(context.toResponsePrompt())}}""",
            """{"role":"user","content":${escapeJson(context.playerMessage)}}""",
        )

        val json = callOllama(messages)
        return parseReaction(json)
    }

    override fun generateDepartureAction(context: VisitorContext): DepartureResult {
        val json = callOllama(listOf(
            """{"role":"user","content":${escapeJson(context.toDeparturePrompt())}}""",
        ))
        return parseDeparture(json)
    }

    private fun callOllama(messages: List<String>): String {
        val messagesJson = messages.joinToString(",")
        val requestBody = """
            {
                "model": "$model",
                "messages": [$messagesJson],
                "stream": false,
                "format": "json"
            }
        """.trimIndent()

        val conn = URI("$baseUrl/api/chat").toURL().openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true
        conn.outputStream.use { it.write(requestBody.toByteArray()) }

        val response = conn.inputStream.bufferedReader().readText()
        val contentMatch = Regex(""""content"\s*:\s*"((?:[^"\\]|\\.)*)"""").find(response)
        return contentMatch?.groupValues?.get(1)
            ?.replace("\\n", "\n")
            ?.replace("\\\"", "\"")
            ?.replace("\\\\", "\\")
            ?: "{}"
    }

    private fun parseReaction(json: String): VisitorReaction {
        val message = extractString(json, "message")?.sanitize() ?: "..."
        val appearance = extractString(json, "appearance")?.sanitize() ?: "표정을 읽기 어렵다"
        val patienceDelta = extractInt(json, "patienceDelta") ?: -1
        val alertnessDelta = extractInt(json, "alertnessDelta") ?: 0
        val desperationDelta = extractInt(json, "desperationDelta") ?: 0
        return VisitorReaction(message, appearance, patienceDelta, alertnessDelta, desperationDelta)
    }

    private fun parseDeparture(json: String): DepartureResult {
        val description = extractString(json, "description")?.sanitize() ?: "방문자가 떠났다."
        val consequence = extractString(json, "consequence")?.sanitize() ?: "무슨 일이 일어났는지 알 수 없다."
        return DepartureResult(description, consequence)
    }

    private fun String.sanitize(): String {
        // 중국어 문자 범위 제거 (CJK Unified Ideographs 중 한국어 한자 제외하고 중국어 간체/번체)
        val noChinese = this.replace(Regex("[\u4e00-\u9fff]+"), "").trim()
        // 이모지 제거
        val noEmoji = noChinese.replace(Regex("[\\p{So}\\p{Cn}]"), "").trim()
        return noEmoji.ifEmpty { "..." }
    }

    private fun extractString(json: String, key: String): String? =
        Regex(""""$key"\s*:\s*"((?:[^"\\]|\\.)*)"""").find(json)?.groupValues?.get(1)

    private fun extractInt(json: String, key: String): Int? =
        Regex(""""$key"\s*:\s*(-?\d+)""").find(json)?.groupValues?.get(1)?.toIntOrNull()

    private fun escapeJson(s: String): String =
        "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
}
