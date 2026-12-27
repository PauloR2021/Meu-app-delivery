package com.paulo.api_delivery.dto.calculo;

import java.math.BigDecimal;

public record ResponseItemCalculo(
        Long id,
        String nome,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal
) {
}
