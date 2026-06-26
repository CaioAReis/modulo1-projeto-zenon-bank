package br.com.zenon;

import java.util.List;

public class InjestorMain {
  void main() {
    var repository = new TransactionSQLRepository();
    var transactionIngestor = new EfficientTransactionIngestor();

    long startTimeSQL = System.nanoTime();
    transactionIngestor.readAsBatch("data/Arquivo.csv", repository::saveAll);

    IO.println("Iniciando adição das transações no BD...");

    long endTimeSQL = System.nanoTime();
    IO.println("Tempo de ingestão no BD - SQL (ms): " + (endTimeSQL - startTimeSQL) / 1_000_000.0);
  }
}
