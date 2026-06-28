package org.tango.modelo;

public class Restricao {
    private final int linha;
    private final int coluna;
    private final char tipo;
    private final boolean horizontal;

    public Restricao(int linha, int coluna, char tipo, boolean horizontal) {
        this.linha = linha;
        this.coluna = coluna;
        this.tipo = normalizarTipo(tipo);
        this.horizontal = horizontal;
    }

    private char normalizarTipo(char tipo) {
        if (tipo == 'x' || tipo == 'X' || tipo == '*' || tipo == '×') return Constantes.OPOSICAO;
        return tipo;
    }

    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }
    public char getTipo() { return tipo; }
    public boolean isHorizontal() { return horizontal; }
    public boolean isVertical() { return !horizontal; }
    public boolean isIgualdade() { return tipo == Constantes.IGUALDADE; }
    public boolean isOposicao() { return tipo == Constantes.OPOSICAO; }

    public boolean validarPar(int valor1, int valor2) {
        if (valor1 == Constantes.VAZIO || valor2 == Constantes.VAZIO) return true;
        if (isIgualdade()) return valor1 == valor2;
        if (isOposicao()) return valor1 != valor2;
        return true;
    }

    @Override
    public String toString() { return String.valueOf(tipo); }
}
