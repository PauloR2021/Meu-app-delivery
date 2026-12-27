package com.paulo.api_delivery.dto.pedido;

import com.paulo.api_delivery.enums.EnumTipoEntrega;

import java.math.BigDecimal;

public record PedidoResponse(

        Long id,

        String status,

        BigDecimal subtotal,

        BigDecimal taxaEntrega,

        BigDecimal valorTotal,

        EnumTipoEntrega tipoEntrega
) {
}
