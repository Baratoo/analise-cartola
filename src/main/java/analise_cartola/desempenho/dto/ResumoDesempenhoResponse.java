package analise_cartola.desempenho.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ResumoDesempenhoResponse(
        Long atletaId,
        Integer temporada,
        int quantidadeJogos,
        BigDecimal mediaGeral,
        int quantidadeJogosCasa,
        BigDecimal mediaCasa,
        int quantidadeJogosFora,
        BigDecimal mediaFora,
        Map<String, ResumoScoutResponse> scouts
) {
}
