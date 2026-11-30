package analise_cartola.desempenho;

import java.math.BigDecimal;

public interface HistoricoDesempenhoProjection {

    Integer getTemporada();

    Integer getRodada();

    Long getAtletaId();

    String getApelido();

    Long getClubeId();

    Integer getPosicaoId();

    BigDecimal getPontos();

    Boolean getEntrouEmCampo();

    Long getPartidaId();

    Boolean getPartidaValida();

    Long getAdversarioId();

    String getMando();
}
