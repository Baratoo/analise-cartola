package analise_cartola.desempenho;

import java.math.BigDecimal;

public interface ReferenciaPosicaoProjection {

    Integer getPosicaoId();
    Long getQuantidadeParticipacoesComPontos();
    BigDecimal getTotalPontos();

}
