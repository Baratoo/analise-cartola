package analise_cartola.desempenho.dto;

import java.util.List;

public record ResumoAdversarioResponse(
        Long clubeId,
        Integer temporada,
        Integer rodadaInicial,
        Integer rodadaFinal,
        List<ResumoPosicaoAdversarioResponse> posicoes
) {
}
