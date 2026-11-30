package analise_cartola.desempenho.dto;

import analise_cartola.desempenho.ImpactoScout;

import java.math.BigDecimal;

public record ResumoScoutResponse(
        long total,
        BigDecimal mediaPorJogo,
        int quantidadeJogosComOcorrencia,
        int quantidadeJogosConsiderados,
        ImpactoScout impacto
        ) {
}
