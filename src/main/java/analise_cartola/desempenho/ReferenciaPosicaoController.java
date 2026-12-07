package analise_cartola.desempenho;

import analise_cartola.desempenho.dto.ReferenciaPosicaoResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/analises/posicoes")
public class ReferenciaPosicaoController {

    private final ReferenciaPosicaoService referenciaPosicaoService;

    public ReferenciaPosicaoController(ReferenciaPosicaoService referenciaPosicaoService) {
        this.referenciaPosicaoService = referenciaPosicaoService;
    }

    @GetMapping("/referencia")
    public List<ReferenciaPosicaoResponse> buscarReferencia(@RequestParam("temporada") Integer temporada,
                                                            @RequestParam("rodadaInicial") Integer rodadaInicial,
                                                            @RequestParam("rodadaFinal") Integer rodadaFinal,
                                                            @RequestParam(value = "posicaoId", required = false) Integer posicaoId){
        return referenciaPosicaoService.buscarReferencia(temporada, posicaoId, rodadaInicial, rodadaFinal);
    }

}
