package com.paulo.api_delivery.dto.system;

import java.math.BigDecimal;

public record RequestLanche (

        String nome,
        String descricao,
        BigDecimal preco,
        Boolean disponivel
){
}
