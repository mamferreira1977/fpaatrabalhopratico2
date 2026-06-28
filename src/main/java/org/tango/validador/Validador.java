package org.tango.validador;

import org.tango.modelo.*;


public class Validador {
    private Tabuleiro tabuleiro;
    private int tamanho;

    public Validador(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
        this.tamanho = tabuleiro.getTamanho();
    }

    /**
     * Valida todas as regras para uma célula específica
     * Esta é a principal função de poda utilizada pelo Backtracking
     *
     * @param linha Linha da célula
     * @param coluna Coluna da célula
     * @return true se a célula respeita todas as regras
     */
    public boolean validarCelula(int linha, int coluna) {
        if (tabuleiro.isVazia(linha, coluna)) {
            return true;
        }

        // Aplica todas as regras de poda
        return validarAdjacencia(linha, coluna) &&
                validarEquilibrioParcial(linha, coluna) &&
                validarRestricoes(linha, coluna);
    }

    /**
     * REGRA 2: Valida o limite de adjacência
     * Não permite mais que 2 símbolos iguais consecutivos
     */
    public boolean validarAdjacencia(int linha, int coluna) {
        int valor = tabuleiro.getValor(linha, coluna);
        if (valor == Constantes.VAZIO) return true;

        // Verifica horizontal
        int contagemH = 1;
        // Conta para esquerda
        for (int j = coluna - 1; j >= 0 && j >= coluna - 2; j--) {
            if (tabuleiro.getValor(linha, j) == valor) contagemH++;
            else break;
        }
        // Conta para direita
        for (int j = coluna + 1; j < tamanho && j <= coluna + 2; j++) {
            if (tabuleiro.getValor(linha, j) == valor) contagemH++;
            else break;
        }
        if (contagemH > 2) return false;

        // Verifica vertical
        int contagemV = 1;
        // Conta para cima
        for (int i = linha - 1; i >= 0 && i >= linha - 2; i--) {
            if (tabuleiro.getValor(i, coluna) == valor) contagemV++;
            else break;
        }
        // Conta para baixo
        for (int i = linha + 1; i < tamanho && i <= linha + 2; i++) {
            if (tabuleiro.getValor(i, coluna) == valor) contagemV++;
            else break;
        }
        if (contagemV > 2) return false;

        return true;
    }

    /**
     * REGRA 3: Valida o equilíbrio parcial
     * Não permite que uma linha ou coluna tenha mais da metade de um símbolo
     */
    public boolean validarEquilibrioParcial(int linha, int coluna) {
        int maximoPermitido = tamanho / 2;

        // Verifica linha
        int contagemSol = 0, contagemLua = 0;
        for (int j = 0; j < tamanho; j++) {
            int valor = tabuleiro.getValor(linha, j);
            if (valor == Constantes.SOL) contagemSol++;
            else if (valor == Constantes.LUA) contagemLua++;
        }
        if (contagemSol > maximoPermitido || contagemLua > maximoPermitido) return false;

        // Verifica coluna
        contagemSol = 0;
        contagemLua = 0;
        for (int i = 0; i < tamanho; i++) {
            int valor = tabuleiro.getValor(i, coluna);
            if (valor == Constantes.SOL) contagemSol++;
            else if (valor == Constantes.LUA) contagemLua++;
        }
        if (contagemSol > maximoPermitido || contagemLua > maximoPermitido) return false;

        return true;
    }

    /**
     * REGRAS 4 e 5: Valida as restrições de igualdade (=) e oposição (×)
     */
    public boolean validarRestricoes(int linha, int coluna) {
        int valor = tabuleiro.getValor(linha, coluna);
        if (valor == Constantes.VAZIO) return true;

        // Verifica restrições horizontais
        for (Restricao r : tabuleiro.getRestricoesHorizontais()) {
            if (r.getLinha() == linha) {
                if (r.getColuna() == coluna) {
                    // Restrição à direita
                    int vizinho = tabuleiro.getValor(linha, coluna + 1);
                    if (!r.validarPar(valor, vizinho)) return false;
                } else if (r.getColuna() == coluna - 1) {
                    // Restrição à esquerda
                    int vizinho = tabuleiro.getValor(linha, coluna - 1);
                    if (!r.validarPar(valor, vizinho)) return false;
                }
            }
        }

        // Verifica restrições verticais
        for (Restricao r : tabuleiro.getRestricoesVerticais()) {
            if (r.getColuna() == coluna) {
                if (r.getLinha() == linha) {
                    // Restrição abaixo
                    int vizinho = tabuleiro.getValor(linha + 1, coluna);
                    if (!r.validarPar(valor, vizinho)) return false;
                } else if (r.getLinha() == linha - 1) {
                    // Restrição acima
                    int vizinho = tabuleiro.getValor(linha - 1, coluna);
                    if (!r.validarPar(valor, vizinho)) return false;
                }
            }
        }

        return true;
    }

    /**
     * Valida o tabuleiro completo (todas as regras)
     * Utilizado pela Força Bruta e ao final do Backtracking
     *
     * @return true se o tabuleiro é uma solução válida
     */
    public boolean validarCompleto() {
        // Verifica cada célula
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro.isVazia(i, j)) return false; // REGRA 1
                if (!validarAdjacencia(i, j)) return false; // REGRA 2
                if (!validarRestricoes(i, j)) return false; // REGRAS 4 e 5
            }
        }

        // Verifica equilíbrio completo (REGRA 3)
        int maximoPermitido = tamanho / 2;

        // Verifica linhas
        for (int i = 0; i < tamanho; i++) {
            int contagemSol = 0, contagemLua = 0;
            for (int j = 0; j < tamanho; j++) {
                if (tabuleiro.getValor(i, j) == Constantes.SOL) contagemSol++;
                else contagemLua++;
            }
            if (contagemSol != maximoPermitido || contagemLua != maximoPermitido) return false;
        }

        // Verifica colunas
        for (int j = 0; j < tamanho; j++) {
            int contagemSol = 0, contagemLua = 0;
            for (int i = 0; i < tamanho; i++) {
                if (tabuleiro.getValor(i, j) == Constantes.SOL) contagemSol++;
                else contagemLua++;
            }
            if (contagemSol != maximoPermitido || contagemLua != maximoPermitido) return false;
        }

        return true;
    }
}