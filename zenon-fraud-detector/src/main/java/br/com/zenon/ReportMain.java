package br.com.zenon;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReportMain {
  void main(String[] args) {
    String language = (args.length > 0 ? args[0] : "pt");
    var locale = Locale.of(language);

    TransactionReport transactionReport = new TransactionReport();
    TransactionReport.Statistics statistics = transactionReport.generateReport("data/Arquivo.csv");

    NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(locale);
    NumberFormat numberFormatter = NumberFormat.getNumberInstance(locale);
    currencyFormatter.setCurrency(Currency.getInstance("USD"));

    ResourceBundle reports = ResourceBundle.getBundle("report", locale);

    String totalTransactions = numberFormatter.format(statistics.totalTransactions());
    String totalFrauds = numberFormatter.format(statistics.totalFrauds());
    String totalAmount = currencyFormatter.format(statistics.totalAmount());

    String msgTransactions = reports.getString("label.total.transactions");
    String msgFrauds = reports.getString("label.total.frauds");
    String msgAmount = reports.getString("label.total.amount");

    IO.println("""
        %s: %s
        %s: %s
        %s: %s
        """.formatted(
              msgTransactions, totalTransactions,
              msgFrauds, totalFrauds,
              msgAmount, totalAmount
    ));

  }
}
