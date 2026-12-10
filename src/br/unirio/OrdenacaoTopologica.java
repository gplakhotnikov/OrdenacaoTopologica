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

   // procura a chave na lista
   // se não existir: inclui um novo elo no final da lista
   private Elo buscaOuInsere(int chave) {
   // percorre a lista principal a partir de prim e guardamos o anterior (ant)
      Elo ant = null;  // Elo anterior, para encontrar o ult elemento da lista
      Elo p = prim;

      while (p != null) {       // verificamos a lista encadeada
         if (p.chave == chave) return p; // se achar um Elo com essa chave, devolve ele
         ant = p;
         p = p.prox;
      }
      							// se nao achamos, fazemos um Elo novo
      							// com contador 0, prox e ListaSuc null
      Elo novo = new Elo(chave, 0, null, null);

      if (ant == null) prim = novo; // se a lista estava vazia, ele mesmo vira o prim
      else ant.prox = novo;         // sanao, Elo novo no final da lista

      n++;                         //incrementa n e devolve o novo elemento
      return novo;
   }

   // Faz a leitura do arquivo de entrada
   public void realizaLeitura(String nomeEntrada)  {
      try ( Scanner scanner = new Scanner( new File(nomeEntrada) ) ) {
         while (scanner.hasNextInt()) // ada linha tem formato x < y
         {
            int chaveX = scanner.nextInt(); // Lendo x
            scanner.next(); // descarta <
            int chaveY = scanner.nextInt(); // Le y

            Elo x = buscaOuInsere(chaveX); // buscaOuInsere(x) e buscaOuInsere(y) garantem que os dois 
            Elo y = buscaOuInsere(chaveY); // existem e pega as referências deles

            x.listaSuc = new EloSuc(y, x.listaSuc); // inclui y no início da lista de sucessores de x
            y.contador++; // x vem antes de y => x é predecessor
         }
      }
      catch (FileNotFoundException e) { // Catch obrigatório pela leitura de arquivo
         System.out.println("Arquivo não encontrado: " + nomeEntrada);
      }
   }

   // A impressao do estado atual
   private void debug() {
      System.out.println("Debug");

      for (Elo p = prim; p != null; p = p.prox) {
         System.out.print(p.chave + " predecessores: " + p.contador + ", sucessores: ");

         for (EloSuc s = p.listaSuc; s != null; s = s.prox) System.out.print(s.id.chave + " -> ");
         System.out.println("NULL");
      }
   }

   // Executa o algoritmo
   public boolean executa() {
      if (imprimir) {
         debug();
      }

      				// monta uma fila com quem tem zero predecessores e vai esvaziando essa fila
      Elo p = prim; // p percorre a lista original
      prim = null; // prim vai iniciar nova lista com elementos com contador = 0

      					// a nova cadeia fica em ordem reversa
      while (p != null) {
         Elo q = p;
         p = q.prox; 	// p anda na lista original
         				// prim passa a ser o início de uma lista nova, só com os elementos de contador 0;
         				// reaproveitamos o atributo prox como o enunciado sugeriu!!!!!!
         if (q.contador == 0) { // pra elemento com contador 0
            q.prox = prim;  // o q.prox dele vai se ligar na fila
            prim = q;      // prim aponta para o elemento com contador = 0
         }
      }
      // OBS: FILA FICA INVERTIDA!!!!!
      // ^ pq cada elemento entra no inicio
      
      // Encontra o último elemento da lista, para inserir no fim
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
         n--;  // mais um elemento saiu na ordenação

         // Percorre os sucessores de q, removendo-os da lista de sucessores.
         while (q.listaSuc != null) {
            Elo t = q.listaSuc.id;
            t.contador--;

            // Sem mais predecessores, t fica livre entra no fim da lista
            if (t.contador == 0) {
               t.prox = null; // t vira o novo último
               if (ult != null) {
                  ult.prox = t; // liga t depois do último atual
               } else {
                  prim = t; // com a fila vazia t vira o primeiro
               }
               ult = t; // t passa a ser o último
            }

            q.listaSuc = q.listaSuc.prox; // tira esse sucessor da lista de q e vai para o próximo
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

      // Se sobrar elementos, existe um ciclo (nao deve acontecer)
      return n == 0;
   }
      
   // Gera um grafo direcionado acíclico (DAG) artificial para os experimentos
   public void gerarGrafoAleatorio(int numVertices, int numArestas) {
      // reinicia a estrutura antes de gerar o novo grafo
      this.prim = null;
      this.n = numVertices;

      if (numVertices <= 0) return;

      // cria os vertices e coloca eles na lista principal
      Elo[] vertices = new Elo[numVertices];
      for (int i = 0; i < numVertices; i++) {
         vertices[i] = new Elo(i + 1, 0, null, null);
         if (i == 0) {
            this.prim = vertices[i];
         } else {
            vertices[i - 1].prox = vertices[i];
         }
      }

      // limitamos o numero de arestas ( V*(V-1)/2 
      long maxArestas = (long) numVertices * (numVertices - 1) / 2;
      if (numArestas > maxArestas) {
         numArestas = (int) maxArestas;
      }
      
      // sorteamos arestas até atingir o número pedido
      java.util.Random rand = new java.util.Random();
      int arestasCriadas = 0;

      while (arestasCriadas < numArestas) {
         // u < v foi escolhido para garantir que nao ha ciclos
         int u = rand.nextInt(numVertices - 1);
         int v = u + 1 + rand.nextInt(numVertices - 1 - u);

         // evita inserir arestas duplicadas entre os mesmos 2 vertices
         if (!existeAresta(vertices[u], vertices[v])) {
            vertices[u].listaSuc = new EloSuc(vertices[v], vertices[u].listaSuc);
            vertices[v].contador++;
            arestasCriadas++;
         }
      }
   }

   // verifica se ja existe uma aresta direcionada da origem pro destino
   private boolean existeAresta(Elo origem, Elo destino) {
	   	// percorre a lista de sucessores da origem e compara referências (s.id == destino)
	    // evita arestas repetidas para o grafo ter as E arestas distintas
      for (EloSuc s = origem.listaSuc; s != null; s = s.prox) {
         if (s.id == destino) {
            return true;
         }
      }
      return false;
   }
}