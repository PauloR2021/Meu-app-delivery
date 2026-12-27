package com.paulo.api_delivery.dto.sacola;

import java.util.UUID;

public record AdicionarLancheRequest(
        Long lancheId,
        int quantidade
) {
}
