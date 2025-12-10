package br.gov.sefaz.nfeprocessor.service;

import br.gov.sefaz.nfeprocessor.model.NotaFiscal;
import br.gov.sefaz.nfeprocessor.repository.NotaFiscalRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotaFiscalService {

    // --- VARIÁVEIS DE CONTROLE DE ESTADO (Voláteis para Thread-Safety) ---
    private volatile int totalItens = 0;
    private volatile int itensProcessados = 0;
    private volatile boolean estaProcessando = false;

    @PersistenceContext
    private EntityManager entityManager;

    private final NotaFiscalRepository repository;

    public NotaFiscalService(NotaFiscalRepository repository) {
        this.repository = repository;
    }

    // --- MÉTODOS DE NEGÓCIO ---

    public NotaFiscal receberNota(NotaFiscal nota) {
        if (repository.existsByChaveAcesso(nota.getChaveAcesso())) {
            throw new IllegalArgumentException("Duplicidade detectada.");
        }
        nota.setDataEmissao(LocalDateTime.now());
        nota.setStatus("PENDENTE");
        return repository.save(nota);
    }

    // --- LÓGICA DO BATCH (ASSÍNCRONA) ---
    // Retorno deve ser VOID para @Async funcionar sem erros 500
    @Async
    public void processarLoteMassivo() {
        this.estaProcessando = true;
        this.itensProcessados = 0;

        // 1. Define o escopo total
        List<NotaFiscal> todasAsNotas = repository.findAll();
        this.totalItens = (int) todasAsNotas.stream()
                .filter(n -> "PENDENTE".equals(n.getStatus()))
                .count();

        System.out.println(">>> Iniciando processamento Async de " + totalItens + " notas...");

        while (true) {
            // 2. Busca lote de 50
            // Nota: Em produção, substitua findAll() + stream por repository.findByStatus("PENDENTE", PageRequest...)
            List<NotaFiscal> loteAtual = repository.findAll();

            List<NotaFiscal> pendentes = loteAtual.stream()
                    .filter(n -> "PENDENTE".equals(n.getStatus()))
                    .limit(50)
                    .toList();

            if (pendentes.isEmpty()) {
                break;
            }

            // 3. Processamento
            for (NotaFiscal nf : pendentes) {
                nf.setStatus("PROCESSADO");
                if (Math.random() > 0.95) {
                    nf.setStatus("MALHA_FINA");
                }
            }

            // 4. Persistência e Limpeza de Memória
            repository.saveAll(pendentes);
            repository.flush(); // Força envio ao banco
            entityManager.clear(); // Limpa cache da sessão para evitar lentidão e dados estaleiros

            // Atualiza contadores
            this.itensProcessados += pendentes.size();
            System.out.println(">>> Lote processado: " + itensProcessados + "/" + totalItens);

            // 5. Pausa visual
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        this.estaProcessando = false;
        System.out.println(">>> Processamento Finalizado.");
    }

    // --- MÉTODOS DE LEITURA (POLLING) ---

    public Map<String, Object> getProgresso() {
        Map<String, Object> status = new HashMap<>();
        status.put("processando", this.estaProcessando);
        status.put("total", this.totalItens);
        status.put("processados", this.itensProcessados);

        double porcentagem = (totalItens == 0) ? 100 : ((double) itensProcessados / totalItens) * 100;
        status.put("porcentagem", (int) porcentagem);

        return status;
    }

    public List<Map<String, Object>> getRelatorio() {
        return repository.gerarRelatorioConsolidado();
    }

    public List<NotaFiscal> listarTodas() {
        return repository.findAll();
    }
}