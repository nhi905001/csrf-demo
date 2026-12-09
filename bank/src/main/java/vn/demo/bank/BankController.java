package vn.demo.bank;

import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class BankController {

    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    public BankController(AccountRepository accounts, TransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    @GetMapping("/")
    public String home() { return "redirect:/dashboard"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        Account me = accounts.findByUsername(principal.getName()).orElseThrow();
        model.addAttribute("me", me);
        model.addAttribute("history",
            transactions.findByFromAccountOrToAccountOrderByCreatedAtDesc(me.getAccountNumber(), me.getAccountNumber()));
        return "dashboard";
    }

    // Xử lý chuyển tiền: CHỈ dựa vào phiên đăng nhập (cookie).
    // Khi CSRF bị tắt, bất kỳ trang nào cũng có thể gửi POST này thay người dùng.
    @PostMapping("/transfer")
    @Transactional
    public String transfer(@RequestParam String toAccount,
                           @RequestParam long amount,
                           @RequestParam(required = false, defaultValue = "") String note,
                           Principal principal,
                           RedirectAttributes flash) {
        Account from = accounts.findByUsername(principal.getName()).orElseThrow();
        Account to = accounts.findByAccountNumber(toAccount.trim()).orElse(null);

        if (to == null) {
            flash.addFlashAttribute("error", "Không tìm thấy số tài khoản nhận.");
        } else if (to.getId().equals(from.getId())) {
            flash.addFlashAttribute("error", "Không thể chuyển cho chính mình.");
        } else if (amount <= 0) {
            flash.addFlashAttribute("error", "Số tiền phải lớn hơn 0.");
        } else if (amount > from.getBalance()) {
            flash.addFlashAttribute("error", "Số dư không đủ.");
        } else {
            from.setBalance(from.getBalance() - amount);
            to.setBalance(to.getBalance() + amount);
            transactions.save(new MoneyTransaction(from.getAccountNumber(), to.getAccountNumber(), amount, note));
            flash.addFlashAttribute("success", "Chuyển tiền thành công.");
        }
        return "redirect:/dashboard";
    }

    // Đổi email nhận thông báo / dùng để khôi phục mật khẩu.
    // Giống /transfer: chỉ dựa vào phiên đăng nhập, không hỏi lại mật khẩu hiện tại.
    // Đây là endpoint minh họa kịch bản CSRF "đổi email -> chiếm tài khoản" (mục 3.2.1).
    @PostMapping("/change-email")
    @Transactional
    public String changeEmail(@RequestParam String newEmail,
                              Principal principal,
                              RedirectAttributes flash) {
        Account me = accounts.findByUsername(principal.getName()).orElseThrow();

        if (newEmail == null || !newEmail.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            flash.addFlashAttribute("emailError", "Email không hợp lệ.");
        } else {
            String oldEmail = me.getEmail();
            me.setEmail(newEmail.trim());
            flash.addFlashAttribute("emailSuccess",
                "Đã đổi email nhận thông báo từ " + oldEmail + " sang " + newEmail.trim() + ".");
        }
        return "redirect:/dashboard";
    }
}
