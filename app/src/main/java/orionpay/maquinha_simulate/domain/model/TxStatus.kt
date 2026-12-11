package orionpay.maquinha_simulate.domain.model

/**
 * Status de venda como o merchant-service devolve (nome do enum TransactionStatus: APPROVED, DECLINED...).
 * Antes o app só reconhecia PAID/AUTHORIZED/CONFIRMED/CAPTURED, que o backend não usa: toda venda aprovada
 * aparecia como falha (vermelha) no histórico.
 */
object TxStatus {

    enum class Tone { APPROVED, PENDING, FAILED }

    private val approved = setOf("APPROVED", "SETTLEMENT_SENT", "PAID", "AUTHORIZED", "CONFIRMED", "CAPTURED")
    private val pending = setOf("PENDING", "PENDENTE")

    fun isApproved(status: String): Boolean = status.trim().uppercase() in approved

    fun tone(status: String): Tone = when (status.trim().uppercase()) {
        in approved -> Tone.APPROVED
        in pending -> Tone.PENDING
        else -> Tone.FAILED
    }

    fun label(status: String): String = when (status.trim().uppercase()) {
        "APPROVED", "PAID", "AUTHORIZED", "CONFIRMED", "CAPTURED" -> "Aprovada"
        "SETTLEMENT_SENT" -> "Em liquidação"
        "PENDING", "PENDENTE" -> "Pendente"
        "DECLINED" -> "Recusada"
        "CANCELLED" -> "Cancelada"
        "REVERSED" -> "Estornada"
        "CHARGED_BACK" -> "Contestada"
        else -> status.lowercase().replaceFirstChar { it.titlecase() }
    }
}
