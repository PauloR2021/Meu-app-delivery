package com.paulo.api_delivery.tools;

import com.paulo.api_delivery.dto.agente.LancheIAResponse;
import com.paulo.api_delivery.dto.agente.ResponseConsultaLanche;
import com.paulo.api_delivery.dto.calculo.RequestCalculoLanches;
import com.paulo.api_delivery.dto.calculo.RequestItemCalculo;
import com.paulo.api_delivery.dto.calculo.ResponseCalculoLanches;
import com.paulo.api_delivery.dto.sacola.ItemAdicionarSacolaRequest;
import com.paulo.api_delivery.dto.sacola.SacolaResponse;
import com.paulo.api_delivery.dto.system.ResponseLanche;
import com.paulo.api_delivery.repository.LancheRepository;
import com.paulo.api_delivery.service.LancheService;
import com.paulo.api_delivery.service.SacolaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j //Notação Para verificar se o método está sendo executado
@Component
public class LancheTools {

    private final LancheService lancheService;
    private final SacolaService sacolaService;
    private final LancheRepository lancheRepository;

    public LancheTools(LancheService lancheService, SacolaService sacolaService, LancheRepository lancheRepository){

        this.lancheService = lancheService;
        this.sacolaService = sacolaService;
        this.lancheRepository = lancheRepository;
    }

    @Tool(description = """
           Lista os nomes e preços de todos os
           lanches disponíveis no cardápio.
            """)
    public List<LancheIAResponse> listarLanchesDisponiveis(){
        //Faznedo a Analise de desempenho da IA e do Retorno do Banco

        long inicio = System.nanoTime();

        log.info("IA executou a ferramenta listarLanchesDisponiveis"); //Log para saber se a IA está a ser executada

        List<LancheIAResponse> lanches = lancheRepository
                .findByDisponivelTrue()
                .stream()
                .map(lanche -> new LancheIAResponse(
                        lanche.getNome(),
                        lanche.getPreco()
                ))
                .toList();

        log.info("Quantidade de lanches encontrados: {}", lanches.size());

        log.info("Tempo de execução da ferramenta: {} ms",
                (System.nanoTime() - inicio) / 1_000_000.0);

        log.debug("Dados retornados: {}", lanches);

        return lanches;
    }

    @Tool(description = """
            Consulta os lanches disponivies com preço menor ou igual ao orçamento do cliente.
            """)
    public ResponseConsultaLanche buscarLanchesPorPreco(
            @ToolParam(description = "Preço máximo em reais")BigDecimal preco
            )
    {
        log.info("IA consultou lanches de até R$ {}", preco);//Log para saber se a IA está a ser executada

        List<ResponseLanche> lanches = lancheService.buscarLanchePorPreco(preco);

        log.info("Quantidade de lanches encontrados: {}", lanches.size());

        log.debug("Dados retornados: {}", lanches);

        return new ResponseConsultaLanche(
                !lanches.isEmpty(),
                lanches.size(),
                lanches.isEmpty()
                        ? "Nenhum lanche disponível no momento."
                        : "Lanches encontrados com sucesso.",
                lanches
        );
    }

    @Tool(description = """
            Pesquisa lanches disponivies pelo nome.
            Retorna preço e descrição do produto.
            """)
    public ResponseConsultaLanche buscarLanchesPorNome(
            @ToolParam(description = "Nome do lanche")String nome
    )
    {
        log.info("IA pesquisa pela lanche: {}",nome);//Log para saber se a IA está a ser executada

        List<ResponseLanche> lanches = lancheService.buscarLanchesPorNome(nome);

        log.info("Quantidade de lanches encontrados: {}", lanches.size());

        log.debug("Dados retornados: {}", lanches);

        return new ResponseConsultaLanche(
                !lanches.isEmpty(),
                lanches.size(),
                lanches.isEmpty()
                        ? "Nenhum lanche disponível no momento."
                        : "Lanches encontrados com sucesso.",
                lanches
        );
    }

    @Tool(description = """
            Retorna o lanche disponível com o menor preço.
            Utilize quando o cliente perguntar pelo lanche
            mais barato, mais econômico ou de menor valor.
            """)
    public ResponseConsultaLanche buscarLancheMaisBarato(){
        long inicio = System.nanoTime();

        var lanches = lancheService
                .buscarLancheMaisBarato()
                .stream()
                .toList();

        log.info("Ferramenta: buscarLancheMaisBarato");

        log.info("Quantidade encontrada: {}", lanches.size());

        log.info("Tempo da ferramenta: {} ms",
                (System.nanoTime() - inicio) / 1_000_000.0);

        log.debug("Resultado: {}", lanches);


        return new ResponseConsultaLanche(
                !lanches.isEmpty(),
                lanches.size(),
                lanches.isEmpty()
                        ? "Nenhum lanche disponível no momento."
                        : "Lanches encontrados com sucesso.",
                lanches
        );
    }

    @Tool(description = """
        Calcula o valor total dos lanches solicitados.

        Utilize quando o cliente perguntar o preço
        de vários produtos juntos ou de várias
        unidades do mesmo produto.

        Informe o nome e a quantidade de cada lanche.

        Quando a quantidade não for informada,
        considere uma unidade.

        Nunca invente produtos ou preços.
        Nunca realize o cálculo por conta própria.

        Utilize o valor total retornado pela ferramenta.

        Caso sucesso seja false, informe o problema
        e não apresente um valor total definitivo.
        """)
    public ResponseCalculoLanches calcularTotalLanches(

            @ToolParam(description = """
                Lista de produtos solicitados.
                Cada produto deve conter nome e quantidade.
                """)
            List<RequestItemCalculo> itens

    ) {

        long inicio = System.nanoTime();

        log.info("Ferramenta: calcularTotalLanches");

        log.info("Itens solicitados: {}", itens);

        var request = new RequestCalculoLanches(itens);

        var resultado = lancheService
                .calcularTotalLanches(request);

        log.info("Sucesso: {}", resultado.sucesso());

        log.info("Valor total: {}", resultado.valorTotal());

        log.info(
                "Tempo de execução da ferramenta: {} ms",
                (System.nanoTime() - inicio) / 1_000_000.0
        );

        log.debug("Resultado: {}", resultado);

        return resultado;
    }


    @Tool(description = """
        Adiciona um ou vários lanches à sacola do cliente.

        Recebe uma lista de produtos contendo nome e quantidade.

        Informe os nomes dos lanches no singular.
        A quantidade deve ser um número inteiro positivo.

        Envie todos os produtos solicitados em uma única chamada.

        Utilize somente quando o cliente solicitar
        explicitamente a inclusão de produtos na sacola.
        """)
    public SacolaResponse adicionarVariosLanchesSacola(

            @ToolParam(
                    description = """
                        Lista de produtos contendo os campos:
                        nome: nome do lanche no singular.
                        quantidade: quantidade inteira positiva.
                        """,
                    required = true
            )
            List<ItemAdicionarSacolaRequest> itens,

            ToolContext toolContext
    ) {

        long inicio = System.nanoTime();

        log.info("Ferramenta adicionarVariosLanchesSacola acionada");
        log.info("Produtos recebidos: {}", itens);

        if (toolContext == null ||
                toolContext.getContext().get("sacolaId") == null) {

            throw new IllegalArgumentException(
                    "Identificador da sacola não informado."
            );
        }

        UUID sacolaId = UUID.fromString(
                toolContext.getContext()
                        .get("sacolaId")
                        .toString()
        );

        log.info("ID da sacola: {}", sacolaId);

        try {

            var resultado = sacolaService
                    .adicionarVariosLanchesSacola(
                            sacolaId,
                            itens
                    );

            log.info("Produtos adicionados com sucesso");
            log.info("Quantidade total: {}", resultado.quantidadeTotal());
            log.info("Valor total: {}", resultado.valorTotal());

            return resultado;

        } catch (Exception e) {

            log.error("Erro ao adicionar produtos à sacola", e);

            throw e;

        } finally {

            double tempo = (System.nanoTime() - inicio)
                    / 1_000_000.0;

            log.info("Tempo de execução da ferramenta: {} ms", tempo);
        }
    }

   @Tool(
           description = """
                   Consulta todos os produtos adicionados à sacola,
                   suas quantidades, subtotais e valor total. """)
    public SacolaResponse consultarSacola(ToolContext toolContext)
   {
       UUID sacolaId = UUID.fromString(
               toolContext.getContext()
                       .get("sacolaId")
                       .toString()
       );

       return sacolaService.consultarSacola(sacolaId);
   }

   @Tool(
           description = """
                   Prepara a finalização do pedido.
                   Retorna os produtos e o valor total da sacola
                   para que o cliente confirme a compra.
                   Esta ferramenta não registra o pedido.
                   """)
    public SacolaResponse finalizarPedido(ToolContext toolContext)
   {
       UUID sacolaId = UUID.fromString(
               toolContext.getContext()
                       .get("sacolaId")
                       .toString()
       );

       var sacola = sacolaService.consultarSacola(sacolaId);

       if(sacola.itens().isEmpty()){
           throw new IllegalArgumentException("Não é possível finalizar uma sacola vazia.");
       }

       return sacola;
   }







}

