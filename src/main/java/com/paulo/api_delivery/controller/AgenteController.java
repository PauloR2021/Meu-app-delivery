package com.paulo.api_delivery.controller;

import com.paulo.api_delivery.dto.agente.RequestAgente;
import com.paulo.api_delivery.dto.agente.ResponseAgente;
import com.paulo.api_delivery.service.AgenteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/agente")
public class AgenteController {

    private final AgenteService agenteService;

    public AgenteController(AgenteService agenteService){
        this.agenteService = agenteService;
    }


    @PostMapping("/chat")
    public ResponseEntity<ResponseAgente> conversar(
            @RequestBody @Valid RequestAgente requestAgente
            )
    {
        return ResponseEntity.ok(
                agenteService.conversar(requestAgente)
        );
    }
    @PostMapping(
            value = "/chat/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> conversarStream(
            @Valid @RequestBody RequestAgente request
    ) {
        return agenteService.conversarStream(request);
    }

}
