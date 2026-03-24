# ProvaGrafos

Prova prática da disciplina de Grafos. Cenário de mobilidade urbana em Fortaleza.

## Estrutura

```
src/
  Grafo.java    - Classe do grafo (propriedades, BFS, DFS, consultas investigativas)
  Main.java     - Leitura de arquivo (Formato A e B) + execução sequencial de tudo
testes/
  urbano/
    pequeno_listaA.txt           - 5 bairros, 12 vias (D, ponderado, maioria bidirecional)
    grande_listaA.txt            - 10 bairros, 31 vias (D, ponderado, maioria bidirecional)
visualizacao.html                - Apresentação visual interativa (BFS/DFS passo a passo)
perguntas-visualizacao.html      - Perguntas sobre a visualização (abrir no navegador → Ctrl+P → PDF)
perguntas-codigo.html            - Perguntas sobre o código Java (abrir no navegador → Ctrl+P → PDF)
relatorio.html                   - Relatório curto (abrir no navegador → Ctrl+P → PDF)
roteiro-apresentacao.html        - Roteiro/briefing para a apresentação ao professor
README.md                        - Documentação do projeto (cenário, consultas, execução)
CLAUDE.md                        - Instruções internas do projeto
.gitignore                       - Arquivos ignorados pelo Git
```

## Como executar

Via terminal:
```
cd src
javac Grafo.java Main.java

java Main ../testes/urbano/pequeno_listaA.txt 0 4
java Main ../testes/urbano/grande_listaA.txt 0 9
```

Via IntelliJ: usar as Run Configurations já configuradas (dropdown no canto superior direito).

## Formato de entrada dos arquivos de teste

O programa detecta automaticamente o formato pela primeira linha.

### Formato A — Lista de adjacência (entrada por arestas)
```
Linha 1:  n m tipo       (n=vértices, m=arestas, tipo=D ou U)
Linha 2:  nome0 nome1 ... (nomes dos vértices separados por espaço)
Linha 3:  P ou N          (P=ponderado, N=não-ponderado)
Linhas seguintes: u v [w] (aresta de u para v, peso w opcional)
```

### Formato B — Matriz de adjacência
```
Linha 1:  n tipo          (n=vértices, tipo=D ou U)
Linha 2:  nome0 nome1 ... (nomes dos vértices separados por espaço)
Linha 3:  P ou N          (P=ponderado, N=não-ponderado)
Linhas seguintes: matriz n×n (0=sem aresta, ou peso da aresta)
```

Detecção automática: 3 valores na primeira linha → Formato A; 2 valores → Formato B.

## Argumentos do programa

O Main recebe 3 argumentos: `<arquivo_entrada> <vertice_s> <vertice_t>`
- arquivo_entrada: caminho do arquivo .txt com o grafo
- vertice_s: índice do vértice de origem (inteiro)
- vertice_t: índice do vértice de destino (inteiro)

## Cenário e testes

| Cenário | Teste | Tipo | Vértices | Arestas |
|---------|-------|------|----------|---------|
| Mobilidade urbana (Fortaleza) | Pequeno | Direcionado, ponderado | 5 | 12 |
| Mobilidade urbana (Fortaleza) | Grande | Direcionado, ponderado | 10 | 31 |

## Linguagem e JDK

- Java (sem dependências externas)
- JDK 17+ (projeto configurado com openjdk-24)

## Modelo de arestas bidirecionais

O grafo é direcionado, mas a maioria das vias é bidirecional (duas arestas opostas, u→v e v→u). Algumas vias são unidirecionais (mão única), o que cria propriedades interessantes: a partir de Praia de Iracema (v5) no teste grande, Centro, Benfica e Mucuripe são inalcançáveis.

Arestas unidirecionais no teste pequeno: Benfica→Fátima (2→3), Meireles→Centro (4→0).
Arestas unidirecionais no teste grande: Centro→Aldeota (0→1), Benfica→Aldeota (3→1), Mucuripe→Varjota (6→7), Meireles→Praia_de_Iracema (2→5), Joaquim_Távora→Praia_de_Iracema (9→5).

## Definição de altura

Maior distância (em número de arestas) encontrada via BFS a partir do vértice raiz s.
