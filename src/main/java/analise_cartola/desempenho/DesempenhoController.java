package analise_cartola.desempenho;

import analise_cartola.desempenho.dto.ResumoDesempenhoResponse;
import analise_cartola.escalacao.Escalacao;
import analise_cartola.integracao.cartola.CartolaClient;
import analise_cartola.integracao.cartola.dto.CartolaPontuadosResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/desempenhos")
public class DesempenhoController {

    private final CartolaClient cartolaClient;
    private final ImportacaoDesempenhoService importacaoDesempenhoService;
    private final HistoricoDesempenhoService historicoDesempenhoService;
    private final ResumoDesempenhoService resumoDesempenhoService;

    public DesempenhoController(CartolaClient cartolaClient, ImportacaoDesempenhoService importacaoDesempenhoService,
                                HistoricoDesempenhoService historicoDesempenhoService, ResumoDesempenhoService resumoDesempenhoService) {
        this.cartolaClient = cartolaClient;
        this.importacaoDesempenhoService = importacaoDesempenhoService;
        this.historicoDesempenhoService = historicoDesempenhoService;
        this.resumoDesempenhoService = resumoDesempenhoService;
    }

    @GetMapping("/rodadas/{rodada}")
    public CartolaPontuadosResponse buscarPontuados(@PathVariable("rodada") Integer rodada)
        throws IOException, InterruptedException {

        if (rodada <= 0){
            throw new IllegalArgumentException("rodada invalida");
        }

        return cartolaClient.buscarPontuados(rodada);
    }

    @PostMapping("/rodadas/{rodada}/importacao")
    public int importar(@PathVariable("rodada") Integer rodada,
                        @RequestParam("temporada") Integer temporada)
            throws IOException, InterruptedException {

        return importacaoDesempenhoService.importar(temporada, rodada);
    }

    @PostMapping(value = "/rodadas/importacao",
            produces = "application/json")
    public Integer importarIntervalo(@RequestParam("temporada") Integer temporada,
                                     @RequestParam("rodadaInicial") Integer rodadaInicial,
                                     @RequestParam("rodadaFinal") Integer rodadaFinal)
            throws IOException, InterruptedException {

        return importacaoDesempenhoService.importarIntervalo(temporada, rodadaInicial, rodadaFinal);
    }

    @GetMapping("/atletas/{atletaId}/historico")
    public List<HistoricoDesempenhoProjection> buscarHistorico(@PathVariable("atletaId") Long atletaId,
                                                               @RequestParam("temporada") Integer temporada)
            throws IOException, InterruptedException {
        return historicoDesempenhoService.buscarHistorico(temporada, atletaId);
    }

    @GetMapping("/atletas/{atletaId}/resumo")
    public ResumoDesempenhoResponse buscarResumo(@PathVariable("atletaId") Long atletaId,
                                                 @RequestParam("temporada") Integer temporada,
                                                 @RequestParam("rodadaInicial") Integer rodadaInicial,
                                                 @RequestParam("rodadaFinal") Integer rodadaFinal,
                                                 @RequestParam(value = "mando", required = false) String mando){
        return resumoDesempenhoService.buscarResumo(temporada, atletaId,  rodadaInicial, rodadaFinal, mando);
    }


}
