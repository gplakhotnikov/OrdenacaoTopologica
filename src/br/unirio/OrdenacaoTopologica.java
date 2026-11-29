package br.unirio;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class OrdenacaoTopologica
{
   private class Elo
   {
      /* Identificação do elemento. */
      public int chave;

      /* Número de predecessores. */
      public int contador;

      /* Aponta para o próximo elo da lista. */
      public Elo prox;

      /* Aponta para o primeiro elemento da lista de sucessores. */
      public EloSuc listaSuc;

      public Elo()
      {
         prox = null;
         contador = 0;
         listaSuc = null;
      }

      public Elo(int chave, int contador, Elo prox, EloSuc listaSuc)
      {
         this.chave = chave;
         this.contador = contador;
         this.prox = prox;
         this.listaSuc = listaSuc;
      }
   }

   private class EloSuc
   {
      /* Aponta para o elo que é sucessor. */
      public Elo id;

      /* Aponta para o próximo elemento. */
      public EloSuc prox;

      public EloSuc()
      {
         id = null;
         prox = null;
      }

      public EloSuc(Elo id, EloSuc prox)
      {
         this.id = id;
         this.prox = prox;
      }
   }

   /* Ponteiro (referência) para primeiro elemento da lista. */
   private Elo prim;

   /* Número de elementos na lista. */
   private int n;
   
   /* Controla se o programa deve imprimir no console */
   private boolean imprimir;

   public OrdenacaoTopologica()
   {
      prim = null;
      n = 0;
      imprimir = true;
   }

   // ============================== //
   
   public void setImprimir(boolean imprimir)
   {
      this.imprimir = imprimir;
   }

   // Procura a chave na lista
   // Se não existir, inclui um novo elo no final da lista
   private Elo buscaOuInsere(int chave) {
      Elo ant = null;
      Elo p = prim;

      while (p != null) {
         if (p.chave == chave) return p;

         ant = p;
         p = p.prox;
      }

      Elo novo = new Elo(chave, 0, null, null);

      if (ant == null) prim = novo;
      else ant.prox = novo;

      n++;
      return novo;
   }

   // Faz a leitura do arquivo de entrada
   public void realizaLeitura(String nomeEntrada)  {
      try ( Scanner scanner = new Scanner( new File(nomeEntrada) ) ) {
         while (scanner.hasNextInt()) // Cada linha tem formato: "x < y"
         {
            int chaveX = scanner.nextInt(); // Lê "x"
            scanner.next(); // descarta o símbolo "<"
            int chaveY = scanner.nextInt(); // Lê "y"

            Elo x = buscaOuInsere(chaveX); // Procura x e y na lista e inclui quem não existir
            Elo y = buscaOuInsere(chaveY);

            x.listaSuc = new EloSuc(y, x.listaSuc); // Inclui y no início da lista de sucessores de x
            y.contador++; // y vem antes de x, x é predecessor
         }
      }
      catch (FileNotFoundException e) { // Catch obrigatório pela leitura de arquivo
         System.out.println("Arquivo não encontrado: " + nomeEntrada);
      }
   }

   // Faz a impressão do estado atual
   private void debug() {
      System.out.println("Debug");

      for (Elo p = prim; p != null; p = p.prox) {
         System.out.print(p.chave + " predecessores: " + p.contador + ", sucessores: ");

         for (EloSuc s = p.listaSuc; s != null; s = s.prox) System.out.print(s.id.chave + " -> ");
         System.out.println("NULL");
      }
   }

   // Executa o algoritmo
// Executa o algoritmo
   public boolean executa() {
      if (imprimir) {
         debug();
      }

      // Busca elementos sem predecessores
      Elo p = prim;
      prim = null;

      // Reaproveitamos o atributo prox como o enunciado sugeriu!
      // OBS: a nova cadeia fica em ordem reversa
      while (p != null) {
         Elo q = p;
         p = q.prox;

         if (q.contador == 0) {
            q.prox = prim;
            prim = q;
         }
      }

      // Encontra o último elemento da lista, para inserir no fim.
      Elo ult = prim;
      while (ult != null && ult.prox != null) {
         ult = ult.prox;
      }

      if (imprimir) {
         System.out.println("Ordenacao topologica");
      }

      while (prim != null) {
         Elo q = prim;

         if (imprimir) {
            System.out.print(q.chave + " ");
         }
         n--;

         // Percorre os sucessores de q, removendo-os da lista de sucessores.
         while (q.listaSuc != null) {
            Elo t = q.listaSuc.id;
            t.contador--;

            // Sem mais predecessores, entra no fim da lista
            if (t.contador == 0) {
               t.prox = null;
               if (ult != null) {
                  ult.prox = t;
               } else {
                  prim = t;
               }
               ult = t;
            }

            q.listaSuc = q.listaSuc.prox;
         }

         // Remove q da lista de elementos com zero predecessores.
         prim = prim.prox;
         if (prim == null) {
            ult = null;
         }
      }

      if (imprimir) {
         System.out.println();
      }

      // Se sobraram elementos, existe um ciclo
      return n == 0;
   }
   
   
   // Gera um grafo direcionado acíclico (DAG) artificial para os experimentos
   public void gerarGrafoAleatorio(int numVertices, int numArestas) {
      // Reinicia a estrutura de dados antes de gerar o novo grafo
      this.prim = null;
      this.n = numVertices;

      if (numVertices <= 0) return;

      // Cria os vertices e encadeia eles na lista principal
      Elo[] vertices = new Elo[numVertices];
      for (int i = 0; i < numVertices; i++) {
         vertices[i] = new Elo(i + 1, 0, null, null);
         if (i == 0) {
            this.prim = vertices[i];
         } else {
            vertices[i - 1].prox = vertices[i];
         }
      }

      // Garante que o numero de arestas não ultrapasse o maximo possivel para um DAG: V*(V-1)/2
      long maxArestas = (long) numVertices * (numVertices - 1) / 2;
      if (numArestas > maxArestas) {
         numArestas = (int) maxArestas;
      }

      java.util.Random rand = new java.util.Random();
      int arestasCriadas = 0;

      while (arestasCriadas < numArestas) {
         // Escolhe u < v para garantir que nao ha ciclos
         int u = rand.nextInt(numVertices - 1);
         int v = u + 1 + rand.nextInt(numVertices - 1 - u);

         // Evita inserir arestas duplicadas entre os mesmos dois vertices
         if (!existeAresta(vertices[u], vertices[v])) {
            vertices[u].listaSuc = new EloSuc(vertices[v], vertices[u].listaSuc);
            vertices[v].contador++;
            arestasCriadas++;
         }
      }
   }

   // Verifica se ja existe uma aresta direcionada da origem para o destino
   private boolean existeAresta(Elo origem, Elo destino) {
      for (EloSuc s = origem.listaSuc; s != null; s = s.prox) {
         if (s.id == destino) {
            return true;
         }
      }
      return false;
   }
}