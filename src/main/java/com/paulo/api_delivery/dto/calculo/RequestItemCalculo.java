package com.paulo.api_delivery.dto.calculo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RequestItemCalculo(
        @NotBlank(message = "O nome é obrigátorio")
        String nome,

        @NotNull(message = "A quantidade é obrigatória")
        @Min(value = 1, message = "Quantidade mínima é 1")
        @Max(value = 100, message = "Quantidade máxima é 100")
        Integer quantidade
) {
}
