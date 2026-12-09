package vn.demo.bank;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false)
    private String username;
    @Column(nullable = false)
    private String password;
    private String fullName;
    @Column(unique = true, nullable = false)
    private String accountNumber;
    private long balance;
    private String email;

    public Account() {}
    public Account(String username, String password, String fullName, String accountNumber, long balance, String email) {
        this.username = username; this.password = password; this.fullName = fullName;
        this.accountNumber = accountNumber; this.balance = balance; this.email = email;
    }
    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getAccountNumber() { return accountNumber; }
    public long getBalance() { return balance; }
    public void setBalance(long balance) { this.balance = balance; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
