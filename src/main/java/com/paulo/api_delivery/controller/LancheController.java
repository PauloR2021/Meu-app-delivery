package com.paulo.api_delivery.controller;

import com.paulo.api_delivery.dto.calculo.RequestCalculoLanches;
import com.paulo.api_delivery.dto.calculo.ResponseCalculoLanches;
import com.paulo.api_delivery.dto.system.RequestAnexarFotoLanche;
import com.paulo.api_delivery.dto.system.RequestAtualizarLanche;
import com.paulo.api_delivery.dto.system.RequestLanche;
import com.paulo.api_delivery.dto.system.ResponseLanche;
import com.paulo.api_delivery.service.LancheService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class LancheController {

    private final LancheService lancheService;

    public LancheController(LancheService lancheService){
        this.lancheService = lancheService;
    }

    @PostMapping("/lanche")
    public ResponseEntity<ResponseLanche> cadastrarLanche(
            @Valid @RequestBody RequestLanche requestLanche){
        ResponseLanche response = lancheService.cadastrarLanche(requestLanche);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/lanche/{id}/imagem")
    public ResponseEntity<ResponseLanche> anexarFotoLanche(
            @PathVariable("id") Long id,
            @Valid @RequestBody RequestAnexarFotoLanche foto){

        ResponseLanche response = lancheService.anexarFotoLanche(id,foto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/calcular-total")
    public ResponseEntity<ResponseCalculoLanches> calcularTotal(

            @RequestBody @Valid RequestCalculoLanches request

    ) {

        var response = lancheService
                .calcularTotalLanches(request);

        if (!response.sucesso()) {

            return ResponseEntity
                    .unprocessableEntity()
                    .body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/lanches")
    public ResponseEntity<List<ResponseLanche>> listarLanches()
    {
        List<ResponseLanche> response = lancheService.listarLanchesDisponiveis();

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/lanches/{id}")
    public ResponseEntity<ResponseLanche> listarLanchePorId(
            @PathVariable("id") Long id
    )
    {
        ResponseLanche response = lancheService.buscarLancheId(id);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/lanches/{id}")
    public ResponseEntity<ResponseLanche> atualizarLanche(
            @PathVariable("id")Long id,
            @Valid @RequestBody RequestAtualizarLanche request
            )
    {
        ResponseLanche response = lancheService.atualizarLanche(id,request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
