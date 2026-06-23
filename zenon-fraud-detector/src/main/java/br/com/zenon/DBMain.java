package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class DBMain {
  void main() {
    var repository = new TransactionSQLRepository();
    TransactionIngestor transactionIngestor = new TransactionIngestor();

    long startTimeSQL = System.nanoTime();
    List<Transaction> transactions = transactionIngestor.loadList("data/Arquivo.csv");
    IO.println(transactions.size());

    IO.println("Iniciando adição das transações no BD...");
    transactions.forEach(repository::save);

    long endTimeSQL = System.nanoTime();
    IO.println("Tempo de inserção - SQL (ms): " + (endTimeSQL - startTimeSQL) / 1_000_000.0);

    repository.findByOriginName("C1231006815").ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada!"));
  }
}
