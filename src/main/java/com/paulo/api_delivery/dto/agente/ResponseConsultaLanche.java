package com.paulo.api_delivery.dto.agente;

import com.paulo.api_delivery.dto.system.ResponseLanche;

import java.util.List;

public record ResponseConsultaLanche(
        boolean encontrouProdutos,
        int quantidade,
        String mensagem,
        List<ResponseLanche> produtos
) {
}
