package org.tango;

import org.tango.modelo.Tabuleiro;
import org.tango.modelo.*;
import org.tango.solucionador.*;
import org.tango.validador.Validador;
import java.io.*;
import java.util.Scanner;


public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            exibirCabecalho();

            // Seleciona o arquivo de entrada
            String arquivo = selecionarArquivo(scanner);
            if (arquivo == null) return;

            // Carrega o tabuleiro
            Tabuleiro tabuleiroOriginal = new Tabuleiro(arquivo);

            System.out.println("\n📋 TABULEIRO INICIAL:");
            tabuleiroOriginal.imprimirComRestricoes();

            // ===== BACKTRACKING =====
            System.out.println("\n" + "=".repeat(60));
            System.out.println("🔍 RESOLVENDO COM BACKTRACKING");
            System.out.println("=".repeat(60));

            Tabuleiro tabuleiroBT = tabuleiroOriginal.clone();
            SolucionadorBacktracking solverBT = new SolucionadorBacktracking(tabuleiroBT);

            long inicioBT = System.currentTimeMillis();
            boolean encontrouBT = solverBT.resolver();
            long fimBT = System.currentTimeMillis();

            if (encontrouBT) {
                System.out.println("\n✅ SOLUÇÃO ENCONTRADA!");
                System.out.println("\n📋 TABULEIRO RESOLVIDO:");
                tabuleiroBT.imprimirComRestricoes();

                System.out.println("\n📊 ESTATÍSTICAS DO BACKTRACKING:");
                System.out.println("   • Nós visitados: " + solverBT.getNosVisitados());
                System.out.println("   • Podas realizadas: " + solverBT.getPodasRealizadas());
                System.out.println("   • Tempo de execução: " + (fimBT - inicioBT) + " ms");
                System.out.println("   • Soluções encontradas: " + solverBT.getSolucoesEncontradas());

                // Verifica a solução
                Validador validador = new Validador(tabuleiroBT);
                if (validador.validarCompleto()) {
                    System.out.println("   ✅ Tabuleiro validado com sucesso!");
                }

                // Análise de eficiência
                int totalCelulas = tabuleiroBT.getTamanho() * tabuleiroBT.getTamanho();
                double espacoBusca = Math.pow(2, totalCelulas);
                System.out.println("\n📈 ANÁLISE DE EFICIÊNCIA:");
                System.out.println("   • Total de células: " + totalCelulas);
                System.out.println("   • Espaço de busca total: 2^" + totalCelulas + " = " + String.format("%.2e", espacoBusca));
                System.out.println("   • Nós explorados: " + solverBT.getNosVisitados() +
                        " (" + String.format("%.6f", (solverBT.getNosVisitados() / espacoBusca * 100)) + "% do espaço total)");
            } else {
                System.out.println("\n❌ Nenhuma solução encontrada.");
            }

            // ===== FORÇA BRUTA =====
            if (tabuleiroOriginal.getTamanho() <= 4) {
                System.out.println("\n" + "=".repeat(60));
                System.out.println("🔍 RESOLVENDO COM FORÇA BRUTA");
                System.out.println("=".repeat(60));

                Tabuleiro tabuleiroFB = tabuleiroOriginal.clone();
                SolucionadorForcaBruta solverFB = new SolucionadorForcaBruta(tabuleiroFB);

                long inicioFB = System.currentTimeMillis();
                boolean encontrouFB = solverFB.resolver();
                long fimFB = System.currentTimeMillis();

                if (encontrouFB) {
                    System.out.println("\n✅ SOLUÇÃO ENCONTRADA!");
                    System.out.println("\n📊 ESTATÍSTICAS DA FORÇA BRUTA:");
                    System.out.println("   • Nós visitados: " + solverFB.getNosVisitados());
                    System.out.println("   • Tempo de execução: " + (fimFB - inicioFB) + " ms");
                    System.out.println("   • Soluções encontradas: " + solverFB.getSolucoesEncontradas());
                } else {
                    System.out.println("\n❌ Nenhuma solução encontrada.");
                }
            } else {
                System.out.println("\n" + "=".repeat(60));
                System.out.println("⚠️  FORÇA BRUTA NÃO EXECUTADA");
                System.out.println("=".repeat(60));
                System.out.println("   Motivo: Tabuleiro muito grande (6x6 ou 8x8)");
                System.out.println("   Complexidade: O(2^" + (tabuleiroOriginal.getTamanho() * tabuleiroOriginal.getTamanho()) + ")");
                System.out.println("   Inviável para execução prática.");
            }

            exibirRodape();

        } catch (FileNotFoundException e) {
            System.err.println("\n❌ ERRO: Arquivo não encontrado!");
            System.err.println("   Verifique se o arquivo existe no diretório 'entrada/'");
            System.err.println("   Caminho atual: " + new File(".").getAbsolutePath());
        } catch (IOException e) {
            System.err.println("\n❌ ERRO ao ler o arquivo: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("\n❌ ERRO: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private static void exibirCabecalho() {
        System.out.println("╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    QUEBRA-CABEÇA TANGO                        ║");
        System.out.println("║        Resolução por Força Bruta e Backtracking               ║");
        System.out.println("║         Fundamentos de Projeto e Análise de Algoritmos        ║");
        System.out.println("╚════════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void exibirRodape() {
        System.out.println("\n" + "═".repeat(60));
        System.out.println("🏁 Fim da execução!");
    }

    private static String selecionarArquivo(Scanner scanner) {
        System.out.println("📁 ARQUIVOS DE ENTRADA DISPONÍVEIS:");
        System.out.println("   1 - tabuleiro_4x4.txt");
        System.out.println("   2 - tabuleiro_4x4_restricoes.txt");
        System.out.println("   3 - tabuleiro_6x6.txt");
        System.out.println("   4 - tabuleiro_6x6_restricoes.txt");
        System.out.println("   5 - tabuleiro_6x6_dificil.txt");
        System.out.println("   6 - tabuleiro_8x8.txt");
        System.out.println("   7 - tabuleiro_8x8_restricoes.txt");
        System.out.println("   0 - Sair");
        System.out.print("\nEscolha uma opção: ");

        int opcao = scanner.nextInt();
        scanner.nextLine();

        String arquivo = "";
        switch (opcao) {
            case 1: arquivo = "entrada/tabuleiro_4x4.txt"; break;
            case 2: arquivo = "entrada/tabuleiro_4x4_restricoes.txt"; break;
            case 3: arquivo = "entrada/tabuleiro_6x6.txt"; break;
            case 4: arquivo = "entrada/tabuleiro_6x6_restricoes.txt"; break;
            case 5: arquivo = "entrada/tabuleiro_6x6_dificil.txt"; break;
            case 6: arquivo = "entrada/tabuleiro_8x8.txt"; break;
            case 7: arquivo = "entrada/tabuleiro_8x8_restricoes.txt"; break;
            case 0:
                System.out.println("Saindo...");
                return null;
            default:
                System.out.println("Opção inválida!");
                return null;
        }

        System.out.println("\n📂 Carregando arquivo: " + arquivo);
        return arquivo;
    }
}
