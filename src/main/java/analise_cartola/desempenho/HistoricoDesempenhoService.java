package analise_cartola.desempenho;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HistoricoDesempenhoService {

    private final DesempenhoAtletaRepository desempenhoAtletaRepository;

    public HistoricoDesempenhoService(DesempenhoAtletaRepository desempenhoAtletaRepository){
        this.desempenhoAtletaRepository = desempenhoAtletaRepository;
    }

    @Transactional
    public List<HistoricoDesempenhoProjection> buscarHistorico(Integer temporada, Long atletaId){

        if (temporada == null || temporada <= 0 || atletaId == null || atletaId <= 0) {
            throw new IllegalArgumentException("Temporada e atleta devem ser positivos.");
        }

        return desempenhoAtletaRepository.buscarHistorico(temporada,atletaId);
    }

}
