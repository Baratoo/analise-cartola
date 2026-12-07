package analise_cartola.desempenho.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ResumoPosicaoAdversarioResponse(
        Integer posicaoId,
        int quantidadePartidas,
        int quantidadeParticipacoes,
        int quantidadeParticipacoesComPontos,
        BigDecimal mediaPontosPorParticipacao,
        int quantidadePartidasComPontosCompletos,
        BigDecimal mediaPontosPorPartida,
        Map<String, ResumoScoutAdversarioResponse> scouts
) {
}
