package com.paulo.api_delivery.dto.calculo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RequestCalculoLanches(
        @NotEmpty(message = "Informe pelo menos um lanche")
        @Size(max = 50)
        List<@NotNull @Valid RequestItemCalculo> itens
) {
}
