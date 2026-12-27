package com.paulo.api_delivery.dto.agente;

import java.math.BigDecimal;

public record LancheIAResponse(
        String nome,
        BigDecimal preco
) {
}
