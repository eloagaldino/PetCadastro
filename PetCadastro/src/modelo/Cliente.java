package modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Cliente {

    private int id;
    private String nome;
    private String cpf;
    private LocalDate dataNascimento;
    private String telefone;
    private String endereco;
    private String bairro;
    private String cidade;
    private String estado;
    private String cep;
    private boolean status = true; // padrão = ativo
    private LocalDateTime dataUltimaAlteracao;

    public Cliente() {
    }

    /** Aplica as regras de negócio do cadastro de cliente. */
    public void validar() {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório.");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("O CPF é obrigatório.");
        }
        if (!ValidadorCPF.isValido(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        if (estado != null && !estado.isBlank() && !estado.matches("[A-Za-z]{2}")) {
            throw new IllegalArgumentException("O estado deve ser a sigla da UF (2 letras).");
        }
        if (dataNascimento != null && dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data de nascimento não pode ser futura.");
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome == null ? null : nome.trim(); }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = ValidadorCPF.somenteDigitos(cpf); }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getBairro() { return bairro; }
    public void setBairro(String bairro) { this.bairro = bairro; }
    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado == null ? null : estado.trim().toUpperCase(); }
    public String getCep() { return cep; }
    public void setCep(String cep) { this.cep = cep == null ? null : cep.replaceAll("\\D", ""); }
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
    public LocalDateTime getDataUltimaAlteracao() { return dataUltimaAlteracao; }
    public void setDataUltimaAlteracao(LocalDateTime d) { this.dataUltimaAlteracao = d; }

    @Override
    public String toString() {
        return nome + " (" + ValidadorCPF.formatar(cpf) + ")";
    }
}
