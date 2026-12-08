package br.edu.estacionamento.model;

import jakarta.persistence.*;

@Entity
@Table(name = "estacionamentos")
public class Estacionamento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false) private int quantidadeCarros;
    @Column(nullable = false) private int quantidadeMotos;
    @Column(nullable = false) private int quantidadePcd;

    public Estacionamento() {}
    public Estacionamento(String nome, int carros, int motos, int pcd) {
        this.nome = nome; this.quantidadeCarros = carros;
        this.quantidadeMotos = motos; this.quantidadePcd = pcd;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getQuantidadeCarros() { return quantidadeCarros; }
    public void setQuantidadeCarros(int v) { this.quantidadeCarros = v; }
    public int getQuantidadeMotos() { return quantidadeMotos; }
    public void setQuantidadeMotos(int v) { this.quantidadeMotos = v; }
    public int getQuantidadePcd() { return quantidadePcd; }
    public void setQuantidadePcd(int v) { this.quantidadePcd = v; }
    public int getTotalVagas() { return quantidadeCarros + quantidadeMotos + quantidadePcd; }
}
