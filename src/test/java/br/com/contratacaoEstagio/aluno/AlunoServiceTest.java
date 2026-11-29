package br.com.contratacaoEstagio.aluno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import br.com.contratacaoEstagio.contrato.ContratoRepository;
import br.com.contratacaoEstagio.formacao.FormacaoAnterior;
import br.com.contratacaoEstagio.formacao.FormacaoAnteriorService;
import br.com.contratacaoEstagio.localizacao.Localizacao;
import br.com.contratacaoEstagio.localizacao.LocalizacaoRepository;
import br.com.contratacaoEstagio.localizacao.LocalizacaoService;

@ExtendWith(MockitoExtension.class)
class AlunoServiceTest {

    @Mock
    private AlunoRepository alunoRepository;

    @Mock
    private LocalizacaoRepository localizacaoRepository;

    @Mock
    private LocalizacaoService localizacaoService;

    @Mock
    private ContratoRepository contratoRepository;

    @Mock
    private FormacaoAnteriorService formacaoService;

    @InjectMocks
    private AlunoService alunoService;

    @Test
    void deveRetornar404QuandoRaNaoExisteAoAtualizar() {
        when(alunoRepository.findById("RA-inexistente"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> alunoService.atualizarComLocalizacao(
                        "RA-inexistente", new Aluno(), new Localizacao(), new FormacaoAnterior()));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(localizacaoService, never()).buscarPorAlunoRa("RA-inexistente");
    }

    @Test
    void deveRetornar404QuandoRaNaoExisteAoAlternarStatus() {
        when(alunoRepository.findById("RA-inexistente"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> alunoService.Ativar("RA-inexistente"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deveCriarLocalizacaoQuandoAlunoNaoPossuiNenhuma() {
        Aluno aluno = aluno("RA123", "Nome antigo");
        Aluno dadosAtualizados = aluno("RA123", "Nome atualizado");
        Localizacao localizacao = new Localizacao();
        when(alunoRepository.findById("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123")).thenReturn(List.of());
        when(alunoRepository.save(aluno)).thenReturn(aluno);

        boolean atualizado = alunoService.atualizarComLocalizacao(
                "RA123", dadosAtualizados, localizacao, new FormacaoAnterior());

        assertTrue(atualizado);
        assertSame(aluno, localizacao.getAluno());
        assertEquals("Nome atualizado", aluno.getNome());
        verify(localizacaoService).cadastrar(localizacao);
        verify(localizacaoService, never()).atualizar(
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any(Localizacao.class));
        verify(alunoRepository).save(aluno);
    }

    @Test
    void deveAtualizarLocalizacaoExistente() {
        Aluno aluno = aluno("RA123", "Nome antigo");
        Localizacao existente = new Localizacao();
        existente.setId(8L);
        Localizacao dadosLocalizacao = new Localizacao();
        when(alunoRepository.findById("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123"))
                .thenReturn(List.of(existente));
        when(alunoRepository.save(aluno)).thenReturn(aluno);

        boolean atualizado = alunoService.atualizarComLocalizacao(
                "RA123", aluno("RA123", "Nome atualizado"), dadosLocalizacao, new FormacaoAnterior());

        assertTrue(atualizado);
        assertSame(aluno, dadosLocalizacao.getAluno());
        verify(localizacaoService).atualizar(8L, dadosLocalizacao);
        verify(localizacaoService, never()).cadastrar(dadosLocalizacao);
        verify(alunoRepository).save(aluno);
    }

    @Test
    void deveRejeitarAlunoComMultiplasLocalizacoesSemAtualizarDados() {
        Aluno aluno = aluno("RA123", "Nome antigo");
        Localizacao primeira = new Localizacao();
        Localizacao segunda = new Localizacao();
        when(alunoRepository.findById("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123"))
                .thenReturn(List.of(primeira, segunda));

        boolean atualizado = alunoService.atualizarComLocalizacao(
                "RA123", aluno("RA123", "Nome atualizado"), new Localizacao(), new FormacaoAnterior());

        assertFalse(atualizado);
        assertEquals("Nome antigo", aluno.getNome());
        verify(localizacaoService, never()).cadastrar(
                org.mockito.ArgumentMatchers.any(Localizacao.class));
        verify(localizacaoService, never()).atualizar(
                org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.any(Localizacao.class));
        verify(alunoRepository, never()).save(aluno);
    }

    @Test
    void falhaAoAtualizarLocalizacaoNaoAlteraAluno() {
        Aluno aluno = aluno("RA123", "Nome antigo");
        Localizacao existente = new Localizacao();
        existente.setId(8L);
        Localizacao dadosLocalizacao = new Localizacao();
        when(alunoRepository.findById("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123"))
                .thenReturn(List.of(existente));
        doThrow(new IllegalStateException("Falha ao salvar localização"))
                .when(localizacaoService).atualizar(8L, dadosLocalizacao);

        assertThrows(
                IllegalStateException.class,
                () -> alunoService.atualizarComLocalizacao(
                        "RA123", aluno("RA123", "Nome atualizado"), dadosLocalizacao, new FormacaoAnterior()));

        assertEquals("Nome antigo", aluno.getNome());
        verify(alunoRepository, never()).save(aluno);
    }

    @Test
    void falhaAoCriarLocalizacaoNaoAlteraAluno() {
        Aluno aluno = aluno("RA123", "Nome antigo");
        Localizacao dadosLocalizacao = new Localizacao();
        when(alunoRepository.findById("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123")).thenReturn(List.of());
        doThrow(new IllegalStateException("Falha ao salvar localização"))
                .when(localizacaoService).cadastrar(dadosLocalizacao);

        assertThrows(
                IllegalStateException.class,
                () -> alunoService.atualizarComLocalizacao(
                        "RA123", aluno("RA123", "Nome atualizado"), dadosLocalizacao, new FormacaoAnterior()));

        assertEquals("Nome antigo", aluno.getNome());
        verify(alunoRepository, never()).save(aluno);
    }

    private Aluno aluno(String ra, String nome) {
        Aluno aluno = new Aluno();
        aluno.setRa(ra);
        aluno.setNome(nome);
        return aluno;
    }
}
