package com.paulo.api_delivery.dto.sacola;

import com.paulo.api_delivery.enums.EnumTipoEntrega;

import java.math.BigDecimal;
import java.util.List;

public record SacolaResponse(
        List<ItemSacolaResponse> itens,
        int quantidadeTotal,
        BigDecimal subtotal,
        BigDecimal taxaEntrega,
        BigDecimal valorTotal,
        EnumTipoEntrega tipoEntrega

) {
}
