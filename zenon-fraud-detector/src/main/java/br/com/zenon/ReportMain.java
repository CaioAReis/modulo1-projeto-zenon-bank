package br.com.zenon;

public class ReportMain {
  void main() {
    TransactionReport transactionReport = new TransactionReport();
    TransactionReport.Statistics statistics = transactionReport.generateReport("data/Arquivo.csv");

    IO.println("""
        Total de linhas: %d
        Total de fraudes: %d
        Valor total transacionado: %.2f
        """.formatted(statistics.totalTransactions(), statistics.totalFrauds(), statistics.totalAmount()));

  }
}
