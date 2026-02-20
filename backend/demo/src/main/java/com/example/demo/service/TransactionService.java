package com.example.demo.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import com.example.demo.entity.Transaction;
import com.example.demo.entity.User;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedException;

@Service
public class TransactionService {
    @Autowired
    private TransactionRepository transactionRepository;
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public String transfer(String fromUsername, String toUsername, Double amount) {
        if (fromUsername.equals(toUsername)) {
            throw new UnauthorizedException("Cannot transfer to self.");
        }
        if (amount == null || amount <= 0) {
            throw new UnauthorizedException("Invalid amount.");
        }
        User fromUser = userRepository.findByUsernameIgnoreCase(fromUsername);
        User toUser = userRepository.findByUsernameIgnoreCase(toUsername);
        if (fromUser == null || toUser == null) {
            throw new ResourceNotFoundException("User not found.");
        }
        if ("ADMIN".equalsIgnoreCase(fromUser.getRole()) || "ADMIN".equalsIgnoreCase(toUser.getRole())) {
            throw new UnauthorizedException("Admins cannot send or receive money.");
        }
        if (fromUser.getBalance() == null || fromUser.getBalance() < amount) {
            throw new UnauthorizedException("Insufficient balance.");
        }
        fromUser.setBalance(fromUser.getBalance() - amount);
        toUser.setBalance(toUser.getBalance() + amount);
        userRepository.save(fromUser);
        userRepository.save(toUser);
        Transaction tx = new Transaction();
        tx.setFromUser(fromUser);
        tx.setToUser(toUser);
        tx.setAmount(amount);
        tx.setStatus("SUCCESS");
        transactionRepository.save(tx);
        return "Transfer successful.";
    }

    public List<Transaction> getHistory(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username);
        if (user == null) throw new ResourceNotFoundException("User not found.");
        return transactionRepository.findByFromUserOrToUser(user, user);
    }
}
