
package br.com.contratacaoEstagio.aluno;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import br.com.contratacaoEstagio.contrato.ContratoRepository;
import br.com.contratacaoEstagio.formacao.FormacaoAnterior;
import br.com.contratacaoEstagio.formacao.FormacaoAnteriorService;
import br.com.contratacaoEstagio.localizacao.Localizacao;
import br.com.contratacaoEstagio.localizacao.LocalizacaoRepository;
import br.com.contratacaoEstagio.localizacao.LocalizacaoService;
import jakarta.transaction.Transactional;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final LocalizacaoRepository localizacaoRepository;
    private final LocalizacaoService localizacaoService;
    private final ContratoRepository contratoRepository;
    private final FormacaoAnteriorService formacaoService;

    public AlunoService(
            AlunoRepository alunoRepository,
            LocalizacaoRepository localizacaoRepository,
            LocalizacaoService localizacaoService,
            ContratoRepository contratoRepository,
            FormacaoAnteriorService formacaoService) {
        this.alunoRepository = alunoRepository;
        this.localizacaoRepository = localizacaoRepository;
        this.localizacaoService = localizacaoService;
        this.contratoRepository = contratoRepository;
        this.formacaoService = formacaoService;
    }

    public Aluno cadastrar(Aluno aluno) {
        return alunoRepository.save(aluno);
    }

    @Transactional
    public boolean cadastrarComLocalizacao(
            Aluno aluno,
            Localizacao localizacao,
            FormacaoAnterior formacao) {
        if (verificarRa(aluno.getRa())) {
            return false;
        }

        Aluno alunoSalvo = alunoRepository.save(aluno);
        localizacao.setAluno(alunoSalvo);
        localizacaoService.cadastrar(localizacao);
        formacaoService.salvarParaAluno(alunoSalvo.getRa(), formacao);

        return true;
    }

    @Transactional
    public boolean atualizarComLocalizacao(
            String ra,
            Aluno dadosAtualizados,
            Localizacao dadosLocalizacao,
            FormacaoAnterior dadosFormacao) {

        Aluno aluno = alunoRepository.findById(ra)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aluno não encontrado."));

        List<Localizacao> localizacoes = localizacaoService.buscarPorAlunoRa(ra);

        if (localizacoes.size() > 1) {
            return false;
        }

        dadosLocalizacao.setAluno(aluno);
        if (localizacoes.isEmpty()) {
            localizacaoService.cadastrar(dadosLocalizacao);
        } else {
            localizacaoService.atualizar(
                    localizacoes.get(0).getId(), dadosLocalizacao);
        }
        formacaoService.salvarParaAluno(ra, dadosFormacao);

        aplicarAtualizacao(aluno, dadosAtualizados);
        alunoRepository.save(aluno);
        return true;
    }

    public Aluno atualizar(String ra, Aluno dadosAtualizados) {
        Aluno aluno = alunoRepository.findById(ra)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aluno não encontrado."));

        aplicarAtualizacao(aluno, dadosAtualizados);
        return alunoRepository.save(aluno);
    }

    private void aplicarAtualizacao(Aluno aluno, Aluno dadosAtualizados) {
        aluno.setAnoIngresso(dadosAtualizados.getAnoIngresso());
        aluno.setNome(dadosAtualizados.getNome());
        aluno.setAtivo(dadosAtualizados.isAtivo());
        aluno.setCurso(dadosAtualizados.getCurso());
        aluno.setEtnia(dadosAtualizados.getEtnia());
        aluno.setFaixaEtaria(dadosAtualizados.getFaixaEtaria());
        aluno.setGenero(dadosAtualizados.getGenero());
        aluno.setModalidadeIngresso(dadosAtualizados.getModalidadeIngresso());
        aluno.setPcd(dadosAtualizados.isPcd());
        aluno.setQtTentativasVestibular(dadosAtualizados.getQtTentativasVestibular());
        aluno.setRendaFamiliar(dadosAtualizados.getRendaFamiliar());
        aluno.setSemestreAtual(dadosAtualizados.getSemestreAtual());
    }

    @Transactional
    public void desativar(String ra) {
        Aluno aluno = alunoRepository.findById(ra)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aluno não encontrado."));

        aluno.setAtivo(false);
        alunoRepository.save(aluno);
    }

    @Transactional
    public void Ativar(String ra) {
        Aluno aluno = alunoRepository.findById(ra)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Aluno não encontrado."));

        aluno.setAtivo(!aluno.isAtivo());
        alunoRepository.save(aluno);
    }

    public List<Aluno> listarTodos() {
        return alunoRepository.findAll();
    }

    public Optional<Aluno> buscarPorRa(String ra) {
        return alunoRepository.findById(ra);
    }

    public boolean verificarRa(String ra) {
        return alunoRepository.existsById(ra);
    }

    @Transactional
    public void excluirPorRa(String ra) {
        if (!alunoRepository.existsById(ra)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Aluno não encontrado.");
        }

        if (contratoRepository.existsByAluno_Ra(ra)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não é possível excluir o aluno porque existem contratos vinculados.");
        }

        localizacaoRepository.deleteByAluno_Ra(ra);
        formacaoService.excluirPorAluno(ra);
        alunoRepository.deleteById(ra);
    }
}
