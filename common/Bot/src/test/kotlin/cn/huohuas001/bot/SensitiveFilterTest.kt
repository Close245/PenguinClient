package cn.huohuas001.bot

import cn.huohuas001.bot.events.commands.SensitiveFilter
import kotlin.test.Test
import kotlin.test.assertEquals

class SensitiveFilterTest {
    @Test
    fun `local words are always redacted without an audit endpoint`() {
        assertEquals("**测试", SensitiveFilter.filter("坏词测试", words = listOf("坏词")))
    }

    @Test
    fun `empty custom words do not change input`() {
        assertEquals("hello", SensitiveFilter.filter("hello", words = listOf("")))
    }

    @Test
    fun `invalid endpoint fails closed to local redaction`() {
        assertEquals("**测试", SensitiveFilter.filter("坏词测试", baseUrl = "not a URL", apiKey = "secret", words = listOf("坏词")))
    }
}
