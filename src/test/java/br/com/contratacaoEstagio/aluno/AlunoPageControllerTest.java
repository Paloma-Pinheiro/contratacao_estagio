package br.com.contratacaoEstagio.aluno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.com.contratacaoEstagio.formacao.FormacaoAnterior;
import br.com.contratacaoEstagio.formacao.FormacaoAnteriorService;
import br.com.contratacaoEstagio.localizacao.Localizacao;
import br.com.contratacaoEstagio.localizacao.LocalizacaoService;

@ExtendWith(MockitoExtension.class)
class AlunoPageControllerTest {

    @Mock
    private AlunoService alunoService;

    @Mock
    private LocalizacaoService localizacaoService;

    @Mock
    private FormacaoAnteriorService formacaoService;

    @Mock
    private Model model;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private AlunoPageController controller;

    @Test
    void editarFormularioDeveRetornar404ParaRaInexistente() {
        when(alunoService.buscarPorRa("RA-inexistente"))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.editarFormulario("RA-inexistente", model));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void editarFormularioDeveAceitarAlunoSemLocalizacao() {
        Aluno aluno = new Aluno();
        aluno.setRa("RA123");
        when(alunoService.buscarPorRa("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123")).thenReturn(List.of());
        when(alunoService.listarTodos()).thenReturn(List.of(aluno));

        String view = controller.editarFormulario("RA123", model);

        assertEquals("aluno/aluno", view);
        verify(model, org.mockito.Mockito.never())
                .addAttribute(org.mockito.ArgumentMatchers.eq("localizacaoEdicao"),
                        org.mockito.ArgumentMatchers.any());
    }

    @Test
    void editarFormularioDeveRejeitarMultiplasLocalizacoes() {
        Aluno aluno = new Aluno();
        aluno.setRa("RA123");
        when(alunoService.buscarPorRa("RA123")).thenReturn(Optional.of(aluno));
        when(localizacaoService.buscarPorAlunoRa("RA123"))
                .thenReturn(List.of(new Localizacao(), new Localizacao()));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.editarFormulario("RA123", model));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void atualizacaoComMultiplasLocalizacoesMantemRedirectComMensagem() {
        when(alunoService.atualizarComLocalizacao(
                org.mockito.ArgumentMatchers.eq("RA123"),
                org.mockito.ArgumentMatchers.any(Aluno.class),
                org.mockito.ArgumentMatchers.any(Localizacao.class),
                org.mockito.ArgumentMatchers.any(FormacaoAnterior.class)))
                .thenReturn(false);

        String redirect = controller.atualizar(
                "RA123", new Aluno(), new Localizacao(), new FormacaoAnterior(), redirectAttributes);

        assertEquals("redirect:/aluno", redirect);
        verify(redirectAttributes).addFlashAttribute(
                "erro",
                "Não foi possível atualizar: o aluno possui mais de uma localização cadastrada.");
    }
}
