package analise_cartola.desempenho;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DesempenhoAtletaRepository extends JpaRepository<DesempenhoAtletaRodada, Long> {

    Optional<DesempenhoAtletaRodada> findByTemporadaAndRodadaAndAtleta_id(Integer temporada, Integer rodada, Long atleta_id0);

    @Query(value = """
        SELECT
            d.temporada AS temporada,
            d.rodada AS rodada,
            d.atleta_id AS "atletaId",
            a.apelido AS apelido,
            d.clube_id AS "clubeId",
            d.posicao_id AS "posicaoId",
            d.pontos AS pontos,
            d.entrou_em_campo AS "entrouEmCampo",
            p.id AS "partidaId",
            p.valida AS "partidaValida",
            CASE
                WHEN d.clube_id = p.clube_mandante_id
                    THEN p.clube_visitante_id
                WHEN d.clube_id = p.clube_visitante_id
                    THEN p.clube_mandante_id
            END AS "adversarioId",
            CASE
                WHEN d.clube_id = p.clube_mandante_id THEN 'CASA'
                WHEN d.clube_id = p.clube_visitante_id THEN 'FORA'
            END AS mando
        FROM desempenho_atleta_rodada d
        JOIN atleta a ON a.id = d.atleta_id
        LEFT JOIN partida p
            ON p.temporada = d.temporada
            AND p.rodada = d.rodada
            AND (
                p.clube_mandante_id = d.clube_id
                OR p.clube_visitante_id = d.clube_id
            )
        WHERE d.temporada = :temporada
          AND d.atleta_id = :atletaId
        ORDER BY d.rodada
        """, nativeQuery = true)
    List<HistoricoDesempenhoProjection> buscarHistorico(@Param("temporada") Integer temporada,
                                                        @Param("atletaId") Long atletaID);


    @Query("""
        SELECT
            d AS desempenho,
            CASE
                WHEN d.clubeId = p.clubeMandanteId THEN 'CASA'
                ELSE 'FORA'
            END AS mando
        FROM DesempenhoAtletaRodada d
        JOIN Partida p
            ON p.temporada = d.temporada
            AND p.rodada = d.rodada
            AND (
                p.clubeMandanteId = d.clubeId
                OR p.clubeVisitanteId = d.clubeId
            )
        WHERE d.temporada = :temporada
          AND d.rodada BETWEEN :rodadaInicial AND :rodadaFinal
          AND d.atleta.id = :atletaId
          AND d.entrouEmCampo = true
          AND p.valida = true
           AND (
               :mando IS NULL
               OR (:mando = 'CASA' AND d.clubeId = p.clubeMandanteId)
               OR (:mando = 'FORA' AND d.clubeId = p.clubeVisitanteId)
           )
        ORDER BY d.rodada
        """)
    List<BaseResumoDesempenhoProjection> buscarBaseResumo(@Param("temporada") Integer temporada,
                                                          @Param("atletaId") Long atletaID,
                                                          @Param("rodadaInicial") Integer rodadaInicial,
                                                          @Param("rodadaFinal") Integer rodadaFinal,
                                                          @Param("mando") String mando);

    @Query("""
        SELECT
            d AS desempenho,
            p.id AS partidaId,
            CASE
                WHEN p.clubeMandanteId = :clubeId THEN 'CASA'
                ELSE 'FORA'
            END AS mandoClubeAnalisado
        FROM DesempenhoAtletaRodada d
        JOIN Partida p
            ON p.temporada = d.temporada
            AND p.rodada = d.rodada
            AND (
                p.clubeMandanteId = d.clubeId
                OR p.clubeVisitanteId = d.clubeId
            )
        WHERE d.temporada = :temporada
          AND d.rodada BETWEEN :rodadaInicial AND :rodadaFinal
          AND (:posicaoId IS NULL OR d.posicaoId = :posicaoId)
          AND d.entrouEmCampo = true
          AND p.valida = true
           AND (
               :mando IS NULL
               OR (:mando = 'CASA' AND p.clubeMandanteId = :clubeId)
               OR (:mando = 'FORA' AND p.clubeVisitanteId = :clubeId)
           )
          AND (
              p.clubeMandanteId = :clubeId
              OR p.clubeVisitanteId = :clubeId
          )
          AND d.clubeId <> :clubeId
        ORDER BY d.rodada, d.id
        """)
    List<BaseAdversarioProjection> buscarAdversarioBase(@Param("temporada") Integer temporada,
                                                        @Param("clubeId") Long clubeId,
                                                        @Param("posicaoId") Integer posicaoId,
                                                        @Param("rodadaInicial") Integer rodadaInicial,
                                                        @Param("rodadaFinal") Integer rodadaFinal,
                                                        @Param("mando") String mando);
    @Query("""
        SELECT
            d.posicaoId AS posicaoId,
            COUNT(d.id) AS quantidadeParticipacoesComPontos,
            SUM(d.pontos) AS totalPontos
        FROM DesempenhoAtletaRodada d
        JOIN Partida p
            ON p.temporada = d.temporada
            AND p.rodada = d.rodada
            AND (
                p.clubeMandanteId = d.clubeId
                OR p.clubeVisitanteId = d.clubeId
            )
        WHERE d.temporada = :temporada
          AND d.rodada BETWEEN :rodadaInicial AND :rodadaFinal
          AND (:posicaoId IS NULL OR d.posicaoId = :posicaoId)
          AND d.entrouEmCampo = true
          AND p.valida = true
          AND d.pontos IS NOT NULL
        GROUP BY d.posicaoId
        ORDER BY d.posicaoId
        """)
    List<ReferenciaPosicaoProjection> buscarReferenciaPosicao(@Param("temporada") Integer temporada,
                                                              @Param("posicaoId") Integer posicaoId,
                                                              @Param("rodadaInicial") Integer rodadaInicial,
                                                              @Param("rodadaFinal") Integer rodadaFinal);


}
