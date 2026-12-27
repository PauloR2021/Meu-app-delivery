package com.paulo.api_delivery.dto.calculo;

import java.math.BigDecimal;
import java.util.List;

public record ResponseCalculoLanches(
        boolean sucesso,
        List<ResponseItemCalculo> itens,
        List<String> produtosNaoEncontrados,
        Integer quantidadeTotal,
        BigDecimal valorTotal,
        String mensagem

) {
}
