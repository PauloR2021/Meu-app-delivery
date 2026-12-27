package com.paulo.api_delivery.dto.sacola;

import java.math.BigDecimal;

public record ItemSacolaResponse(
        Long id,
        String nome,
        BigDecimal preco,
        int quantidade,
        BigDecimal subtotal,
        String imagemUrl
) {
}
