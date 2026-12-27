package com.paulo.api_delivery.service;

import com.paulo.api_delivery.dto.sacola.ItemAdicionarSacolaRequest;
import com.paulo.api_delivery.dto.sacola.ItemSacolaResponse;
import com.paulo.api_delivery.dto.sacola.SacolaResponse;
import com.paulo.api_delivery.enums.EnumTipoEntrega;
import com.paulo.api_delivery.repository.LancheRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SacolaService {

    private final LancheRepository lancheRepository;

    private static final BigDecimal TAXA_ENTREGA = new BigDecimal("6.00");
    private final Map<UUID, EnumTipoEntrega> tiposEntrega =
            new ConcurrentHashMap<>();

    private final Map<UUID, Map<Long, Integer>> sacolas =
            new ConcurrentHashMap<>();

    public SacolaService(LancheRepository lancheRepository){
        this.lancheRepository = lancheRepository;
    }

    //Adicionar Lanche na sacola
    public synchronized SacolaResponse adicionarVariosLanchesSacola(
            UUID sacolaId,
            List<ItemAdicionarSacolaRequest> itens
    ) {

        if (sacolaId == null) {
            throw new IllegalArgumentException(
                    "ID da sacola não informado."
            );
        }

        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException(
                    "Nenhum produto foi informado."
            );
        }

        Map<Long, Integer> itensValidados = new HashMap<>();

        // PRIMEIRA ETAPA: VALIDAR TODOS OS PRODUTOS

        for (var item : itens) {

            if (item == null) {
                throw new IllegalArgumentException(
                        "Item inválido."
                );
            }

            if (item.nome() == null || item.nome().isBlank()) {
                throw new IllegalArgumentException(
                        "Nome do lanche não informado."
                );
            }

            if (item.quantidade() == null || item.quantidade() <= 0) {
                throw new IllegalArgumentException(
                        "Quantidade inválida para: " + item.nome()
                );
            }

            var lanches = lancheRepository
                    .findByDisponivelTrueAndNomeContainingIgnoreCase(
                            item.nome().trim()
                    );

            if (lanches.isEmpty()) {
                throw new IllegalArgumentException(
                        "Lanche não encontrado: " + item.nome()
                );
            }

            if (lanches.size() > 1) {
                throw new IllegalArgumentException(
                        "Mais de um lanche encontrado: " + item.nome()
                );
            }

            var lanche = lanches.getFirst();

            itensValidados.merge(
                    lanche.getId(),
                    item.quantidade(),
                    Math::addExact
            );
        }

        // SEGUNDA ETAPA: PREPARAR A SACOLA ATUALIZADA

        Map<Long, Integer> sacolaAtualizada = new HashMap<>(
                sacolas.getOrDefault(sacolaId, Map.of())
        );

        itensValidados.forEach((lancheId, quantidade) ->
                sacolaAtualizada.merge(
                        lancheId,
                        quantidade,
                        Math::addExact
                )
        );

        // TERCEIRA ETAPA: ATUALIZAR A SACOLA

        sacolas.put(sacolaId, sacolaAtualizada);

        // QUARTA ETAPA: RETORNAR A SACOLA ATUALIZADA

        return consultarSacola(sacolaId);
    }

    // Consultar sacola
    public synchronized SacolaResponse consultarSacola(
            UUID sacolaId
    ) {

        var sacola = sacolas.getOrDefault(
                sacolaId,
                Collections.emptyMap()
        );

        List<ItemSacolaResponse> itens = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;

        int quantidadeTotal = 0;

        for (var item : sacola.entrySet()) {

            var lanche = lancheRepository.findById(item.getKey())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Lanche não encontrado."
                            )
                    );

            int quantidade = item.getValue();

            // Calcula o subtotal individual do lanche
            BigDecimal subtotalItem = lanche.getPreco()
                    .multiply(BigDecimal.valueOf(quantidade));

            // Acumula a quantidade dos produtos
            quantidadeTotal += quantidade;

            // Acumula o subtotal de todos os produtos
            subtotal = subtotal.add(subtotalItem);

            // Adiciona o lanche na lista de retorno
            itens.add(new ItemSacolaResponse(
                    lanche.getId(),
                    lanche.getNome(),
                    lanche.getPreco(),
                    quantidade,
                    subtotalItem,
                    lanche.getImagemUrl()
            ));
        }

        // Identifica a modalidade de entrega
        EnumTipoEntrega tipoEntrega =
                tiposEntrega.getOrDefault(
                        sacolaId,
                        EnumTipoEntrega.RETIRADA
                );

        // Calcula a taxa de entrega apenas uma vez
        BigDecimal taxaEntrega = itens.isEmpty()
                ? BigDecimal.ZERO
                : calcularTaxaEntrega(tipoEntrega);

        // Calcula o valor final do pedido
        BigDecimal valorTotal = subtotal.add(taxaEntrega);

        return new SacolaResponse(
                itens,
                quantidadeTotal,
                subtotal,
                taxaEntrega,
                valorTotal,
                tipoEntrega
        );
    }
    public synchronized SacolaResponse diminuirLancheSacola(
            UUID sacolaId,
            Long lancheId
    ) {
        var itens = sacolas.get(sacolaId);

        if (itens == null || !itens.containsKey(lancheId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Lanche não encontrado na sacola."
            );
        }

        int quantidade = itens.get(lancheId);

        if (quantidade <= 1) {
            itens.remove(lancheId);
        } else {
            itens.put(lancheId, quantidade - 1);
        }

        return consultarSacola(sacolaId);
    }

    // Limpar sacola
    public synchronized void limparSacola(UUID sacolaId) {
        sacolas.remove(sacolaId);
        tiposEntrega.remove(sacolaId);
    }


    // Alterar o Tipo de Entrega
    public synchronized SacolaResponse alterarTipoEntrega(
            UUID sacolaId,
            EnumTipoEntrega tipoEntrega
    ) {

        if (tipoEntrega == null) {
            throw new IllegalArgumentException(
                    "Tipo de entrega não informado."
            );
        }

        tiposEntrega.put(sacolaId, tipoEntrega);

        return consultarSacola(sacolaId);
    }

    private BigDecimal calcularTaxaEntrega(
            EnumTipoEntrega tipoEntrega
    ) {

        return tipoEntrega == EnumTipoEntrega.ENTREGA
                ? TAXA_ENTREGA
                : BigDecimal.ZERO;
    }


}
