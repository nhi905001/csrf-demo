package vn.demo.bank;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class MoneyTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fromAccount;
    private String toAccount;
    private long amount;
    private String note;
    private LocalDateTime createdAt = LocalDateTime.now();

    public MoneyTransaction() {}
    public MoneyTransaction(String fromAccount, String toAccount, long amount, String note) {
        this.fromAccount = fromAccount; this.toAccount = toAccount; this.amount = amount; this.note = note;
    }
    public Long getId() { return id; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public long getAmount() { return amount; }
    public String getNote() { return note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
