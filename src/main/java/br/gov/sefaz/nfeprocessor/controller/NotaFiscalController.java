package br.gov.sefaz.nfeprocessor.controller;

import br.gov.sefaz.nfeprocessor.model.NotaFiscal;
import br.gov.sefaz.nfeprocessor.service.NotaFiscalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/nfe")
public class NotaFiscalController {

    private final NotaFiscalService service;

    public NotaFiscalController(NotaFiscalService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<NotaFiscal>> listar() {
        return ResponseEntity.ok(service.listarTodas());
    }

    @PostMapping
    public ResponseEntity<?> criar(@RequestBody NotaFiscal nota) {
        return ResponseEntity.ok(service.receberNota(nota));
    }

    // --- ENDPOINTS DE BATCH ---

    @PostMapping("/processar-batch")
    public ResponseEntity<String> processarBatch() {
        // Dispara o método Async (void)
        service.processarLoteMassivo();

        // Retorna imediatamente para liberar o navegador
        return ResponseEntity.accepted().body("Processamento iniciado em background.");
    }

    @GetMapping("/progresso")
    public ResponseEntity<Map<String, Object>> getProgresso() {
        return ResponseEntity.ok(service.getProgresso());
    }

    @GetMapping("/dashboard")
    public ResponseEntity<List<Map<String, Object>>> dashboard() {
        return ResponseEntity.ok(service.getRelatorio());
    }
}