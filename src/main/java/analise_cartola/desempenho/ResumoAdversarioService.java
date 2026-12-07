package analise_cartola.desempenho;

import analise_cartola.desempenho.dto.ResumoAdversarioResponse;
import analise_cartola.desempenho.dto.ResumoPosicaoAdversarioResponse;
import analise_cartola.desempenho.dto.ResumoScoutAdversarioResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class ResumoAdversarioService {

    private final DesempenhoAtletaRepository desempenhoAtletaRepository;

    public ResumoAdversarioService(DesempenhoAtletaRepository desempenhoAtletaRepository) {
        this.desempenhoAtletaRepository = desempenhoAtletaRepository;
    }

    public Map<Integer, List<BaseAdversarioProjection>> buscarAgrupados(Integer temporada, Long clubeId, Integer posicaoId,
                                                                        Integer rodadaInicial, Integer rodadaFinal, String mando){

        validarParametros(temporada, clubeId, posicaoId, rodadaInicial, rodadaFinal);

        if (mando != null) {
            mando = mando.trim().toUpperCase(Locale.ROOT);

            if (!"CASA".equals(mando) && !"FORA".equals(mando)) {
                throw new IllegalArgumentException("O mando deve ser CASA ou FORA.");
            }
        }

        List<BaseAdversarioProjection> registros = desempenhoAtletaRepository.buscarAdversarioBase(temporada, clubeId, posicaoId, rodadaInicial, rodadaFinal, mando);

        Map<Integer, List<BaseAdversarioProjection>> porPosicao = new TreeMap<>();

        for (BaseAdversarioProjection registro : registros) {
            Integer posicao = registro.getDesempenho().getPosicaoId();

            if (posicao == null) {
                throw new IllegalStateException("Foi encontrado um desempenho sem posição informada.");
            }

            //se nao tem, cria
            porPosicao.computeIfAbsent(posicao, chave -> new ArrayList<>()).add(registro);
        }

        return porPosicao;
    }

    private void validarParametros(Integer temporada, Long clubeId, Integer posicaoId,
                                   Integer rodadaInicial, Integer rodadaFinal){
        if (temporada == null || temporada <= 0 || clubeId == null || clubeId <= 0) {
            throw new IllegalArgumentException("Temporada e clube devem ser positivos.");
        }

        if (rodadaInicial == null || rodadaFinal == null
                || rodadaInicial <= 0 || rodadaFinal < rodadaInicial) {
            throw new IllegalArgumentException("Informe um intervalo de rodadas válido.");
        }

        if (posicaoId != null && posicaoId <= 0) {
            throw new IllegalArgumentException("A posição deve ser positiva quando informada.");
        }
    }

    private ResumoPosicaoAdversarioResponse resumirPosicao(Integer posicaoId, List<BaseAdversarioProjection> registros,
                                                           Map<String, ResumoScoutAdversarioResponse> scouts) {

        List<BaseAdversarioProjection> comPontos = registros.stream().filter(registro -> registro.getDesempenho().
                getPontos() != null).toList();

//        Map<Long, List<BaseAdversarioProjection>> porPartida = new TreeMap<>();
//
//        for (BaseAdversarioProjection registro : registros) {
//            porPartida.computeIfAbsent(registro.getPartidaId(), chave -> new ArrayList<>()).add(registro);
//        }

        Map<Long, List<BaseAdversarioProjection>> porPartida = agruparPorPartida(registros);

        int qtdPartidasComPontosCompletos = 0;
        List<BaseAdversarioProjection> pontosPartidasCompletas = new ArrayList<>();

        for (List<BaseAdversarioProjection> partida : porPartida.values()) {


            boolean pontosCompletos = partida.stream().allMatch(registro -> registro.getDesempenho().getPontos() != null);

            if (pontosCompletos) {
                qtdPartidasComPontosCompletos++;
                pontosPartidasCompletas.addAll(partida);
            }
        }

        return new ResumoPosicaoAdversarioResponse(
                posicaoId,
                porPartida.size(),
                registros.size(),
                comPontos.size(),
                calcularMedia(somarPontos(comPontos), comPontos.size()),
                qtdPartidasComPontosCompletos,
                calcularMedia(somarPontos(pontosPartidasCompletas), qtdPartidasComPontosCompletos), scouts);
    }

    private BigDecimal somarPontos(List<BaseAdversarioProjection> registros){

        return registros.stream().map(registro -> registro.getDesempenho().getPontos()).
                reduce(BigDecimal.ZERO, BigDecimal::add); //reduz tudo a um unico resultado
    }

    private BigDecimal calcularMedia(BigDecimal total, int quantidade) {
        if (quantidade == 0) {
            return null;
        }

        return total.divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.HALF_UP);
    }

    private Map<Long, List<BaseAdversarioProjection>> agruparPorPartida(List<BaseAdversarioProjection> registros) {

        Map<Long, List<BaseAdversarioProjection>> porPartida = new TreeMap<>();

        for (BaseAdversarioProjection registro : registros) {
            porPartida.computeIfAbsent(registro.getPartidaId(), chave -> new ArrayList<>()).add(registro);
        }
        return porPartida;
    }

    private Map<String, ResumoScoutAdversarioResponse> resumirScout(List<BaseAdversarioProjection> registros) {

        List<Map<String, Integer>> scoutsInformados = registros.stream().map(registro -> registro.getDesempenho().
                getScout()).filter(scout -> scout != null).toList();

        Map<Long, List<BaseAdversarioProjection>> porPartida = agruparPorPartida(registros);

        List<List<BaseAdversarioProjection>> partidasCompletas = porPartida.values().stream().filter(partida ->
                partida.stream().allMatch(registro -> registro.getDesempenho().getScout() != null)).toList();

        Set<String> siglas = new TreeSet<>();

        for (Map<String, Integer> scout : scoutsInformados) {
            siglas.addAll(scout.keySet());
        }

        Map<String, ResumoScoutAdversarioResponse> resumo = new TreeMap<>();

        for (String sigla : siglas) {
            long total = 0;
            int participacoesComOcorrencia = 0;

            for (Map<String, Integer> scout: scoutsInformados) {
                int quantidade = scout.getOrDefault(sigla, 0);

                total += quantidade;

                if (quantidade > 0) {
                    participacoesComOcorrencia++;
                }
            }

            long totalPartidasCompletas = 0;

            for (List<BaseAdversarioProjection> partida: partidasCompletas) {
                for (BaseAdversarioProjection registro : partida) {
                    totalPartidasCompletas += registro.getDesempenho().getScout().getOrDefault(sigla, 0);
                }
            }

            resumo.put(sigla, new ResumoScoutAdversarioResponse(
                    total,
                    calcularMedia(BigDecimal.valueOf(total), scoutsInformados.size()),
                    participacoesComOcorrencia,
                    scoutsInformados.size(),
                    calcularMedia(BigDecimal.valueOf(totalPartidasCompletas),partidasCompletas.size()),
                    partidasCompletas.size(),
                    ImpactoScout.porSigla(sigla)));
        }
        return Map.copyOf(resumo);
    }

    public ResumoAdversarioResponse buscarResumo(Integer temporada, Long clubeId, Integer posicaoId,
                                                 Integer rodadaInicial, Integer rodadaFinal, String mando) {

        Map<Integer, List<BaseAdversarioProjection>> porPosicao = buscarAgrupados(temporada, clubeId, posicaoId, rodadaInicial, rodadaFinal, mando);

        List<ResumoPosicaoAdversarioResponse> posicoes = new ArrayList<>();

        for (Map.Entry<Integer, List<BaseAdversarioProjection>> entrada : porPosicao.entrySet()) {

            Map<String, ResumoScoutAdversarioResponse> scouts = resumirScout(entrada.getValue());

            ResumoPosicaoAdversarioResponse posicao = resumirPosicao(entrada.getKey(), entrada.getValue(), scouts);

            posicoes.add(posicao);
        }

        return new ResumoAdversarioResponse(
                clubeId,
                temporada,
                rodadaInicial,
                rodadaFinal,
                List.copyOf(posicoes));
    }
}
