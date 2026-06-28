package org.tango.solucionador;

import org.tango.modelo.*;
import org.tango.validador.Validador;

/**
 * Solucionador usando Backtracking com podas
 *
 * Estratégia:
 * 1. Preenche o tabuleiro célula por célula
 * 2. Aplica podas (validação de regras) após cada atribuição
 * 3. Se uma atribuição viola uma regra, faz backtracking
 *
 * @author Equipe
 * @version 1.0
 */
public class SolucionadorBacktracking {
    private Tabuleiro tabuleiro;
    private Validador validador;
    private long nosVisitados;
    private long podasRealizadas;
    private int solucoesEncontradas;

    public SolucionadorBacktracking(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
        this.validador = new Validador(tabuleiro);
        this.nosVisitados = 0;
        this.podasRealizadas = 0;
        this.solucoesEncontradas = 0;
    }

    /**
     * Método principal para resolver o tabuleiro
     * @return true se encontrou uma solução
     */
    public boolean resolver() {
        nosVisitados = 0;
        podasRealizadas = 0;
        solucoesEncontradas = 0;
        return resolverRecursivo(0, 0);
    }

    /**
     * Função recursiva principal do Backtracking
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
            if (validador.validarCompleto()) {
                solucoesEncontradas++;
                return true;
            }
            return false;
        }

        // Calcula próxima posição (ordem de varredura: linha a linha)
        int proximaLinha = (coluna + 1 >= tamanho) ? linha + 1 : linha;
        int proximaColuna = (coluna + 1 >= tamanho) ? 0 : coluna + 1;

        // Se a célula já está fixa, pula para a próxima
        if (tabuleiro.isFixa(linha, coluna)) {
            return resolverRecursivo(proximaLinha, proximaColuna);
        }

        // Tenta colocar Sol (0) e Lua (1)
        for (int valor = Constantes.SOL; valor <= Constantes.LUA; valor++) {
            // Atribui um valor
            tabuleiro.setValor(linha, coluna, valor);

            // PODA: Verifica as regras do Tango
            if (validador.validarCelula(linha, coluna)) {
                // Se válido, continua a busca
                if (resolverRecursivo(proximaLinha, proximaColuna)) {
                    return true;
                }
            } else {
                podasRealizadas++; // Contabiliza poda
            }

            // BACKTRACKING: Desfaz a atribuição
            tabuleiro.setValor(linha, coluna, Constantes.VAZIO);
        }

        return false;
    }

    /**
     * Método para encontrar todas as soluções (opcional)
     * @return Número de soluções encontradas
     */
    public int encontrarTodasSolucoes() {
        nosVisitados = 0;
        podasRealizadas = 0;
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
            if (validador.validarCelula(linha, coluna)) {
                encontrarTodasSolucoesRec(proximaLinha, proximaColuna);
            } else {
                podasRealizadas++;
            }
            tabuleiro.setValor(linha, coluna, Constantes.VAZIO);
        }
    }

    // Getters para análise
    public long getNosVisitados() { return nosVisitados; }
    public long getPodasRealizadas() { return podasRealizadas; }
    public int getSolucoesEncontradas() { return solucoesEncontradas; }
}