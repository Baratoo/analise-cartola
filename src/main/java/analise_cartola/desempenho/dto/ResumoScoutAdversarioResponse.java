package analise_cartola.desempenho.dto;

import analise_cartola.desempenho.ImpactoScout;

import java.math.BigDecimal;

public record ResumoScoutAdversarioResponse(
        long total,
        BigDecimal mediaPorParticipacao,
        int quantidadeParticipacoesComOcorrencia,
        int quantidadeParticipacoesConsideradas,
        BigDecimal mediaPorPartida,
        int quantidadePartidasConsideradas,
        ImpactoScout impacto
) {
}
