package com.paulo.api_delivery.dto.agente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RequestAgente(
        @NotBlank(message = "A mensagem é obrigatória")
        @Size(max = 2000, message = "Mensagem muito longa")
        String mensagem,

        @NotNull
        UUID sacolaId
) {
}
