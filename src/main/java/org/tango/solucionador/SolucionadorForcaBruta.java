package org.tango.solucionador;

import org.tango.modelo.*;
import org.tango.validador.Validador;


public class SolucionadorForcaBruta {
    private Tabuleiro tabuleiro;
    private Validador validador;
    private long nosVisitados;
    private int solucoesEncontradas;

    public SolucionadorForcaBruta(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
        this.validador = new Validador(tabuleiro);
        this.nosVisitados = 0;
        this.solucoesEncontradas = 0;
    }

    /**
     * Método principal para resolver o tabuleiro
     * @return true se encontrou uma solução
     */
    public boolean resolver() {
        nosVisitados = 0;
        solucoesEncontradas = 0;
        return resolverRecursivo(0, 0);
    }

    /**
     * Função recursiva da Força Bruta
     * Gera todas as combinações possíveis
     *
     * @param linha Linha atual
     * @param coluna Coluna atual
     * @return true se encontrou solução
     */
    private boolean resolverRecursivo(int linha, int coluna) {
        nosVisitados++;
        int tamanho = tabuleiro.getTamanho();

        // CONDIÇÃO DE PARADA: completou todas as linhas
        if (linha >= tamanho) {
            // VALIDAÇÃO APENAS NO FINAL
            if (validador.validarCompleto()) {
                solucoesEncontradas++;
                return true;
            }
            return false;
        }

        // Calcula próxima posição
        int proximaLinha = (coluna + 1 >= tamanho) ? linha + 1 : linha;
        int proximaColuna = (coluna + 1 >= tamanho) ? 0 : coluna + 1;

        // Se a célula já está fixa, pula para a próxima
        if (tabuleiro.isFixa(linha, coluna)) {
            return resolverRecursivo(proximaLinha, proximaColuna);
        }

        // FORÇA BRUTA: tenta todas as combinações
        for (int valor = Constantes.SOL; valor <= Constantes.LUA; valor++) {
            tabuleiro.setValor(linha, coluna, valor);
            if (resolverRecursivo(proximaLinha, proximaColuna)) {
                return true;
            }
            tabuleiro.setValor(linha, coluna, Constantes.VAZIO);
        }

        return false;
    }

    /**
     * Método para encontrar todas as soluções
     * @return Número de soluções encontradas
     */
    public int encontrarTodasSolucoes() {
        nosVisitados = 0;
        solucoesEncontradas = 0;
        encontrarTodasSolucoesRec(0, 0);
        return solucoesEncontradas;
    }

    private void encontrarTodasSolucoesRec(int linha, int coluna) {
        nosVisitados++;
        int tamanho = tabuleiro.getTamanho();

        if (linha >= tamanho) {
            if (validador.validarCompleto()) {
                solucoesEncontradas++;
            }
            return;
        }

        int proximaLinha = (coluna + 1 >= tamanho) ? linha + 1 : linha;
        int proximaColuna = (coluna + 1 >= tamanho) ? 0 : coluna + 1;

        if (tabuleiro.isFixa(linha, coluna)) {
            encontrarTodasSolucoesRec(proximaLinha, proximaColuna);
            return;
        }

        for (int valor = Constantes.SOL; valor <= Constantes.LUA; valor++) {
            tabuleiro.setValor(linha, coluna, valor);
            encontrarTodasSolucoesRec(proximaLinha, proximaColuna);
            tabuleiro.setValor(linha, coluna, Constantes.VAZIO);
        }
    }

    // Getters para análise
    public long getNosVisitados() { return nosVisitados; }
    public int getSolucoesEncontradas() { return solucoesEncontradas; }
}