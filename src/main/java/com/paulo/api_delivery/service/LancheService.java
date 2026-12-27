package com.paulo.api_delivery.service;

import com.paulo.api_delivery.dto.calculo.RequestCalculoLanches;
import com.paulo.api_delivery.dto.calculo.ResponseCalculoLanches;
import com.paulo.api_delivery.dto.calculo.ResponseItemCalculo;
import com.paulo.api_delivery.dto.system.*;
import com.paulo.api_delivery.entity.LancheEntity;
import com.paulo.api_delivery.repository.LancheRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class LancheService {

    private final LancheRepository lancheRepository;

    public LancheService(LancheRepository lancheRepository){
        this.lancheRepository = lancheRepository;
    }

    public ResponseLanche cadastrarLanche(RequestLanche request){
        LancheEntity lanche = new LancheEntity();

        if(lancheRepository.existsByNome(request.nome())){
            throw new RuntimeException("Lanhce já cadastrado com o mesmo nome");
        }

        lanche.setNome(request.nome());
        lanche.setDescricao(request.descricao());
        lanche.setPreco(request.preco());
        lanche.setDisponivel(Boolean.TRUE);

        LancheEntity salvarLanche = lancheRepository.save(lanche);

        return toResponse(lanche);

    }

    public ResponseLanche anexarFotoLanche(Long id,RequestAnexarFotoLanche foto){
        LancheEntity lanche = lancheRepository.findById(id)
                .orElseThrow( () -> new RuntimeException("Lanche não cadastrado: "+id));

        lanche.setImagemUrl(foto.imagemUrl());
        LancheEntity salvo = lancheRepository.save(lanche);


        return toResponse(salvo);
    }

    public List<ResponseLanche> listarLanchesDisponiveis(){
        return lancheRepository.findByDisponivelTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ResponseLanche buscarLancheId(Long id){
        LancheEntity lanche = lancheRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lanche não cadastrado: "+id));

        return toResponse(lanche);
    }

    public ResponseLanche atualizarLanche(Long id, RequestAtualizarLanche request){
        LancheEntity lanche = lancheRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lanche não cadastrado: "+id));

        if (request.nome() != null && !request.nome().isBlank()) {
            lanche.setNome(request.nome().strip());
        }

        if(request.descricao() != null && !request.descricao().isBlank()){
            lanche.setDescricao(request.descricao().strip());
        }

        if(request.preco() != null) {
            lanche.setPreco(request.preco());
        }

        if(request.disponivel() != null){
            lanche.setDisponivel(request.disponivel());
        }

        LancheEntity salvo = lancheRepository.save(lanche);

        return toResponse(salvo);
    }

    //####################################### REQUISIÇÃO QUE A IA REALIZA AS BUSCAS #####################################//
    public List<ResponseLanche> buscarLanchePorPreco(BigDecimal preco){
        return lancheRepository.findByDisponivelTrueAndPrecoLessThanEqual(preco)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ResponseLanche> buscarLanchesPorNome(String nome){
        return lancheRepository.findByDisponivelTrueAndNomeContainingIgnoreCase(nome)
                .stream()
                .map(this::toResponse)
                .toList();

    }

    public Optional<ResponseLanche> buscarLancheMaisBarato(){
        return lancheRepository.findFirstByDisponivelTrueOrderByPrecoAscIdAsc()
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ResponseCalculoLanches calcularTotalLanches(
            RequestCalculoLanches request
    ) {

        List<ResponseItemCalculo> itensCalculados =
                new ArrayList<>();

        List<String> produtosNaoEncontrados =
                new ArrayList<>();

        BigDecimal valorTotal = BigDecimal.ZERO;

        int quantidadeTotal = 0;

        // Validação da requisição
        if (request == null
                || request.itens() == null
                || request.itens().isEmpty()
                || request.itens().size() > 50) {

            return new ResponseCalculoLanches(
                    false,
                    List.of(),
                    List.of(),
                    0,
                    null,
                    "Informe entre 1 e 50 itens."
            );
        }

        // Percorrer os produtos solicitados
        for (var item : request.itens()) {

            // Validar os dados do produto
            if (item == null
                    || item.nome() == null
                    || item.nome().isBlank()
                    || item.quantidade() == null
                    || item.quantidade() <= 0
                    || item.quantidade() > 100) {

                return new ResponseCalculoLanches(
                        false,
                        List.of(),
                        List.of(),
                        0,
                        null,
                        "Nome ou quantidade inválida."
                );
            }

            // Buscar o produto no banco de dados
            var resultado = lancheRepository
                    .findByNomeContainingIgnoreCaseAndDisponivelTrue(
                            item.nome().trim()
                    );

            // Verificar se o produto existe
            if (resultado.isEmpty()) {

                produtosNaoEncontrados.add(item.nome());

                continue;
            }

            var lanche = resultado.get();

            // Calcular o subtotal
            BigDecimal subtotal = lanche.getPreco()
                    .multiply(
                            BigDecimal.valueOf(item.quantidade())
                    );

            // Somar o subtotal ao valor total
            valorTotal = valorTotal.add(subtotal);

            // Somar as quantidades
            quantidadeTotal += item.quantidade();

            // Adicionar produto ao resultado
            itensCalculados.add(
                    new ResponseItemCalculo(
                            lanche.getId(),
                            lanche.getNome(),
                            item.quantidade(),
                            lanche.getPreco(),
                            subtotal
                    )
            );
        }

        // Verificar se todos os produtos foram encontrados
        if (!produtosNaoEncontrados.isEmpty()) {

            return new ResponseCalculoLanches(
                    false,
                    itensCalculados,
                    produtosNaoEncontrados,
                    quantidadeTotal,
                    null,
                    "Existem produtos indisponíveis ou não encontrados."
            );
        }

        // Retornar o cálculo completo
        return new ResponseCalculoLanches(
                true,
                itensCalculados,
                List.of(),
                quantidadeTotal,
                valorTotal,
                "Cálculo realizado com sucesso."
        );
    }


    private ResponseLanche toResponse(LancheEntity lanche){
        return new ResponseLanche(
            lanche.getId(),
            lanche.getNome(),
            lanche.getDescricao(),
            lanche.getPreco(),
            lanche.getImagemUrl(),
            lanche.getDisponivel()
        );
    }


}
