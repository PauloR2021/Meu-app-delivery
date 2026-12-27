package com.paulo.api_delivery.repository;

import com.paulo.api_delivery.entity.LancheEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface LancheRepository extends JpaRepository<LancheEntity,Long> {

    boolean existsByNome (String nome) ;

    // CRIANDO MÉTODOS PARA A IA FAZER CONSULTA

    // MÉTODO PARA CONSULTAR LANCHES DISPONIVIES
    List<LancheEntity> findByDisponivelTrue();

    // MÉTODO PARA CONSULTAR LANCHES DISPONIVIES ATÉ UM DETERMINADO PREÇO
    List<LancheEntity> findByDisponivelTrueAndPrecoLessThanEqual(BigDecimal preco);

    // MÉTODO PARA PESQUISAR O NOME DO LANCHE IGNORANDO MAIUSCULAS E MINUSCULAS
    List<LancheEntity> findByDisponivelTrueAndNomeContainingIgnoreCase(String nome);

    // MÉTODO PARA BUSCAR O LANCHE MAIS BARATO
    Optional<LancheEntity> findFirstByDisponivelTrueOrderByPrecoAscIdAsc();

    Optional<LancheEntity> findByNomeContainingIgnoreCaseAndDisponivelTrue(String nome);

    List<LancheEntity> nome(String nome);
}
