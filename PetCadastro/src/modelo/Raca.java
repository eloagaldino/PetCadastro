package modelo;

import java.time.LocalDateTime;

public class Raca {

    public static final String CACHORRO = "Cachorro";
    public static final String GATO = "Gato";

    private int id;
    private String nome;
    private String tipoAnimal;
    private boolean status = true;
    private LocalDateTime dataUltimaAlteracao;

    public Raca() {
    }

    public void validar() {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da raça é obrigatório.");
        }
        if (!CACHORRO.equals(tipoAnimal) && !GATO.equals(tipoAnimal)) {
            throw new IllegalArgumentException("O tipo do animal deve ser \"Cachorro\" ou \"Gato\".");
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome == null ? null : nome.trim(); }
    public String getTipoAnimal() { return tipoAnimal; }
    public void setTipoAnimal(String tipoAnimal) { this.tipoAnimal = tipoAnimal; }
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
    public LocalDateTime getDataUltimaAlteracao() { return dataUltimaAlteracao; }
    public void setDataUltimaAlteracao(LocalDateTime d) { this.dataUltimaAlteracao = d; }

    @Override
    public String toString() {
        return nome + " - " + tipoAnimal;
    }
}
