package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class TransactionProcessor {
    private static final Logger logger = LoggerFactory.getLogger(TransactionProcessor.class);

    private final UserRepository userRepository;
    private final TransactionRecordRepository transactionRecordRepository;
    private final RestTemplate restTemplate;

    public TransactionProcessor(UserRepository userRepository, TransactionRecordRepository transactionRecordRepository, RestTemplateBuilder restTemplateBuilder) {
        this.userRepository = userRepository;
        this.transactionRecordRepository = transactionRecordRepository;
        this.restTemplate = restTemplateBuilder.build();
    }

    @Transactional
    public void process(Transaction tx) {
        if (tx == null) {
            return;
        }

        Optional<UserRecord> senderOpt = userRepository.findById(tx.getSenderId());
        Optional<UserRecord> recipientOpt = userRepository.findById(tx.getRecipientId());

        if (senderOpt.isEmpty() || recipientOpt.isEmpty()) {
            return;
        }

        UserRecord sender = senderOpt.get();
        UserRecord recipient = recipientOpt.get();

        if (sender.getBalance() < tx.getAmount()) {
            return;
        }

        // Call the external API
        float incentiveAmount = 0.0f;
        try {
            Incentive incentiveInfo = restTemplate.postForObject("http://localhost:8080/incentive", tx, Incentive.class);
            if (incentiveInfo != null) {
                incentiveAmount = incentiveInfo.getAmount();
            }
        } catch (Exception e) {
            logger.error("Failed to fetch incentive for transaction: {}", tx, e);
        }

        sender.setBalance(sender.getBalance() - tx.getAmount());
        recipient.setBalance(recipient.getBalance() + tx.getAmount() + incentiveAmount);

        // Persist changes and record the transaction.
        userRepository.save(sender);
        userRepository.save(recipient);
        transactionRecordRepository.save(new TransactionRecord(sender, recipient, tx.getAmount(), incentiveAmount));

        // Helpful for TaskThree: trace waldorf (id=5 in provided seed data).
        userRepository.findById(5L).ifPresent(w ->
                logger.info("TASK_THREE_WALDORF_BALANCE={}", w.getBalance())
        );

        // Task Four: trace wilbur (id=9 in provided seed data).
        userRepository.findById(9L).ifPresent(w ->
                logger.info("TASK_FOUR_WILBUR_BALANCE={}", w.getBalance())
        );
    }
}

