package br.edu.ifpb.model;

public class TipoPontuacao {

    private String tipo;
    private double valor;

    public TipoPontuacao() {
    }

    public TipoPontuacao(String tipo, double valor) {
        this.tipo = tipo;
        this.valor = valor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }
}
