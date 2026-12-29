package com.example.tradernetstocks.core.stocks.data.socket

import com.example.tradernetstocks.core.stocks.data.StockApi
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonParseException
import com.google.gson.JsonParser
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class StocksSocketMessageParserTest {

    private val gson = mockk<Gson>()
    private val sber = mockk<StockApi>()

    private val parser = StocksSocketMessageParser(gson)

    @Before
    fun setUp() {
        every { sber.ticker } returns "SBER"
        every { gson.fromJson(json("""{"c":"SBER"}"""), StockApi::class.java) } returns sber
    }

    @Test
    fun `Subscription has event and tickers`() {
        every { gson.toJson(listOf("quotes", listOf("SBER", "GAZP"))) } returns "subscription"

        assertEquals("subscription", parser.createSubscription(listOf("SBER", "GAZP")))
    }

    @Test
    fun `Parses message with timestamp`() {
        assertEquals(listOf(sber), parser.parse("""["q",{"c":"SBER"},"wstm=2026-12-26"]"""))
    }

    @Test
    fun `Stock without ticker is skipped`() {
        every { sber.ticker } returns null
        assertTrue(parser.parse("""["q",{"c":"SBER"}]""").isEmpty())

        every { sber.ticker } returns " "
        assertTrue(parser.parse("""["q",{"c":"SBER"}]""").isEmpty())
    }

    @Test
    fun `Message with invalid stock is ignored`() {
        every { gson.fromJson(json("""{"c":"SBER"}"""), StockApi::class.java) } throws JsonParseException("")

        assertTrue(parser.parse("""["q",{"c":"SBER"}]""").isEmpty())
    }

    @Test
    fun `Other messages are ignored`() {
        listOf(
            """["userData",{"c":"SBER"}]""",
            """[1,{"c":"SBER"}]""",
            """{"c":"SBER"}""",
            """["q",42]""",
            """["q"]""",
            "[]",
            "[",
            "not json",
            "",
        ).forEach { message ->
            assertTrue(message, parser.parse(message).isEmpty())
        }
    }

    private fun json(value: String): JsonElement = JsonParser.parseString(value)
}
