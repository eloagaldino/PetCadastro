package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

public class Animal {

    private int id;
    private String nome;
    private LocalDate dataNascimento;
    private char sexo = 'M';
    private String cor;
    private String observacoes;
    private Cliente cliente;
    private Raca raca;
    private boolean status = true;
    private LocalDateTime dataUltimaAlteracao;

    public Animal() {
    }

    public void validar() {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do animal é obrigatório.");
        }
        if (sexo != 'M' && sexo != 'F') {
            throw new IllegalArgumentException("O sexo deve ser M ou F.");
        }
        if (cliente == null || cliente.getId() <= 0) {
            throw new IllegalArgumentException("O animal deve estar vinculado a um cliente.");
        }
        if (raca == null || raca.getId() <= 0) {
            throw new IllegalArgumentException("O animal deve possuir uma raça cadastrada.");
        }
        if (dataNascimento != null && dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de nascimento não pode ser futura.");
        }
    }

    /** Idade calculada a partir da data de nascimento, ex.: "2 anos e 3 meses". */
    public String getIdade() {
        if (dataNascimento == null) {
            return "-";
        }
        Period p = Period.between(dataNascimento, LocalDate.now());
        String meses = p.getMonths() + (p.getMonths() == 1 ? " mês" : " meses");
        if (p.getYears() == 0) {
            return meses;
        }
        String anos = p.getYears() + (p.getYears() == 1 ? " ano" : " anos");
        return p.getMonths() == 0 ? anos : anos + " e " + meses;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome == null ? null : nome.trim(); }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate d) { this.dataNascimento = d; }
    public char getSexo() { return sexo; }
    public void setSexo(char sexo) { this.sexo = Character.toUpperCase(sexo); }
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Raca getRaca() { return raca; }
    public void setRaca(Raca raca) { this.raca = raca; }
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
    public LocalDateTime getDataUltimaAlteracao() { return dataUltimaAlteracao; }
    public void setDataUltimaAlteracao(LocalDateTime d) { this.dataUltimaAlteracao = d; }

    @Override
    public String toString() {
        return nome;
    }
}
