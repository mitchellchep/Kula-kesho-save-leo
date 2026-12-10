package com.example.kksl.data.domain

enum class MpesaTxType {
    PAID_TO,
    SENT_TO,
    RECEIVED_FROM,
    WITHDRAWN,
    AIRTIME,
    UNKNOWN
}

data class ParsedMpesa(
    val txCode: String,
    val type: MpesaTxType,
    val amount: Double,
    val fee: Double? = null,
    val counterparty: String,
    val phone: String? = null,
    val balance: Double? = null,
    val timestamp: String? = null
)

interface MpesaImportSource {
    fun importMessages(input: String): List<ParsedMpesa>
}

class PasteMpesaImportSource : MpesaImportSource {
    override fun importMessages(input: String): List<ParsedMpesa> {
        val blocks = input.split(Regex("\n+"))
        return blocks.mapNotNull { MpesaMessageParser.parse(it) }
    }
}

object MpesaMessageParser {

    fun parse(text: String): ParsedMpesa? {
        val trimmed = text.trim()
        if (trimmed.isBlank() || !trimmed.contains("Confirmed", ignoreCase = true)) {
            return null
        }

        try {
            val txCodeMatch = Regex("^([A-Z0-9]{6,14})\\s+Confirmed", RegexOption.IGNORE_CASE).find(trimmed)
            val txCode = txCodeMatch?.groupValues?.get(1)?.uppercase() ?: "UNKNOWN"

            val balanceMatch = Regex("balance\\s+is\\s+(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)", RegexOption.IGNORE_CASE).find(trimmed)
            val balance = balanceMatch?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull()

            val feeMatch = Regex("Transaction\\s+cost,?\\s*(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)", RegexOption.IGNORE_CASE).find(trimmed)
            val fee = feeMatch?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull()

            val timestampMatch = Regex("\\s+on\\s+([0-9/]{6,10}\\s+at\\s+[0-9:]+\\s*(?:AM|PM)?)", RegexOption.IGNORE_CASE).find(trimmed)
            val timestamp = timestampMatch?.groupValues?.get(1)

            // 1. Airtime
            if (trimmed.contains("airtime", ignoreCase = true)) {
                val amtMatch = Regex("(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)\\s+of\\s+airtime", RegexOption.IGNORE_CASE).find(trimmed)
                    ?: Regex("(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)", RegexOption.IGNORE_CASE).find(trimmed)
                val amount = amtMatch?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: return null

                val cptyMatch = Regex("bought\\s+for\\s+(.*?)(?:\\s+on|\\.)", RegexOption.IGNORE_CASE).find(trimmed)
                val counterparty = cptyMatch?.groupValues?.get(1)?.trim() ?: "SAFARICOM AIRTIME"

                return ParsedMpesa(
                    txCode = txCode,
                    type = MpesaTxType.AIRTIME,
                    amount = amount,
                    fee = fee,
                    counterparty = counterparty,
                    phone = null,
                    balance = balance,
                    timestamp = timestamp
                )
            }

            // 2. Received From
            if (trimmed.contains("received", ignoreCase = true)) {
                val match = Regex("received\\s+(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)\\s+from\\s+(.*?)\\s+on\\s+", RegexOption.IGNORE_CASE).find(trimmed)
                if (match != null) {
                    val amount = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
                    val rawCpty = match.groupValues[2].trim()
                    val (cptyName, phone) = extractNameAndPhone(rawCpty)

                    return ParsedMpesa(
                        txCode = txCode,
                        type = MpesaTxType.RECEIVED_FROM,
                        amount = amount,
                        fee = fee,
                        counterparty = cptyName,
                        phone = phone,
                        balance = balance,
                        timestamp = timestamp
                    )
                }
            }

            // 3. Sent To
            if (trimmed.contains("sent to", ignoreCase = true)) {
                val match = Regex("(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)\\s+sent\\s+to\\s+(.*?)\\s+on\\s+", RegexOption.IGNORE_CASE).find(trimmed)
                if (match != null) {
                    val amount = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
                    val rawCpty = match.groupValues[2].trim()
                    val (cptyName, phone) = extractNameAndPhone(rawCpty)

                    return ParsedMpesa(
                        txCode = txCode,
                        type = MpesaTxType.SENT_TO,
                        amount = amount,
                        fee = fee,
                        counterparty = cptyName,
                        phone = phone,
                        balance = balance,
                        timestamp = timestamp
                    )
                }
            }

            // 4. Paid To
            if (trimmed.contains("paid to", ignoreCase = true)) {
                val match = Regex("(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)\\s+paid\\s+to\\s+(.*?)\\s+on\\s+", RegexOption.IGNORE_CASE).find(trimmed)
                    ?: Regex("(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)\\s+paid\\s+to\\s+(.*)", RegexOption.IGNORE_CASE).find(trimmed)
                if (match != null) {
                    val amount = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
                    var rawCpty = match.groupValues[2].trim()
                    if (rawCpty.endsWith(".")) rawCpty = rawCpty.removeSuffix(".")

                    return ParsedMpesa(
                        txCode = txCode,
                        type = MpesaTxType.PAID_TO,
                        amount = amount,
                        fee = fee,
                        counterparty = rawCpty,
                        phone = null,
                        balance = balance,
                        timestamp = timestamp
                    )
                }
            }

            // 5. Withdrawn
            if (trimmed.contains("withdrawn from", ignoreCase = true)) {
                val match = Regex("(?:Ksh|KES)\\s*([0-9,]+(?:\\.[0-9]+)?)\\s+withdrawn\\s+from\\s+(.*?)\\s+on\\s+", RegexOption.IGNORE_CASE).find(trimmed)
                if (match != null) {
                    val amount = match.groupValues[1].replace(",", "").toDoubleOrNull() ?: return null
                    val cpty = match.groupValues[2].trim()

                    return ParsedMpesa(
                        txCode = txCode,
                        type = MpesaTxType.WITHDRAWN,
                        amount = amount,
                        fee = fee,
                        counterparty = cpty,
                        phone = null,
                        balance = balance,
                        timestamp = timestamp
                    )
                }
            }
        } catch (_: Exception) {
            return null
        }

        return null
    }

    private fun extractNameAndPhone(input: String): Pair<String, String?> {
        val phoneMatch = Regex("(0[17]\\d{8}|\\+?254[17]\\d{8})$").find(input.trim())
        return if (phoneMatch != null) {
            val phone = phoneMatch.value
            val name = input.substring(0, phoneMatch.range.first).trim()
            Pair(name.ifBlank { input }, phone)
        } else {
            Pair(input, null)
        }
    }
}
