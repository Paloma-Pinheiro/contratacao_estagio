package br.com.contratacaoEstagio.dashboard;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.com.contratacaoEstagio.aluno.AlunoRepository;
import br.com.contratacaoEstagio.contrato.Contrato;
import br.com.contratacaoEstagio.contrato.ContratoRepository;
import br.com.contratacaoEstagio.contrato.Modalidade;
import br.com.contratacaoEstagio.empresa.EmpresaRepository;

@Controller
public class homeController {
    private static final int DIAS_ALERTA = 30;
    private static final int TAMANHO_RANKING = 5;
    private final AlunoRepository alunoRepository;
    private final EmpresaRepository empresaRepository;
    private final ContratoRepository contratoRepository;

    public homeController(AlunoRepository alunoRepository, EmpresaRepository empresaRepository,
            ContratoRepository contratoRepository) {
        this.alunoRepository = alunoRepository;
        this.empresaRepository = empresaRepository;
        this.contratoRepository = contratoRepository;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(DIAS_ALERTA);
        PageRequest topo = PageRequest.of(0, TAMANHO_RANKING);

        long alunosAtivos = alunoRepository.countByativoTrue();
        long alunosEmEstagio = contratoRepository.countAlunosAtivosComContratoAtivo();
        long contratosAtivos = contratoRepository.countByativoTrue();

        model.addAttribute("diasAlerta", DIAS_ALERTA);
        model.addAttribute("totalAlunos", alunoRepository.count());
        model.addAttribute("alunosAtivos", alunosAtivos);
        model.addAttribute("alunosEmEstagio", alunosEmEstagio);
        model.addAttribute("alunosSemEstagio", alunosAtivos - alunosEmEstagio);
        model.addAttribute("taxaEstagio", alunosAtivos == 0 ? 0 : Math.round(alunosEmEstagio * 100.0 / alunosAtivos));

        model.addAttribute("totalEmpresa", empresaRepository.count());
        model.addAttribute("empresasAtivas", empresaRepository.countByativoTrue());
        model.addAttribute("empresasComContrato", contratoRepository.countEmpresasComContratoAtivo());

        model.addAttribute("contratosAtivos", contratosAtivos);
        model.addAttribute("contratosVencendo", contratoRepository.countByAtivoTrueAndDataTerminoBetween(hoje, limite));
        model.addAttribute("contratosVencidos", contratoRepository.countByAtivoTrueAndDataTerminoBefore(hoje));
        Double media = contratoRepository.mediaCargaHorariaAtivos();
        model.addAttribute("cargaHorariaMedia", media == null ? 0 : Math.round(media));

        Map<String, Long> modalidades = new LinkedHashMap<>();
        modalidades.put("Presencial", contratoRepository.countByAtivoTrueAndModalidade(Modalidade.PRESENCIAL));
        modalidades.put("Híbrido", contratoRepository.countByAtivoTrueAndModalidade(Modalidade.HIBRIDO));
        modalidades.put("Remoto", contratoRepository.countByAtivoTrueAndModalidade(Modalidade.REMOTO));
        model.addAttribute("modalidades", modalidades);

        model.addAttribute("rankingEmpresas", contratoRepository.rankingEmpresas(topo));
        model.addAttribute("rankingCursos", contratoRepository.rankingCursos(topo));
        List<Contrato> proximos = contratoRepository.proximosEncerramentos(hoje, limite, topo);
        Map<Long, Long> diasRestantes = new LinkedHashMap<>();
        proximos.forEach(c -> diasRestantes.put(c.getId(), ChronoUnit.DAYS.between(hoje, c.getDataTermino())));
        model.addAttribute("proximosEncerramentos", proximos);
        model.addAttribute("diasRestantes", diasRestantes);
        return "dashboard";
    }
}
