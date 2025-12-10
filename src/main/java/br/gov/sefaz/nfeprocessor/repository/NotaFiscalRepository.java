package br.gov.sefaz.nfeprocessor.repository;

import br.gov.sefaz.nfeprocessor.model.NotaFiscal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface NotaFiscalRepository extends JpaRepository<NotaFiscal, Long> {

    boolean existsByChaveAcesso(String chaveAcesso);

    // Adicione @Transactional(readOnly = true) para garantir uma nova transação de leitura
    // Mas o segredo para query nativa atualizar na hora é muitas vezes limpar o contexto no Service
    // OU usar esta query JPQL (não nativa) que o Hibernate entende melhor:

    @Query("SELECT new map(n.status as STATUS, COUNT(n) as QTD, SUM(n.valorTotal) as TOTAL) " +
            "FROM NotaFiscal n GROUP BY n.status")
    List<Map<String, Object>> gerarRelatorioConsolidado();
}