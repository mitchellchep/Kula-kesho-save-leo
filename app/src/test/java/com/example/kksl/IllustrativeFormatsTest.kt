package com.example.kksl

import com.example.kksl.data.domain.MpesaMessageParser
import com.example.kksl.data.domain.MpesaTxType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class IllustrativeFormatsTest {

    @Test
    fun testPaidToFormat() {
        val text = "ABC123XYZ Confirmed. Ksh450.00 paid to NAIVAS SUPERMARKET. on 5/8/26 at 1:23 PM. New M-PESA balance is Ksh3,210.50. Transaction cost, Ksh0.00."
        val parsed = MpesaMessageParser.parse(text)
        assertNotNull(parsed)
        assertEquals("ABC123XYZ", parsed?.txCode)
        assertEquals(MpesaTxType.PAID_TO, parsed?.type)
        assertEquals(450.0, parsed?.amount ?: 0.0, 0.01)
        assertEquals("NAIVAS SUPERMARKET", parsed?.counterparty)
        assertEquals(3210.50, parsed?.balance ?: 0.0, 0.01)
        assertEquals(0.0, parsed?.fee ?: -1.0, 0.01)
    }

    @Test
    fun testSentToFormat() {
        val text = "XYZ987ABC Confirmed. Ksh500.00 sent to JOHN KAMAU 0712345678 on 5/8/26 at 1:23 PM. New M-PESA balance is Ksh2,500.00."
        val parsed = MpesaMessageParser.parse(text)
        assertNotNull(parsed)
        assertEquals("XYZ987ABC", parsed?.txCode)
        assertEquals(MpesaTxType.SENT_TO, parsed?.type)
        assertEquals(500.0, parsed?.amount ?: 0.0, 0.01)
        assertEquals("JOHN KAMAU", parsed?.counterparty)
        assertEquals("0712345678", parsed?.phone)
    }

    @Test
    fun testReceivedFromFormat() {
        val text = "REC123456 Confirmed. You have received Ksh1,000.00 from JANE WANJIRU 0722345678 on 5/8/26 at 1:23 PM."
        val parsed = MpesaMessageParser.parse(text)
        assertNotNull(parsed)
        assertEquals("REC123456", parsed?.txCode)
        assertEquals(MpesaTxType.RECEIVED_FROM, parsed?.type)
        assertEquals(1000.0, parsed?.amount ?: 0.0, 0.01)
        assertEquals("JANE WANJIRU", parsed?.counterparty)
        assertEquals("0722345678", parsed?.phone)
    }

    @Test
    fun testWithdrawnFormat() {
        val text = "WTH654321 Confirmed. Ksh2,000.00 withdrawn from 123456 - AGENT NAME on 5/8/26 at 1:23 PM."
        val parsed = MpesaMessageParser.parse(text)
        assertNotNull(parsed)
        assertEquals("WTH654321", parsed?.txCode)
        assertEquals(MpesaTxType.WITHDRAWN, parsed?.type)
        assertEquals(2000.0, parsed?.amount ?: 0.0, 0.01)
        assertEquals("123456 - AGENT NAME", parsed?.counterparty)
    }
}
