package br.gov.sefaz.nfeprocessor.model;

import jakarta.persistence.*;
import lombok.Data; // O Lombok cria Getters, Setters e toString sozinho
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data // Anotação do Lombok
@Entity // Diz para o Spring: "Crie uma tabela disso no Oracle"
@Table(name = "TB_NOTA_FISCAL") // Nome da tabela no banco
public class NotaFiscal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment do Oracle
    private Long id;

    @Column(nullable = false, unique = true, length = 44)
    private String chaveAcesso; // A chave de 44 dígitos da NFe

    @Column(nullable = false)
    private String numeroNota;

    private String cnpjEmitente;
    private String cnpjDestinatario;

    @Column(precision = 19, scale = 2) // 19 dígitos, 2 casas decimais
    private BigDecimal valorTotal;

    private LocalDateTime dataEmissao;

    private String status; // PENDENTE, PROCESSADO, ERRO
}