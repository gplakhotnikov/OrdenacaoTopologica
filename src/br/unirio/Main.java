package br.unirio;

public class Main {
    public static void main(String[] args) {
        // teste com leitura de arquivo 
        OrdenacaoTopologica ord = new OrdenacaoTopologica();
        String nomeEntrada = "teste.txt";

        ord.setImprimir(true);
        ord.realizaLeitura(nomeEntrada);
        if (!ord.executa()) {
            System.out.println("Conjunto nao parcialmente ordenado");
        } else {
            System.out.println("Conjunto parcialmente ordenado");
        }

        // experimentos com grafos gerados
        System.out.println("\n Iniciando o teste");
        System.out.println("Vertices \tArestas \tTempo Medio (ms)");

        // tamanhos de vertices 
        int[] tamanhosV = {
            10, 20, 30, 40, 50, 100, 200, 500, 1000,
            5000, 10000, 20000, 30000, 50000, 100000
        };

        int repeticoes = 10;    // 10 execuções 
        ord.setImprimir(false); // desativar a impressão no console

        for (int v : tamanhosV) {
            // definimos o numero de arestas proporcional a V (ex: grafo esparso com E = 2 * V)
            int e = v * 2;
            long tempoTotalNano = 0;

            for (int r = 0; r < repeticoes; r++) {
                // gera um novo DAG aleatório antes de cada execução (executa() consome a lista)
                ord.gerarGrafoAleatorio(v, e);

                // Mede o tempo de execução do algoritmo de ordenação
                long inicio = System.nanoTime();
                boolean sucesso = ord.executa();
                long fim = System.nanoTime();

                if (!sucesso) {
                    System.out.println("Erro: Ciclo detectado para V = " + v);
                }

                tempoTotalNano += (fim - inicio);
            }

            // Calcula a media em ms
            double tempoMedioMs = (tempoTotalNano / (double) repeticoes) / 1_000_000.0;

            // imprimir como tabela
            System.out.printf("%d\t\t%d\t\t%.6f%n", v, e, tempoMedioMs);
        }
    }
}
