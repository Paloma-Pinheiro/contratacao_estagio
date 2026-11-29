package br.com.contratacaoEstagio.formacao;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import jakarta.transaction.Transactional;

@Service
public class FormacaoAnteriorService {
    private final FormacaoAnteriorRepository formacaoRepository;

    public FormacaoAnteriorService(FormacaoAnteriorRepository formacaoAnterior) {
        this.formacaoRepository = formacaoAnterior;
    }

    public FormacaoAnterior cadastrar(FormacaoAnterior formacao) {
        return formacaoRepository.save(formacao);
    }

    public FormacaoAnterior atualizar(Long id, FormacaoAnterior dadosAtualizados) {
        FormacaoAnterior formacao = formacaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Formacao não encontrada."));

        formacao.setCursoTecnico(dadosAtualizados.isCursoTecnico());
        formacao.setEscolaOrigem(dadosAtualizados.getEscolaOrigem());
        formacao.setEscolaridade(dadosAtualizados.getEscolaridade());
        formacao.setGraduacaoTI(dadosAtualizados.isGraduacaoTI());
        formacao.setPossuiGraduacao(dadosAtualizados.isPossuiGraduacao());
        formacao.setTecnicoTI(dadosAtualizados.isTecnicoTI());
        formacao.setTipoescola(dadosAtualizados.getTipoescola());

        return formacaoRepository.save(formacao);
    }

    public List<FormacaoAnterior> ListarTodos() {
        return formacaoRepository.findAll();
    }

    public Optional<FormacaoAnterior> buscarPorId(Long id) {
        return formacaoRepository.findById(id);
    }

    public boolean verificarId(Long id) {
        return formacaoRepository.existsById(id);
    }

    public void excluirFormacao(Long id) {
        formacaoRepository.deleteById(id);
    }

    public Optional<FormacaoAnterior> buscarPorAluno(String ra) {
        return formacaoRepository.findByAlunoRa(ra);
    }

    @Transactional 
    public FormacaoAnterior salvarParaAluno(String ra, FormacaoAnterior dados) {
        FormacaoAnterior formacao = formacaoRepository.findByAlunoRa(ra)
                .orElseGet(FormacaoAnterior::new);

        formacao.setAlunoRa(ra);
        formacao.setEscolaridade(dados.getEscolaridade());
        formacao.setEscolaOrigem(dados.getEscolaOrigem());
        formacao.setTipoescola(dados.getTipoescola());
        formacao.setCursoTecnico(dados.isCursoTecnico());
        formacao.setTecnicoTI(dados.isTecnicoTI());
        formacao.setPossuiGraduacao(dados.isPossuiGraduacao());
        formacao.setGraduacaoTI(dados.isGraduacaoTI());

        return formacaoRepository.save(formacao);
    }

    @Transactional
    public void excluirPorAluno(String ra) {
        formacaoRepository.deleteByAlunoRa(ra);
    }
}
