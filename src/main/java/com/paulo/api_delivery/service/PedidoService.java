package com.paulo.api_delivery.service;

import com.paulo.api_delivery.dto.pedido.FinalizarPedidoRequest;
import com.paulo.api_delivery.dto.pedido.PedidoResponse;
import com.paulo.api_delivery.enums.EnumTipoEntrega;
import com.paulo.api_delivery.repository.LancheRepository;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Types;
import java.util.UUID;

@Service
public class PedidoService {

    private final SacolaService sacolaService;
    private final LancheRepository lancheRepository;
    private final JdbcClient jdbcClient;

    public PedidoService(
            SacolaService sacolaService,
            LancheRepository lancheRepository,
            JdbcClient jdbcClient
    ) {
        this.sacolaService = sacolaService;
        this.lancheRepository = lancheRepository;
        this.jdbcClient = jdbcClient;
    }

    @Transactional
    public PedidoResponse finalizarPedido(
            UUID sacolaId,
            FinalizarPedidoRequest request
    ) {

        // 1. Verificar se o pedido já foi registrado
        var pedidoExistente = jdbcClient.sql("""
                SELECT
                    id,
                    status,
                    subtotal,
                    taxa_entrega,
                    valor_total,
                    tipo_entrega
                FROM pedido_tb
                WHERE sacola_id = :sacolaId
                """)
                .param("sacolaId", sacolaId)
                .query((rs, rowNum) -> new PedidoResponse(
                        rs.getLong("id"),
                        rs.getString("status"),
                        rs.getBigDecimal("subtotal"),
                        rs.getBigDecimal("taxa_entrega"),
                        rs.getBigDecimal("valor_total"),
                        EnumTipoEntrega.valueOf(
                                rs.getString("tipo_entrega")
                        )
                ))
                .optional();

        if (pedidoExistente.isPresent()) {
            return pedidoExistente.get();
        }

        // 2. Consultar sacola
        var sacola = sacolaService.consultarSacola(sacolaId);

        if (sacola.itens().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sua sacola está vazia."
            );
        }

        // 3. Validar endereço de entrega
        String enderecoEntrega = request.enderecoEntrega();

        if (sacola.tipoEntrega() == EnumTipoEntrega.ENTREGA) {

            if (enderecoEntrega == null ||
                    enderecoEntrega.isBlank()) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Informe o endereço de entrega."
                );
            }

            enderecoEntrega = enderecoEntrega.trim();

        } else {

            // Retirada não necessita de endereço
            enderecoEntrega = null;
        }

        // 4. Validar disponibilidade dos produtos
        for (var item : sacola.itens()) {

            var lanche = lancheRepository.findById(item.id())
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Lanche não encontrado."
                            )
                    );

            if (!Boolean.TRUE.equals(lanche.getDisponivel())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Lanche indisponível: " + item.nome()
                );
            }
        }

        // 5. Registrar pedido
        Long pedidoId = jdbcClient.sql("""
                INSERT INTO pedido_tb (
                    sacola_id,
                    subtotal,
                    taxa_entrega,
                    valor_total,
                    tipo_entrega,
                    endereco_entrega,
                    status
                )
                VALUES (
                    :sacolaId,
                    :subtotal,
                    :taxaEntrega,
                    :valorTotal,
                    :tipoEntrega,
                    :enderecoEntrega,
                    'RECEBIDO'
                )
                RETURNING id
                """)
                .param("sacolaId", sacolaId)
                .param("subtotal", sacola.subtotal())
                .param("taxaEntrega", sacola.taxaEntrega())
                .param("valorTotal", sacola.valorTotal())
                .param("tipoEntrega", sacola.tipoEntrega().name())
                .param("enderecoEntrega", enderecoEntrega, Types.VARCHAR)
                .query(Long.class)
                .single();

        // 6. Registrar os itens do pedido
        for (var item : sacola.itens()) {

            jdbcClient.sql("""
                    INSERT INTO pedido_item_tb (
                        pedido_id,
                        lanche_id,
                        nome_lanche,
                        quantidade,
                        preco_unitario,
                        subtotal
                    )
                    VALUES (
                        :pedidoId,
                        :lancheId,
                        :nome,
                        :quantidade,
                        :preco,
                        :subtotal
                    )
                    """)
                    .param("pedidoId", pedidoId)
                    .param("lancheId", item.id())
                    .param("nome", item.nome())
                    .param("quantidade", item.quantidade())
                    .param("preco", item.preco())
                    .param("subtotal", item.subtotal())
                    .update();
        }

        // 7. Retornar pedido registrado
        return new PedidoResponse(
                pedidoId,
                "RECEBIDO",
                sacola.subtotal(),
                sacola.taxaEntrega(),
                sacola.valorTotal(),
                sacola.tipoEntrega()
        );
    }
}