package br.gov.sefaz.nfeprocessor.controller;

import br.gov.sefaz.nfeprocessor.model.NotaFiscal;
import br.gov.sefaz.nfeprocessor.repository.NotaFiscalRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@RestController
@RequestMapping("/api/nfe/seed")
public class DataSeederController {

    private final NotaFiscalRepository repository;

    public DataSeederController(NotaFiscalRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/{quantidade}")
    public ResponseEntity<String> gerarMassa(@PathVariable int quantidade) {
        if (quantidade > 50000) return ResponseEntity.badRequest().body("Máximo 50k por vez para não travar a demo.");

        List<NotaFiscal> lote = new ArrayList<>();
        Random random = new Random();
        long inicio = System.currentTimeMillis();

        for (int i = 0; i < quantidade; i++) {
            NotaFiscal nf = new NotaFiscal();
            // Gera chave única usando UUID para ser rápido
            nf.setChaveAcesso(UUID.randomUUID().toString().replace("-", "") + "00");
            nf.setNumeroNota(String.valueOf(1000 + i));
            nf.setCnpjEmitente("12345678000199");
            nf.setCnpjDestinatario("98765432000188");
            // Valor aleatório entre 100 e 20.000
            nf.setValorTotal(BigDecimal.valueOf(100 + (20000 - 100) * random.nextDouble()));
            nf.setDataEmissao(LocalDateTime.now());
            nf.setStatus("PENDENTE");

            lote.add(nf);
        }

        repository.saveAll(lote); // O segredo da performance: Batch Insert do JPA

        long fim = System.currentTimeMillis();
        return ResponseEntity.ok("Geradas " + quantidade + " notas em " + (fim - inicio) + "ms.");
    }
}