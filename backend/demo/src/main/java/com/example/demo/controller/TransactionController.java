package com.example.demo.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import com.example.demo.service.TransactionService;
import com.example.demo.entity.Transaction;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    @Autowired
    private TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> req, Principal principal) {
        String fromUsername = principal.getName();
        String toUsername = (String) req.get("toUsername");
        Double amount = Double.valueOf(req.get("amount").toString());
        String result = transactionService.transfer(fromUsername, toUsername, amount);
        if (result.equals("Transfer successful.")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(result);
        }
    }

    @GetMapping("/history")
    public List<Transaction> history(Principal principal) {
        return transactionService.getHistory(principal.getName());
    }
}
