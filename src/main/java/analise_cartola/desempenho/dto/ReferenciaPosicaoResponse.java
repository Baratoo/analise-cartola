package analise_cartola.desempenho.dto;

import java.math.BigDecimal;

public record ReferenciaPosicaoResponse(
        Integer posicaoId,
        Long quantidadeParticipacoesComPontos,
        BigDecimal mediaPontosPorParticipacao
) {
}
