# Mobilidade Urbana em Fortaleza — Prova Pratica de Grafos

Modelagem da malha viaria de bairros de Fortaleza como um grafo direcionado e ponderado.
Bairros sao vertices, vias de ligacao sao arestas.

---

## 1. Cenario escolhido e justificativa

**Cenario:** Mobilidade urbana em Fortaleza.

Os vertices representam bairros reais da cidade (Centro, Aldeota, Meireles, Benfica, Fatima,
Praia de Iracema, Mucuripe, Varjota, Dionisio Torres, Joaquim Tavora) e as arestas representam
vias de transporte entre eles.

O grafo e **direcionado** porque ruas possuem sentido de trafego: uma via de mao dupla e
representada por duas arestas em sentidos opostos (u->v e v->u), enquanto uma via de mao unica
e representada por uma unica aresta. Essa modelagem permite distinguir, por exemplo, que e
possivel ir de Meireles para Praia de Iracema mas nao voltar pelo mesmo caminho — refletindo
restricoes reais de trafego.

O grafo e **ponderado** porque as vias possuem custos distintos, representando distancias ou
tempos de deslocamento entre bairros. Nem toda ligacao entre bairros vizinhos tem o mesmo
custo — uma via expressa e mais rapida que uma rua local.

## 2. Consultas investigativas

As duas consultas escolhidas para a parte investigativa foram:

### Consulta 1 — Top-3 hubs por grau total

Identifica os 3 bairros mais conectados da rede, somando grau de entrada e grau de saida.
Esses bairros funcionam como **hubs** do sistema viario — pontos onde muitas rotas convergem
e divergem, analogos a terminais de onibus ou cruzamentos centrais.

No teste grande, Aldeota, Fatima e Dionisio Torres lideram com grau total 8 cada, o que
faz sentido geograficamente: sao bairros centrais de Fortaleza com muitas vias de acesso.

### Consulta 2 — Centralidade de proximidade

Para cada vertice do grafo, executa BFS ate todos os demais e calcula a **distancia media**
(em numero de arestas) ate os vertices alcancaveis. Quanto menor a media, mais central e
o bairro na malha urbana — ele consegue atingir os outros bairros com menos saltos.

Diferente dos hubs (que medem conexoes diretas), a centralidade de proximidade mede a
**eficiencia de acesso a rede como um todo**. Um bairro pode ter poucas conexoes diretas
mas estar estrategicamente posicionado. No teste grande, Fatima e Dionisio Torres sao os
mais centrais (media 1,33), superando Aldeota (media 1,50) apesar de terem o mesmo grau.

---

## Estrutura do projeto

```
src/
  Grafo.java                     - Classe do grafo (propriedades, BFS, DFS, consultas)
  Main.java                      - Leitura de arquivo (Formato A e B) + execucao
testes/
  urbano/
    pequeno_listaA.txt           - 5 bairros, 12 vias
    grande_listaA.txt            - 10 bairros, 31 vias
visualizacao.html                - Visualizacao interativa (BFS/DFS passo a passo)
relatorio.html                   - Relatorio curto (abrir no navegador -> Ctrl+P -> PDF)
perguntas-visualizacao.html      - Perguntas sobre a visualizacao
perguntas-codigo.html            - Perguntas sobre o codigo Java
roteiro-apresentacao.html        - Roteiro para apresentacao
```

## Como executar

**Requisito:** JDK 17+

```bash
cd src
javac Grafo.java Main.java
```

Teste pequeno (5 bairros, s=Centro, t=Meireles):
```bash
java Main ../testes/urbano/pequeno_listaA.txt 0 4
```

Teste grande (10 bairros, s=Centro, t=Joaquim Tavora):
```bash
java Main ../testes/urbano/grande_listaA.txt 0 9
```

## Formato de entrada

O programa detecta automaticamente o formato pela primeira linha do arquivo.

**Formato A** — Lista de arestas (3 valores na primeira linha):
```
n m tipo          <- vertices, arestas, D ou U
nome0 nome1 ...   <- nomes dos vertices
P ou N            <- ponderado ou nao
u v [w]           <- arestas (peso opcional)
```

**Formato B** — Matriz de adjacencia (2 valores na primeira linha):
```
n tipo            <- vertices, D ou U
nome0 nome1 ...   <- nomes dos vertices
P ou N            <- ponderado ou nao
(matriz n x n)    <- 0 = sem aresta, ou peso
```

## Casos de teste

| Teste    | Vertices | Arestas | Tipo               | Arquivo                            |
|----------|----------|---------|--------------------|------------------------------------|
| Pequeno  | 5        | 12      | Direcionado, ponderado | `testes/urbano/pequeno_listaA.txt` |
| Grande   | 10       | 31      | Direcionado, ponderado | `testes/urbano/grande_listaA.txt`  |

Ambos os grafos possuem maioria de vias bidirecionais (duas arestas opostas) e algumas vias
de mao unica, criando vertices inalcancaveis a partir de certas origens. Por exemplo, a partir
de Praia de Iracema no teste grande, Centro, Benfica e Mucuripe sao inalcancaveis.

## Saidas do programa

O programa imprime sequencialmente:

1. **Propriedades fundamentais** — tipo, ordem, tamanho, graus (entrada/saida), densidade, conectividade, altura
2. **BFS** — ordem de visita, distancias, caminho minimo de s a t (por predecessor)
3. **DFS** — ordem de descoberta, timestamps (d/f), deteccao de ciclos (arestas de retorno)
4. **Parte investigativa** — Top-3 hubs + Centralidade de proximidade

## Definicao de altura

A altura do grafo a partir de um vertice s e a **maior distancia em numero de arestas**
encontrada via BFS partindo de s. Vertices inalcancaveis (distancia -1) sao ignorados.
