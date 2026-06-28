package org.tango.modelo;


public class Celula {
    private int valor;
    private boolean fixa;

    /**
     * Construtor padrão - célula vazia e não fixa
     */
    public Celula() {
        this.valor = org.tango.modelo.Constantes.VAZIO;
        this.fixa = false;
    }

    /**
     * Construtor com valor inicial
     * @param valor Valor da célula (SOL, LUA ou VAZIO)
     */
    public Celula(int valor) {
        this.valor = valor;
        this.fixa = (valor != org.tango.modelo.Constantes.VAZIO);
    }

    /**
     * Obtém o valor da célula
     * @return Valor da célula
     */
    public int getValor() {
        return valor;
    }

    /**
     * Define o valor da célula (apenas se não for fixa)
     * @param valor Novo valor
     */
    public void setValor(int valor) {
        if (!fixa) {
            this.valor = valor;
        }
    }

    /**
     * Verifica se a célula é fixa
     * @return true se for fixa
     */
    public boolean isFixa() {
        return fixa;
    }

    /**
     * Define se a célula é fixa
     * @param fixa true para fixa
     */
    public void setFixa(boolean fixa) {
        this.fixa = fixa;
    }

    /**
     * Verifica se a célula está vazia
     * @return true se estiver vazia
     */
    public boolean isVazia() {
        return valor == org.tango.modelo.Constantes.VAZIO;
    }

    /**
     * Retorna o símbolo para exibição da célula
     * @return Caractere representando a célula
     */
    public char getSimbolo() {
        if (valor == org.tango.modelo.Constantes.VAZIO) return org.tango.modelo.Constantes.SIMBOLO_VAZIO;
        if (valor == org.tango.modelo.Constantes.SOL) return org.tango.modelo.Constantes.SIMBOLO_SOL;
        return org.tango.modelo.Constantes.SIMBOLO_LUA;
    }

    /**
     * Retorna o símbolo ASCII para exibição em texto puro
     * @return Caractere ASCII representando a célula
     */
    public char getSimboloAscii() {
        if (valor == org.tango.modelo.Constantes.VAZIO) return org.tango.modelo.Constantes.ASCII_VAZIO;
        if (valor == org.tango.modelo.Constantes.SOL) return org.tango.modelo.Constantes.ASCII_SOL;
        return org.tango.modelo.Constantes.ASCII_LUA;
    }

    @Override
    public String toString() {
        return String.valueOf(getSimbolo());
    }
}