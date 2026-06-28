package org.tango.modelo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Tabuleiro implements Cloneable {
    private int tamanho;
    private Celula[][] celulas;
    private List<Restricao> restricoes;
    private List<Restricao> restricoesHorizontais;
    private List<Restricao> restricoesVerticais;

    public Tabuleiro(int tamanho) {
        inicializar(tamanho);
    }

    public Tabuleiro(String arquivo) throws IOException {
        this.restricoes = new ArrayList<>();
        this.restricoesHorizontais = new ArrayList<>();
        this.restricoesVerticais = new ArrayList<>();
        lerArquivo(arquivo);
    }

    private void inicializar(int tamanho) {
        this.tamanho = tamanho;
        this.celulas = new Celula[tamanho][tamanho];
        this.restricoes = new ArrayList<>();
        this.restricoesHorizontais = new ArrayList<>();
        this.restricoesVerticais = new ArrayList<>();

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                celulas[i][j] = new Celula();
            }
        }
    }

    /**
     * Lê o tabuleiro de arquivo externo ou de src/main/resources.
     * Funciona no IntelliJ, no Gradle e no JAR.
     */
    private void lerArquivo(String arquivo) throws IOException {
        try (BufferedReader br = abrirArquivo(arquivo)) {
            String linha = proximaLinhaUtil(br);
            if (linha == null) {
                throw new IOException("Arquivo vazio: " + arquivo);
            }

            int tamanhoLido = Integer.parseInt(linha.trim());
            inicializar(tamanhoLido);

            for (int i = 0; i < tamanho; i++) {
                linha = proximaLinhaUtil(br);
                if (linha == null) {
                    throw new IOException("Arquivo incompleto. Esperadas " + tamanho + " linhas de tabuleiro.");
                }
                lerLinhaDoTabuleiro(i, linha);
            }

            lerRestricoesExtras(br);
        }
    }

    private BufferedReader abrirArquivo(String arquivo) throws FileNotFoundException {
        List<String> tentativas = new ArrayList<>();
        tentativas.add(arquivo);
        if (!arquivo.startsWith("entrada/")) {
            tentativas.add("entrada/" + arquivo);
        }
        tentativas.add("src/main/resources/" + arquivo);
        if (!arquivo.startsWith("entrada/")) {
            tentativas.add("src/main/resources/entrada/" + arquivo);
        }

        for (String caminho : tentativas) {
            File f = new File(caminho);
            if (f.exists() && f.isFile()) {
                return new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8));
            }
        }

        ClassLoader classLoader = getClass().getClassLoader();
        for (String caminho : tentativas) {
            InputStream is = classLoader.getResourceAsStream(caminho);
            if (is != null) {
                return new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
            }
        }

        throw new FileNotFoundException("Arquivo não encontrado: " + arquivo
                + " | Diretório atual: " + new File(".").getAbsolutePath());
    }

    private String proximaLinhaUtil(BufferedReader br) throws IOException {
        String linha;
        while ((linha = br.readLine()) != null) {
            linha = linha.trim();
            if (!linha.isEmpty() && !linha.startsWith("#")) {
                return linha;
            }
        }
        return null;
    }

    /**
     * Aceita formatos como:
     * S . . L
     * S . = L
     * S . x L
     * S.=L
     */
    private void lerLinhaDoTabuleiro(int linhaIndice, String linha) {
        String[] partes = linha.trim().split("\\s+");
        int colunaAtual = 0;

        for (String tokenOriginal : partes) {
            for (int k = 0; k < tokenOriginal.length() && colunaAtual < tamanho; k++) {
                char token = normalizarToken(tokenOriginal.charAt(k));

                if (token == '.' || token == '_') {
                    colunaAtual++;
                } else if (token == 'S' || token == '0') {
                    definirCelulaFixa(linhaIndice, colunaAtual, Constantes.SOL);
                    colunaAtual++;
                } else if (token == 'L' || token == '1') {
                    definirCelulaFixa(linhaIndice, colunaAtual, Constantes.LUA);
                    colunaAtual++;
                } else if (token == Constantes.IGUALDADE || token == Constantes.OPOSICAO) {
                    if (colunaAtual > 0 && colunaAtual < tamanho) {
                        adicionarRestricao(linhaIndice, colunaAtual - 1, token, true);
                    }
                }
            }
        }
    }

    /**
     * Leitura opcional de restrições em linhas posteriores.
     * Formatos aceitos:
     * H 0 1 =      ou H;0;1;=
     * V 2 3 x      ou V;2;3;x
     */
    private void lerRestricoesExtras(BufferedReader br) throws IOException {
        String linha;
        while ((linha = br.readLine()) != null) {
            linha = linha.trim();
            if (linha.isEmpty() || linha.startsWith("#")) continue;

            String[] partes = linha.replace(";", " ").replace(",", " ").trim().split("\\s+");
            if (partes.length < 4) continue;

            String direcao = partes[0].toUpperCase(Locale.ROOT);
            if (!direcao.equals("H") && !direcao.equals("V")) continue;

            try {
                int l = Integer.parseInt(partes[1]);
                int c = Integer.parseInt(partes[2]);
                char tipo = normalizarToken(partes[3].charAt(0));
                if (tipo == Constantes.IGUALDADE || tipo == Constantes.OPOSICAO) {
                    adicionarRestricao(l, c, tipo, direcao.equals("H"));
                }
            } catch (NumberFormatException ignored) {
                // Ignora linhas fora do formato esperado.
            }
        }
    }

    private char normalizarToken(char c) {
        if (c == 'x' || c == 'X' || c == '*' || c == '×') return Constantes.OPOSICAO;
        return Character.toUpperCase(c);
    }

    private void definirCelulaFixa(int linha, int coluna, int valor) {
        if (linha >= 0 && linha < tamanho && coluna >= 0 && coluna < tamanho) {
            celulas[linha][coluna].setFixa(false);
            celulas[linha][coluna].setValor(valor);
            celulas[linha][coluna].setFixa(true);
        }
    }

    public int getTamanho() { return tamanho; }

    public Celula getCelula(int linha, int coluna) {
        if (linha < 0 || linha >= tamanho || coluna < 0 || coluna >= tamanho) return null;
        return celulas[linha][coluna];
    }

    public void setValor(int linha, int coluna, int valor) {
        Celula celula = getCelula(linha, coluna);
        if (celula != null && !celula.isFixa()) celula.setValor(valor);
    }

    public void setValorForcado(int linha, int coluna, int valor) {
        Celula celula = getCelula(linha, coluna);
        if (celula != null) {
            celula.setFixa(false);
            celula.setValor(valor);
            celula.setFixa(true);
        }
    }

    public int getValor(int linha, int coluna) {
        Celula celula = getCelula(linha, coluna);
        return celula != null ? celula.getValor() : Constantes.VAZIO;
    }

    public boolean isVazia(int linha, int coluna) {
        Celula celula = getCelula(linha, coluna);
        return celula != null && celula.isVazia();
    }

    public boolean isFixa(int linha, int coluna) {
        Celula celula = getCelula(linha, coluna);
        return celula != null && celula.isFixa();
    }

    public List<Restricao> getRestricoes() { return restricoes; }
    public List<Restricao> getRestricoesHorizontais() { return restricoesHorizontais; }
    public List<Restricao> getRestricoesVerticais() { return restricoesVerticais; }

    public void adicionarRestricao(int linha, int coluna, char tipo, boolean horizontal) {
        tipo = normalizarToken(tipo);
        if (tipo != Constantes.IGUALDADE && tipo != Constantes.OPOSICAO) return;
        if (linha < 0 || linha >= tamanho || coluna < 0 || coluna >= tamanho) return;
        if (horizontal && coluna >= tamanho - 1) return;
        if (!horizontal && linha >= tamanho - 1) return;

        Restricao restricao = new Restricao(linha, coluna, tipo, horizontal);
        restricoes.add(restricao);
        if (horizontal) restricoesHorizontais.add(restricao);
        else restricoesVerticais.add(restricao);
    }

    @Override
    public Tabuleiro clone() {
        Tabuleiro clone = new Tabuleiro(tamanho);
        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                clone.celulas[i][j] = new Celula(this.celulas[i][j].getValor());
                clone.celulas[i][j].setFixa(this.celulas[i][j].isFixa());
            }
        }
        for (Restricao r : restricoes) {
            clone.adicionarRestricao(r.getLinha(), r.getColuna(), r.getTipo(), r.isHorizontal());
        }
        return clone;
    }

    public void imprimir() {
        imprimirBorda();
        for (int i = 0; i < tamanho; i++) {
            System.out.printf("%2d| ", i);
            for (int j = 0; j < tamanho; j++) {
                System.out.print(celulas[i][j].getSimbolo() + "  ");
            }
            System.out.println("|");
        }
        imprimirBorda();
    }

    public void imprimirComRestricoes() {
        System.out.println("Tabuleiro " + tamanho + "x" + tamanho + " (com restrições):");
        System.out.print("   ");
        for (int j = 0; j < tamanho; j++) System.out.printf("%2d ", j);
        System.out.println();
        imprimirBorda();

        for (int i = 0; i < tamanho; i++) {
            System.out.printf("%2d| ", i);
            for (int j = 0; j < tamanho; j++) {
                System.out.print(celulas[i][j].getSimboloAscii() + " ");
                if (j < tamanho - 1) {
                    char r = getRestricaoHorizontal(i, j);
                    System.out.print((r != Constantes.SEM_RESTRICAO ? r + " " : "  "));
                }
            }
            System.out.println("|");

            if (i < tamanho - 1) {
                System.out.print("   ");
                for (int j = 0; j < tamanho; j++) {
                    char r = getRestricaoVertical(i, j);
                    System.out.print((r != Constantes.SEM_RESTRICAO ? r : ' ') + "   ");
                }
                System.out.println();
            }
        }
        imprimirBorda();
    }

    public void imprimirAscii() {
        System.out.println("Tabuleiro " + tamanho + "x" + tamanho + ":");
        imprimirComRestricoes();
    }

    private void imprimirBorda() {
        System.out.print("  +");
        for (int j = 0; j < tamanho; j++) System.out.print("----");
        System.out.println("+");
    }

    private char getRestricaoHorizontal(int linha, int coluna) {
        for (Restricao r : restricoesHorizontais) {
            if (r.getLinha() == linha && r.getColuna() == coluna) return r.getTipo();
        }
        return Constantes.SEM_RESTRICAO;
    }

    private char getRestricaoVertical(int linha, int coluna) {
        for (Restricao r : restricoesVerticais) {
            if (r.getLinha() == linha && r.getColuna() == coluna) return r.getTipo();
        }
        return Constantes.SEM_RESTRICAO;
    }
}
