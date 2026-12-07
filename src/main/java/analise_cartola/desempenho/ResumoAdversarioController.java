package analise_cartola.desempenho;

import analise_cartola.desempenho.dto.ResumoAdversarioResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/analises/adversarios")
public class ResumoAdversarioController {

    private final ResumoAdversarioService resumoAdversarioService;

    public ResumoAdversarioController(ResumoAdversarioService resumoAdversarioService) {
        this.resumoAdversarioService = resumoAdversarioService;
    }

    @GetMapping("/{clubeId}")
    public ResumoAdversarioResponse buscaResumo(@PathVariable("clubeId") Long clubeId,
                                                @RequestParam("temporada") Integer temporada,
                                                @RequestParam("rodadaInicial") Integer rodadaInicial,
                                                @RequestParam("rodadaFinal") Integer rodadaFinal,
                                                @RequestParam(value = "posicaoId", required = false) Integer posicaoId,
                                                @RequestParam(value = "mando", required = false) String mando){
        return resumoAdversarioService.buscarResumo(temporada, clubeId, posicaoId, rodadaInicial, rodadaFinal, mando);
    }
}
