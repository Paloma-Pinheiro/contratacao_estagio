package br.com.contratacaoEstagio.aluno;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "alunos")
@Getter 
@Setter  
@NoArgsConstructor 
public class Aluno{
    @Id 
    private String ra;
    private String nome;
    private String curso;
    private int anoIngresso;
    private int semestreAtual;
    private int qtTentativasVestibular;
    private String rendaFamiliar;
    private String faixaEtaria;
    private String etnia;
    private String genero;
    private String modalidadeIngresso;
    private boolean pcd;
    private boolean ativo = true;

    public String getRa() {
        return ra;
    }

    public void setRa(String ra) {
        this.ra = ra;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public int getAnoIngresso() {
        return anoIngresso;
    }

    public void setAnoIngresso(int anoIngresso) {
        this.anoIngresso = anoIngresso;
    }

    public int getSemestreAtual() {
        return semestreAtual;
    }

    public void setSemestreAtual(int semestreAtual) {
        this.semestreAtual = semestreAtual;
    }

    public int getQtTentativasVestibular() {
        return qtTentativasVestibular;
    }

    public void setQtTentativasVestibular(int qtTentativasVestibular) {
        this.qtTentativasVestibular = qtTentativasVestibular;
    }

    public String getRendaFamiliar() {
        return rendaFamiliar;
    }

    public void setRendaFamiliar(String rendaFamiliar) {
        this.rendaFamiliar = rendaFamiliar;
    }

    public String getFaixaEtaria() {
        return faixaEtaria;
    }

    public void setFaixaEtaria(String faixaEtaria) {
        this.faixaEtaria = faixaEtaria;
    }

    public String getEtnia() {
        return etnia;
    }

    public void setEtnia(String etnia) {
        this.etnia = etnia;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getModalidadeIngresso() {
        return modalidadeIngresso;
    }

    public void setModalidadeIngresso(String modalidadeIngresso) {
        this.modalidadeIngresso = modalidadeIngresso;
    }

    public boolean isPcd() {
        return pcd;
    }

    public void setPcd(boolean pcd) {
        this.pcd = pcd;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

}
