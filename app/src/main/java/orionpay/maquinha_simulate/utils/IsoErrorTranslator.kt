package orionpay.maquinha_simulate.utils

/**
 * Tradutor de códigos ISO 8583 para mensagens amigáveis (UX/UI).
 */
object IsoErrorTranslator {

    fun translate(code: String?): String {
        if (code == null) return "Erro no processamento da transação"
        
        return when (code) {
            "00" -> "Transação autorizada com sucesso"
            "01" -> "Transação não autorizada. Favor consultar o banco emissor"
            "03" -> "Estabelecimento inválido"
            "04" -> "Cartão com restrição. Favor reter o cartão"
            "05" -> "Transação não autorizada"
            "12" -> "Transação inválida. Verifique os dados"
            "13" -> "Valor inválido"
            "14" -> "Cartão inválido ou inexistente"
            "19" -> "Tente novamente mais tarde"
            "30" -> "Erro de formato. Tente novamente"
            "41" -> "Cartão perdido. Favor reter"
            "43" -> "Cartão roubado. Favor reter"
            "51" -> "Saldo insuficiente. Verifique seu saldo e tente novamente"
            "54" -> "Cartão vencido. Verifique a validade do seu cartão"
            "55" -> "Senha incorreta. Tente novamente"
            "57" -> "Transação não permitida para este cartão"
            "58" -> "Transação não permitida para este terminal"
            "61" -> "Valor excede o limite do cartão"
            "62" -> "Cartão com restrição de uso"
            "65" -> "Excede o limite de tentativas de senha"
            "76" -> "Transação não autorizada (Erro 76)"
            "78" -> "Cartão não desbloqueado. Entre em contato com seu banco"
            "82" -> "Erro no processamento (Timeout)"
            "91" -> "Banco emissor indisponível. Tente novamente em instantes"
            "96" -> "Falha na comunicação com o banco. Tente novamente"
            "N7" -> "Erro no CVV. Verifique os dados do cartão"
            else -> "Transação não autorizada ($code)"
        }
    }
}
