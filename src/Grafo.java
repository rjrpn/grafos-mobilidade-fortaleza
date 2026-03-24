import java.util.*;

public class Grafo {
    private final int n; // numero de vertices
    private int m; // numero de arestas/arcos
    private final boolean direcionado;
    private final boolean ponderado;
    private final List<int[]>[] adjacencia; // cada elemento: [vizinho, peso]

    @SuppressWarnings("unchecked")
    public Grafo(int n, boolean direcionado, boolean ponderado) {
        this.n = n;
        this.m = 0;
        this.direcionado = direcionado;
        this.ponderado = ponderado;
        this.adjacencia = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            adjacencia[i] = new ArrayList<>();
        }
    }

    public void adicionarAresta(int u, int v, int peso) {
        adjacencia[u].add(new int[]{v, peso});
        if (!direcionado) {
            adjacencia[v].add(new int[]{u, peso});
        }
        m++;
    }

    // ===================== PROPRIEDADES FUNDAMENTAIS =====================

    public void imprimirTipo() {
        System.out.println("=== TIPO DO GRAFO ===");
        System.out.println("Direcionado: " + (direcionado ? "Sim" : "Nao"));
        System.out.println("Ponderado: " + (ponderado ? "Sim" : "Nao"));
    }

    public void imprimirOrdemTamanho() {
        System.out.println("\n=== ORDEM E TAMANHO ===");
        System.out.println("|V| (vertices) = " + n);
        System.out.println("|E| (arestas/arcos) = " + m);
    }

    public void imprimirGraus(String[] nomes) {
        System.out.println("\n=== GRAUS DOS VERTICES ===");
        if (direcionado) {
            int[] grauEntrada = new int[n];
            int[] grauSaida = new int[n];
            for (int u = 0; u < n; u++) {
                grauSaida[u] = adjacencia[u].size();
                for (int[] aresta : adjacencia[u]) {
                    grauEntrada[aresta[0]]++;
                }
            }
            for (int v = 0; v < n; v++) {
                System.out.println("  " + nomes[v] + " (v" + v + "): grau_entrada=" + grauEntrada[v] + ", grau_saida=" + grauSaida[v]);
            }
        } else {
            for (int v = 0; v < n; v++) {
                System.out.println("  " + nomes[v] + " (v" + v + "): grau=" + adjacencia[v].size());
            }
        }
    }

    public void imprimirDensidade() {
        System.out.println("\n=== DENSIDADE ===");
        double densidade;
        if (direcionado) {
            // D = |E| / (|V| * (|V| - 1))
            densidade = (double) m / (n * (n - 1));
            System.out.println("Formula: D = |E| / (|V| * (|V| - 1))");
        } else {
            // D = 2*|E| / (|V| * (|V| - 1))
            densidade = (2.0 * m) / (n * (n - 1));
            System.out.println("Formula: D = 2*|E| / (|V| * (|V| - 1))");
        }
        System.out.printf("Densidade = %.4f%n", densidade);
    }

    public void imprimirConectividade(int s, String[] nomes) {
        System.out.println("\n=== CONECTIVIDADE ===");
        if (!direcionado) {
            // Componentes conexas via BFS
            boolean[] visitado = new boolean[n];
            List<List<Integer>> componentes = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if (!visitado[i]) {
                    List<Integer> componente = new ArrayList<>();
                    Queue<Integer> fila = new LinkedList<>();
                    fila.add(i);
                    visitado[i] = true;
                    while (!fila.isEmpty()) {
                        int atual = fila.poll();
                        componente.add(atual);
                        for (int[] viz : adjacencia[atual]) {
                            if (!visitado[viz[0]]) {
                                visitado[viz[0]] = true;
                                fila.add(viz[0]);
                            }
                        }
                    }
                    componentes.add(componente);
                }
            }
            boolean conexo = componentes.size() == 1;
            System.out.println("Conexo: " + (conexo ? "Sim" : "Nao"));
            System.out.println("Numero de componentes conexas: " + componentes.size());
            for (int i = 0; i < componentes.size(); i++) {
                System.out.print("  Componente " + (i + 1) + ": {");
                List<Integer> comp = componentes.get(i);
                for (int j = 0; j < comp.size(); j++) {
                    System.out.print(nomes[comp.get(j)]);
                    if (j < comp.size() - 1) System.out.print(", ");
                }
                System.out.println("}");
            }
        } else {
            // Alcance a partir de s
            boolean[] visitado = new boolean[n];
            Queue<Integer> fila = new LinkedList<>();
            fila.add(s);
            visitado[s] = true;
            List<Integer> alcancaveis = new ArrayList<>();
            while (!fila.isEmpty()) {
                int atual = fila.poll();
                alcancaveis.add(atual);
                for (int[] viz : adjacencia[atual]) {
                    if (!visitado[viz[0]]) {
                        visitado[viz[0]] = true;
                        fila.add(viz[0]);
                    }
                }
            }
            System.out.println("Vertices alcancaveis a partir de " + nomes[s] + " (v" + s + "):");
            System.out.print("  {");
            for (int i = 0; i < alcancaveis.size(); i++) {
                System.out.print(nomes[alcancaveis.get(i)]);
                if (i < alcancaveis.size() - 1) System.out.print(", ");
            }
            System.out.println("}");
        }
    }

    public void imprimirAltura(int s, String[] nomes) {
        System.out.println("\n=== ALTURA A PARTIR DE " + nomes[s] + " (v" + s + ") ===");
        System.out.println("Definicao: maior distancia (em numero de arestas) encontrada via BFS a partir de s.");
        int[] dist = bfsDistancias(s);
        int altura = 0;
        for (int d : dist) {
            if (d != -1 && d > altura) altura = d;
        }
        System.out.println("altura(" + nomes[s] + ") = " + altura);
    }

    // ===================== BFS =====================

    public int[] bfsDistancias(int s) {
        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        dist[s] = 0;
        Queue<Integer> fila = new LinkedList<>();
        fila.add(s);
        while (!fila.isEmpty()) {
            int atual = fila.poll();
            for (int[] viz : adjacencia[atual]) {
                if (dist[viz[0]] == -1) {
                    dist[viz[0]] = dist[atual] + 1;
                    fila.add(viz[0]);
                }
            }
        }
        return dist;
    }

    public void executarBFS(int s, int t, String[] nomes) {
        System.out.println("\n========================================");
        System.out.println("         BUSCA EM LARGURA (BFS)");
        System.out.println("========================================");
        System.out.println("Origem: " + nomes[s] + " (v" + s + ")");
        System.out.println("Destino: " + nomes[t] + " (v" + t + ")");

        int[] dist = new int[n];
        int[] predecessor = new int[n];
        Arrays.fill(dist, -1);
        Arrays.fill(predecessor, -1);
        dist[s] = 0;

        Queue<Integer> fila = new LinkedList<>();
        fila.add(s);
        List<Integer> ordemVisita = new ArrayList<>();

        while (!fila.isEmpty()) {
            int atual = fila.poll();
            ordemVisita.add(atual);
            for (int[] viz : adjacencia[atual]) {
                if (dist[viz[0]] == -1) {
                    dist[viz[0]] = dist[atual] + 1;
                    predecessor[viz[0]] = atual;
                    fila.add(viz[0]);
                }
            }
        }

        // Ordem de visita
        System.out.println("\nOrdem de visita BFS:");
        System.out.print("  ");
        for (int i = 0; i < ordemVisita.size(); i++) {
            System.out.print(nomes[ordemVisita.get(i)]);
            if (i < ordemVisita.size() - 1) System.out.print(" -> ");
        }
        System.out.println();

        // Distancias
        System.out.println("\nDistancias a partir de " + nomes[s] + ":");
        for (int v = 0; v < n; v++) {
            String d = (dist[v] == -1) ? "inalcancavel" : String.valueOf(dist[v]);
            System.out.println("  " + nomes[v] + " (v" + v + "): " + d);
        }

        // Caminho s -> t
        System.out.println("\nCaminho " + nomes[s] + " -> " + nomes[t] + ":");
        if (dist[t] == -1) {
            System.out.println("  Nao existe caminho de " + nomes[s] + " ate " + nomes[t]);
        } else {
            List<Integer> caminho = new ArrayList<>();
            int atual = t;
            while (atual != -1) {
                caminho.add(atual);
                atual = predecessor[atual];
            }
            Collections.reverse(caminho);
            System.out.print("  ");
            for (int i = 0; i < caminho.size(); i++) {
                System.out.print(nomes[caminho.get(i)]);
                if (i < caminho.size() - 1) System.out.print(" -> ");
            }
            System.out.println(" (distancia: " + dist[t] + " arestas)");
        }
    }

    // ===================== DFS =====================

    public void executarDFS(int s, int t, String[] nomes) {
        System.out.println("\n========================================");
        System.out.println("       BUSCA EM PROFUNDIDADE (DFS)");
        System.out.println("========================================");
        System.out.println("Origem: " + nomes[s] + " (v" + s + ")");
        System.out.println("Destino: " + nomes[t] + " (v" + t + ")");

        int[] cor = new int[n]; // 0=branco, 1=cinza, 2=preto
        int[] descoberta = new int[n];
        int[] termino = new int[n];
        int[] predecessorDFS = new int[n];
        Arrays.fill(predecessorDFS, -1);
        List<Integer> ordemDescoberta = new ArrayList<>();
        boolean[] temCiclo = {false};
        List<String> evidenciasCiclo = new ArrayList<>();
        int[] tempo = {0};

        // DFS a partir de s
        dfsVisita(s, cor, descoberta, termino, predecessorDFS, ordemDescoberta, temCiclo, evidenciasCiclo, tempo, nomes);

        // Visitar restantes (para detectar ciclos em todo o grafo)
        for (int v = 0; v < n; v++) {
            if (cor[v] == 0) {
                dfsVisita(v, cor, descoberta, termino, predecessorDFS, ordemDescoberta, temCiclo, evidenciasCiclo, tempo, nomes);
            }
        }

        // Ordem de descoberta
        System.out.println("\nOrdem de descoberta DFS:");
        System.out.print("  ");
        for (int i = 0; i < ordemDescoberta.size(); i++) {
            System.out.print(nomes[ordemDescoberta.get(i)]);
            if (i < ordemDescoberta.size() - 1) System.out.print(" -> ");
        }
        System.out.println();

        // Tempos de descoberta e termino
        System.out.println("\nTempos (descoberta/termino):");
        for (int v = 0; v < n; v++) {
            System.out.println("  " + nomes[v] + " (v" + v + "): d=" + descoberta[v] + ", f=" + termino[v]);
        }

        // Deteccao de ciclo
        System.out.println("\nDeteccao de ciclo:");
        if (temCiclo[0]) {
            System.out.println("  CICLO DETECTADO!");
            if (direcionado) {
                System.out.println("  Regra: em grafo direcionado, existe ciclo quando uma aresta de retorno");
                System.out.println("  (back edge) e encontrada, ou seja, quando durante a DFS visitamos um");
                System.out.println("  vertice que esta no estado CINZA (em processamento).");
            } else {
                System.out.println("  Regra: em grafo nao-direcionado, existe ciclo quando encontramos um");
                System.out.println("  vizinho ja visitado que nao e o predecessor direto do vertice atual.");
            }
            for (String ev : evidenciasCiclo) {
                System.out.println("  Evidencia: " + ev);
            }
        } else {
            System.out.println("  Nenhum ciclo detectado.");
        }

        // Caminho s -> t via DFS
        System.out.println("\nCaminho DFS " + nomes[s] + " -> " + nomes[t] + ":");
        if (predecessorDFS[t] == -1 && t != s) {
            System.out.println("  Nao existe caminho de " + nomes[s] + " ate " + nomes[t] + " via DFS.");
        } else {
            List<Integer> caminho = new ArrayList<>();
            int atual = t;
            while (atual != -1) {
                caminho.add(atual);
                atual = predecessorDFS[atual];
            }
            Collections.reverse(caminho);
            if (caminho.getFirst() == s) {
                System.out.print("  ");
                for (int i = 0; i < caminho.size(); i++) {
                    System.out.print(nomes[caminho.get(i)]);
                    if (i < caminho.size() - 1) System.out.print(" -> ");
                }
                System.out.println(" (caminho nao necessariamente minimo)");
            } else {
                System.out.println("  Nao existe caminho de " + nomes[s] + " ate " + nomes[t] + " via DFS.");
            }
        }
    }

    private void dfsVisita(int u, int[] cor, int[] descoberta, int[] termino, int[] predecessor,
                           List<Integer> ordemDescoberta, boolean[] temCiclo, List<String> evidencias,
                           int[] tempo, String[] nomes) {
        cor[u] = 1; // cinza
        descoberta[u] = ++tempo[0];
        ordemDescoberta.add(u);

        for (int[] aresta : adjacencia[u]) {
            int v = aresta[0];
            if (cor[v] == 0) { // branco - arvore
                predecessor[v] = u;
                dfsVisita(v, cor, descoberta, termino, predecessor, ordemDescoberta, temCiclo, evidencias, tempo, nomes);
            } else if (cor[v] == 1) { // cinza - aresta de retorno (ciclo)
                if (direcionado || predecessor[u] != v) {
                    temCiclo[0] = true;
                    evidencias.add("Aresta de retorno: " + nomes[u] + " -> " + nomes[v]);
                }
            }
        }
        cor[u] = 2; // preto
        termino[u] = ++tempo[0];
    }

    // ===================== PARTE INVESTIGATIVA =====================

    public void consultaTop3Grau(String[] nomes) {
        System.out.println("\n========================================");
        System.out.println("  CONSULTA 1: Top-3 vertices por grau (hubs)");
        System.out.println("========================================");

        int[][] graus = new int[n][2]; // [indice, grau]
        if (direcionado) {
            for (int u = 0; u < n; u++) {
                graus[u][0] = u;
                graus[u][1] = adjacencia[u].size(); // grau de saida
                for (int v = 0; v < n; v++) {
                    for (int[] aresta : adjacencia[v]) {
                        if (aresta[0] == u) graus[u][1]++; // soma grau de entrada
                    }
                }
            }
        } else {
            for (int u = 0; u < n; u++) {
                graus[u][0] = u;
                graus[u][1] = adjacencia[u].size();
            }
        }

        Arrays.sort(graus, (a, b) -> b[1] - a[1]);

        int top = Math.min(3, n);
        for (int i = 0; i < top; i++) {
            int v = graus[i][0];
            System.out.println("  " + (i + 1) + "o: " + nomes[v] + " (v" + v + ") - grau total: " + graus[i][1]);
        }
    }

    public void consultaCentralidade(String[] nomes) {
        System.out.println("\n========================================");
        System.out.println("  CONSULTA 2: Centralidade de proximidade");
        System.out.println("========================================");
        System.out.println("  Metrica: distancia media (em arestas) de cada vertice");
        System.out.println("  ate todos os outros alcancaveis via BFS.");
        System.out.println("  Menor media = melhor acesso geral a rede.\n");

        double[][] ranking = new double[n][2]; // [indice, distMedia]
        for (int v = 0; v < n; v++) {
            int[] dist = bfsDistancias(v);
            int soma = 0;
            int alcancaveis = 0;
            for (int u = 0; u < n; u++) {
                if (u != v && dist[u] != -1) {
                    soma += dist[u];
                    alcancaveis++;
                }
            }
            ranking[v][0] = v;
            ranking[v][1] = alcancaveis > 0 ? (double) soma / alcancaveis : Double.MAX_VALUE;
        }

        Arrays.sort(ranking, Comparator.comparingDouble(a -> a[1]));

        for (int i = 0; i < n; i++) {
            int v = (int) ranking[i][0];
            String posicao = (i + 1) + "o";
            System.out.printf("  %s: %s (v%d) - dist. media: %.2f%n", posicao, nomes[v], v, ranking[i][1]);
        }

        int melhor = (int) ranking[0][0];
        System.out.println("\n  Interpretacao: " + nomes[melhor] + " e o bairro mais central da rede,");
        System.out.println("  ou seja, o que alcanca os demais com menor numero medio de arestas.");
    }
}
