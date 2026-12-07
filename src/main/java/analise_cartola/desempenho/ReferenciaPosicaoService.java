package analise_cartola.desempenho;

import analise_cartola.desempenho.dto.ReferenciaPosicaoResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly=true)
public class ReferenciaPosicaoService {

    private final DesempenhoAtletaRepository  desempenhoAtletaRepository;

    public ReferenciaPosicaoService(DesempenhoAtletaRepository desempenhoAtletaRepository) {
        this.desempenhoAtletaRepository = desempenhoAtletaRepository;
    }

    public List<ReferenciaPosicaoResponse> buscarReferencia(Integer temporada, Integer posicaoId,
                                                            Integer rodadaInicial, Integer rodadaFinal){

        validarParametros(temporada, posicaoId, rodadaInicial, rodadaFinal);

        List<ReferenciaPosicaoProjection> registros = desempenhoAtletaRepository.buscarReferenciaPosicao(temporada, posicaoId, rodadaInicial, rodadaFinal);

        List<ReferenciaPosicaoResponse> referencias = new ArrayList<>();

        for (ReferenciaPosicaoProjection registro : registros) {
            if (registro.getPosicaoId() == null) {
                throw new IllegalStateException("Foi encontrado um desempenho sem posição informada.");
            }

            long quantidade = registro.getQuantidadeParticipacoesComPontos();

            BigDecimal media = registro.getTotalPontos().divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);

            referencias.add(new ReferenciaPosicaoResponse(registro.getPosicaoId(), quantidade, media));
        }

        return List.copyOf(referencias);
    }



    private void validarParametros(Integer temporada, Integer posicaoId, Integer rodadaInicial, Integer rodadaFinal) {
        if (temporada == null || temporada <= 0) {
            throw new IllegalArgumentException("A temporada deve ser positiva.");
        }

        if (rodadaInicial == null || rodadaFinal == null
                || rodadaInicial <= 0 || rodadaFinal < rodadaInicial) {
            throw new IllegalArgumentException("Informe um intervalo de rodadas válido.");
        }

        if (posicaoId != null && posicaoId <= 0) {
            throw new IllegalArgumentException("A posição deve ser positiva quando informada.");
        }
    }

}
