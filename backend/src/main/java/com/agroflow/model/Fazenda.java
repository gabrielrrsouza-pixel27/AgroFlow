package com.agroflow.model;

public class Fazenda {

    private long id;
    private String nome;
    private String cidade;
    private String estado;
    private double areaTotal;


    // todo 1: cruar o construtor

    public Fazenda(long id, String nome, String cidade, String estado, double areaTotal) {
        this.id = id;
        this.nome = nome;
        this.cidade = cidade;
        this.estado = estado;
        this.areaTotal = areaTotal;
    }

    // todo 2: criar os getters e setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getAreaTotal() {
        return areaTotal;
    }

    public void setAreaTotal(double areaTotal) {
        this.areaTotal = areaTotal;
    }
}
