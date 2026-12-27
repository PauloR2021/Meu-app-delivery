package com.paulo.api_delivery.dto.sacola;

import org.springframework.ai.tool.annotation.ToolParam;

public record ItemAdicionarSacolaRequest(
        @ToolParam(description = "Nome do lanche no singular")
        String nome,

        @ToolParam(description = "Quantidade inteira positiva")
        Integer quantidade
) {
}
