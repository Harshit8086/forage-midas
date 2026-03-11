package com.jpmc.midascore.kafka;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.service.TransactionProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class TransactionListener {
    private static final Logger logger = LoggerFactory.getLogger(TransactionListener.class);

    // Simple in-memory capture to make debugging / verification easy.
    private final List<Transaction> received = Collections.synchronizedList(new ArrayList<>());

    private final TransactionProcessor transactionProcessor;

    public TransactionListener(TransactionProcessor transactionProcessor) {
        this.transactionProcessor = transactionProcessor;
    }

    @KafkaListener(topics = "${general.kafka-topic}")
    public void onTransaction(Transaction transaction) {
        received.add(transaction);
        logger.info("received transaction: {}", transaction);
        if (received.size() <= 4) {
            logger.info("TASK_TWO_AMOUNT_{}={}", received.size(), transaction.getAmount());
        }

        transactionProcessor.process(transaction);
    }

    public List<Transaction> getReceived() {
        return received;
    }
}

