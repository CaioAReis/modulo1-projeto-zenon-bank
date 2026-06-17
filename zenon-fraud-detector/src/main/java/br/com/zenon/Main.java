package br.com.zenon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    void main() {

      Customer customer1 = new Customer("C1231006815", new BigDecimal("170136.0"), new BigDecimal("160296.36"));
      Customer customer2 = new Customer("M1979787155", new BigDecimal("0.0"), new BigDecimal("0.0"));

      Customer customer3 = new Customer("C1280323807", new BigDecimal("850002.52"), new BigDecimal("0.0"));
      Customer customer4 = new Customer("C873221189", new BigDecimal("6510099.11"), new BigDecimal("7360101.63"));

      Transaction transaction1 = new Transaction(1, TransactionType.PAYMENT, new BigDecimal("9839.64"), customer1, customer2, false, false);
      Transaction transaction2 = new Transaction(743, TransactionType.CASH_OUT, new BigDecimal("850002.52"), customer3, customer4, true, false);

      IO.println(transaction1);
      IO.println(transaction2);

      IO.println("---------------------------------------");

      TransactionIngestor transactionIngestor = new TransactionIngestor();
      List<Transaction> transactions = transactionIngestor.loadList("data/Arquivo.csv");

      IO.println(transactions.size());

      IO.println("---------------------------------------");

      var fraudAnalyzer = new FraudAnalyzer(transactions);

      long countFrauds = fraudAnalyzer.countFrauds();
      IO.println("1. Total de Fraudes: " + countFrauds);

      IO.println("2. Top 3 Fraudes de Maior Valor:");
      fraudAnalyzer.topThreeFraudsAmount().stream().limit(3).forEach(transaction -> IO.println(transaction.amount()));

      IO.println("3. Clientes Suspeitos:");
      fraudAnalyzer.topFiveCustomersFlagged().forEach(customer -> IO.println(customer.name()));

      BigDecimal prejudice = fraudAnalyzer.prejudice();
      IO.println("4. Prejuízo Total: " + prejudice);

      IO.println("5. Fraudes por Tipo:");
      fraudAnalyzer.FraudsByType();

      IO.println("---------------------------------------");

      TransactionRepository transactionListRepository = new TransactionListRepository(transactions);
      TransactionRepository transactionMapRepository = new TransactionMapRepository(transactions);
      var originName = "C1868032458";

      long startTimeList = System.nanoTime();
      Optional<Transaction> transactionList = transactionListRepository.findByOriginName(originName);
      long endTimeList = System.nanoTime();
      IO.println("Tempo de busca - List (ms): " + (endTimeList - startTimeList) / 1_000_000.0);
      transactionList.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente " + originName));

      IO.println("---------------------------------------");

      long startTimeMap = System.nanoTime();
      Optional<Transaction> transactionMap = transactionListRepository.findByOriginName(originName);
      long endTimeMap = System.nanoTime();
      IO.println("Tempo de busca - Map (ms): " + (endTimeMap - startTimeMap) / 1_000_000.0);
      transactionMap.ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para o cliente " + originName));
    }
}
