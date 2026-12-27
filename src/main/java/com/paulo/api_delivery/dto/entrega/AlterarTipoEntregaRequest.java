package com.paulo.api_delivery.dto.entrega;

import com.paulo.api_delivery.enums.EnumTipoEntrega;
import jakarta.validation.constraints.NotNull;

public record AlterarTipoEntregaRequest(
        @NotNull(message = "Informe o tipo de entrega.")
        EnumTipoEntrega tipoEntrega
) {
}
