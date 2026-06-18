package br.com.zenon;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {
  void main() {
    TransactionReport transactionReport = new TransactionReport();
    TransactionReport.Statistics statistics = transactionReport.generateReport("data/Arquivo.csv");

    Locale locale = Locale.forLanguageTag("en-US");
    NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);

    ResourceBundle reports = ResourceBundle.getBundle("report", locale);

    long totalTransactions = statistics.totalTransactions();
    long totalFrauds = statistics.totalFrauds();
    BigDecimal totalAmount = statistics.totalAmount();

    IO.println("""
        %s: %d
        %s: %d
        %s: %s
        """.formatted(
              reports.getString("totalTransactions"), totalTransactions,
              reports.getString("totalFrauds"), totalFrauds,
              reports.getString("totalAmount"), currencyFormatter.format(totalAmount)));

  }
}
