package br.com.contratacaoEstagio.formacao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FormacaoAnteriorRepository extends JpaRepository<FormacaoAnterior, Long> {
    Optional<FormacaoAnterior> findByAlunoRa(String alunoRa);
    void deleteByAlunoRa(String alunoRa);
}