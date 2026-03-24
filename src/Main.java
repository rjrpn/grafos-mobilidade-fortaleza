import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.out.println("Uso: java Main <arquivo_entrada> <vertice_s> <vertice_t>");
            System.out.println("  arquivo_entrada: caminho do arquivo com o grafo");
            System.out.println("  vertice_s: vertice de origem (inteiro)");
            System.out.println("  vertice_t: vertice de destino (inteiro)");
            return;
        }

        String arquivo = args[0];
        int s = Integer.parseInt(args[1]);
        int t = Integer.parseInt(args[2]);

        // Ler o arquivo
        BufferedReader br = new BufferedReader(new FileReader(arquivo));
        String primeiraLinha = br.readLine().trim();
        String[] partes = primeiraLinha.split("\\s+");

        int n;
        boolean direcionado;
        boolean ponderado;
        String[] nomes;
        Grafo grafo;

        if (partes.length == 3) {
            // ====== FORMATO A — Lista de adjacencia (entrada por arestas) ======
            n = Integer.parseInt(partes[0]);
            int m = Integer.parseInt(partes[1]);
            direcionado = partes[2].equalsIgnoreCase("D");

            nomes = br.readLine().trim().split("\\s+");

            ponderado = br.readLine().trim().equalsIgnoreCase("P");

            grafo = new Grafo(n, direcionado, ponderado);

            for (int i = 0; i < m; i++) {
                String[] dados = br.readLine().trim().split("\\s+");
                int u = Integer.parseInt(dados[0]);
                int v = Integer.parseInt(dados[1]);
                int peso = 1;
                if (ponderado && dados.length >= 3) {
                    peso = Integer.parseInt(dados[2]);
                }
                grafo.adicionarAresta(u, v, peso);
            }
        } else {
            // ====== FORMATO B — Matriz de adjacencia ======
            n = Integer.parseInt(partes[0]);
            direcionado = partes[1].equalsIgnoreCase("D");

            nomes = br.readLine().trim().split("\\s+");

            ponderado = br.readLine().trim().equalsIgnoreCase("P");

            grafo = new Grafo(n, direcionado, ponderado);

            int[][] matriz = new int[n][n];
            for (int i = 0; i < n; i++) {
                String[] valores = br.readLine().trim().split("\\s+");
                for (int j = 0; j < n; j++) {
                    matriz[i][j] = Integer.parseInt(valores[j]);
                }
            }

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (matriz[i][j] != 0) {
                        // Em grafos nao-direcionados, adicionar so a metade superior
                        if (!direcionado && j <= i) continue;
                        int peso = ponderado ? matriz[i][j] : 1;
                        grafo.adicionarAresta(i, j, peso);
                    }
                }
            }
        }
        br.close();

        // Cabecalho
        System.out.println("########################################");
        System.out.println("    PROVA PRATICA - GRAFOS");
        System.out.println("    Arquivo: " + arquivo);
        System.out.println("########################################");

        // ====== PROPRIEDADES FUNDAMENTAIS ======
        System.out.println("\n========================================");
        System.out.println("      PROPRIEDADES FUNDAMENTAIS");
        System.out.println("========================================");
        grafo.imprimirTipo();
        grafo.imprimirOrdemTamanho();
        grafo.imprimirGraus(nomes);
        grafo.imprimirDensidade();
        grafo.imprimirConectividade(s, nomes);
        grafo.imprimirAltura(s, nomes);

        // ====== BFS ======
        grafo.executarBFS(s, t, nomes);

        // ====== DFS ======
        grafo.executarDFS(s, t, nomes);

        // ====== PARTE INVESTIGATIVA ======
        System.out.println("\n========================================");
        System.out.println("        PARTE INVESTIGATIVA");
        System.out.println("========================================");
        grafo.consultaTop3Grau(nomes);
        grafo.consultaCentralidade(nomes);
    }
}
