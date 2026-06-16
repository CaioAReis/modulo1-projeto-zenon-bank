package br.com.zenon;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record FraudAnalyzer(List<Transaction> list) {

  public long countFrauds() {
    return this.list.stream().filter(Transaction::isFraud).count();
  }

  public List<Transaction> topThreeFraudsAmount() {
    return this.list.stream().sorted(Comparator.comparing(Transaction::amount).reversed()).limit(3).collect(Collectors.toList());
  }

  public List<Customer> topFiveCustomersFlagged() {
    return this.list.stream().sorted(Comparator.comparing(Transaction::amount).reversed()).map(Transaction::origin).distinct().limit(5).collect(Collectors.toList());
  }

  public BigDecimal prejudice() {
    return this.list.stream().filter(Transaction::isFraud).map(Transaction::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
  }

  public void FraudsByType() {
    this.list.stream().filter(Transaction::isFraud).collect(Collectors.groupingBy(Transaction::type, Collectors.counting())).forEach((type, count) -> {
      IO.println(" - " + type + ": " + count);
    });
  }
}
