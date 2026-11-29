package br.com.contratacaoEstagio.contrato;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.contratacaoEstagio.dashboard.ItemContagem;

public interface ContratoRepository extends JpaRepository<Contrato, Long>{
    boolean existsByAluno_Ra(String ra);
    boolean existsByEmpresa_Id(Long empresaId);
    Long countByativoTrue();
    long countByAtivoTrueAndDataTerminoBetween(LocalDate inicio, LocalDate fim);

    // Contratos marcados como ativos mas com término já passado
    long countByAtivoTrueAndDataTerminoBefore(LocalDate data);

    long countByAtivoTrueAndModalidade(Modalidade modalidade);

    @Query("select count(distinct c.aluno.ra) from Contrato c where c.ativo = true and c.aluno.ativo = true")
    long countAlunosAtivosComContratoAtivo();

    @Query("select count(distinct c.empresa.id) from Contrato c where c.ativo = true")
    long countEmpresasComContratoAtivo();

    @Query("select avg(c.cargaHoraria) from Contrato c where c.ativo = true")
    Double mediaCargaHorariaAtivos();

    @Query("""
            select new br.com.contratacaoEstagio.dashboard.ItemContagem(c.empresa.razaoSocial, count(c))
            from Contrato c where c.ativo = true
            group by c.empresa.id, c.empresa.razaoSocial
            order by count(c) desc
            """)
    List<ItemContagem> rankingEmpresas(Pageable pageable);

    @Query("""
            select new br.com.contratacaoEstagio.dashboard.ItemContagem(c.aluno.curso, count(c))
            from Contrato c where c.ativo = true
            group by c.aluno.curso
            order by count(c) desc
            """)
    List<ItemContagem> rankingCursos(Pageable pageable);

    @Query("""
            select c from Contrato c join fetch c.aluno join fetch c.empresa
            where c.ativo = true and c.dataTermino between :inicio and :fim
            order by c.dataTermino asc
            """)
    List<Contrato> proximosEncerramentos(LocalDate inicio, LocalDate fim, Pageable pageable);
}
