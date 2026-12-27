package com.paulo.api_delivery.controller;

import com.paulo.api_delivery.dto.entrega.AlterarTipoEntregaRequest;
import com.paulo.api_delivery.dto.pedido.FinalizarPedidoRequest;
import com.paulo.api_delivery.dto.pedido.PedidoResponse;
import com.paulo.api_delivery.dto.sacola.ItemAdicionarSacolaRequest;
import com.paulo.api_delivery.dto.sacola.SacolaResponse;
import com.paulo.api_delivery.service.PedidoService;
import com.paulo.api_delivery.service.SacolaService;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sacola")
public class SacolaController {

    private final SacolaService sacolaService;
    private final PedidoService pedidoService;

    public SacolaController(
            SacolaService sacolaService,
            PedidoService pedidoService
    ) {
        this.sacolaService = sacolaService;
        this.pedidoService = pedidoService;
    }

    // Consultar sacola
    @GetMapping("/{sacolaId}")
    public SacolaResponse consultarSacola(
            @PathVariable UUID sacolaId
    ) {

        return sacolaService.consultarSacola(sacolaId);
    }

    // Adicionar um ou vários lanches
    @PostMapping("/{sacolaId}/adicionar")
    public SacolaResponse adicionarLanche(
            @PathVariable UUID sacolaId,
            @RequestBody List<ItemAdicionarSacolaRequest> request
    ) {

        return sacolaService.adicionarVariosLanchesSacola(
                sacolaId,
                request
        );
    }

    // Diminuir quantidade de um lanche
    @PatchMapping("/{sacolaId}/diminuir/{lancheId}")
    public SacolaResponse diminuirLanche(
            @PathVariable UUID sacolaId,
            @PathVariable Long lancheId
    ) {

        return sacolaService.diminuirLancheSacola(
                sacolaId,
                lancheId
        );
    }

    // Alterar modalidade de entrega
    @PatchMapping("/{sacolaId}/tipo-entrega")
    public SacolaResponse alterarTipoEntrega(
            @PathVariable UUID sacolaId,
            @Valid @RequestBody AlterarTipoEntregaRequest request
    ) {

        return sacolaService.alterarTipoEntrega(
                sacolaId,
                request.tipoEntrega()
        );
    }

    // Finalizar e registrar pedido
    @PostMapping("/{sacolaId}/finalizar")
    public PedidoResponse finalizarPedido(
            @PathVariable UUID sacolaId,
            @RequestBody FinalizarPedidoRequest request
    ) {

        var pedido = pedidoService.finalizarPedido(
                sacolaId,
                request
        );

        sacolaService.limparSacola(sacolaId);

        return pedido;
    }
}