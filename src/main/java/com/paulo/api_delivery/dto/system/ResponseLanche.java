package com.paulo.api_delivery.dto.system;

import java.math.BigDecimal;

public record ResponseLanche(
        Long id,
        String nome,
        String descricao,
        BigDecimal preco,
        String imagemUrl,
        Boolean disponivel
) {
}
