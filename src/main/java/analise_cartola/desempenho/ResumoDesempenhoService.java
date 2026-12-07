package analise_cartola.desempenho;

import analise_cartola.desempenho.dto.ResumoDesempenhoResponse;
import analise_cartola.desempenho.dto.ResumoScoutResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ResumoDesempenhoService {

    private final DesempenhoAtletaRepository  desempenhoAtletaRepository;

    public ResumoDesempenhoService(DesempenhoAtletaRepository desempenhoAtletaRepository) {
        this.desempenhoAtletaRepository = desempenhoAtletaRepository;
    }

    private BigDecimal calcularMediaPontos(List<BaseResumoDesempenhoProjection> registros){

        BigDecimal total = registros.stream().map(                                              //Soma todos os valores, a partir de 0
                registro -> registro.getDesempenho().getPontos()).reduce(BigDecimal.ZERO, BigDecimal::add);

        return calcularMedia(total, registros.size());
    }

    @Transactional(readOnly = true)
    public ResumoDesempenhoResponse buscarResumo(Integer temporada, Long atletaId, Integer rodadaInicial, Integer rodadaFinal, String mando){

        if (temporada == null || temporada <= 0 || atletaId == null || atletaId <= 0) {
            throw new IllegalArgumentException("Temporada e atleta devem ser positivos.");
        }

        if (rodadaInicial == null || rodadaFinal == null
                || rodadaInicial <= 0 || rodadaFinal < rodadaInicial) {
            throw new IllegalArgumentException("Informe um intervalo de rodadas válido.");
        }

        if (mando != null) {
            mando = mando.trim().toUpperCase(Locale.ROOT);

            if (!"CASA".equals(mando) && !"FORA".equals(mando)) {
                throw new IllegalArgumentException("O mando deve ser CASA ou FORA.");
            }
        }

        List<BaseResumoDesempenhoProjection> base = desempenhoAtletaRepository.buscarBaseResumo(temporada,atletaId, rodadaInicial, rodadaFinal, mando);

        List<BaseResumoDesempenhoProjection> comPontos = base.stream().filter(
                registro -> registro.getDesempenho().getPontos() != null).toList();

        List<BaseResumoDesempenhoProjection> emCasa = comPontos.stream().filter(
                registro -> "CASA".equals(registro.getMando())).toList();

        List<BaseResumoDesempenhoProjection> fora = comPontos.stream().filter(
                registro -> "FORA".equals(registro.getMando())).toList();

        return new ResumoDesempenhoResponse(
                atletaId,
                temporada,
                comPontos.size(),
                calcularMediaPontos(comPontos),
                emCasa.size(),
                calcularMediaPontos(emCasa),
                fora.size(),
                calcularMediaPontos(fora),
                resumirScouts(base));
    }

    private BigDecimal calcularMedia(BigDecimal total, int quantidade){

        if (quantidade == 0){
            return null;
        }

        return total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);
    }

    private Map<String, ResumoScoutResponse> resumirScouts(List<BaseResumoDesempenhoProjection> registros){

        List<Map<String, Integer>> scoutsInformados = registros.stream().map(
                registro -> registro.getDesempenho().getScout())
                .filter(Objects::nonNull).toList();

        Set<String> siglas = new TreeSet<>();

        for (Map<String, Integer> scout : scoutsInformados) {
            siglas.addAll(scout.keySet());
        }

        Map<String, ResumoScoutResponse> resumo = new HashMap<>();

        for (String sigla : siglas) {
            long total = 0;
            int jogosComOcorrencia = 0;

            for (Map<String, Integer> scout : scoutsInformados){
                int quantidade = scout.getOrDefault(sigla, 0);

                total += quantidade;

                if (quantidade > 0){
                    jogosComOcorrencia++;
                }
            }

            resumo.put(sigla, new ResumoScoutResponse(
                    total,
                    calcularMedia(BigDecimal.valueOf(total), scoutsInformados.size()),
                    jogosComOcorrencia,
                    scoutsInformados.size(),
                    ImpactoScout.porSigla(sigla)));
        }

        return Map.copyOf(resumo);
    }

}
