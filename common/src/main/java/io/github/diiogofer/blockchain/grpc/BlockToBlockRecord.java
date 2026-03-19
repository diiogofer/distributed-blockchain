package io.github.diiogofer.blockchain.grpc;

import java.util.ArrayList;
import java.util.List;

import io.github.diiogofer.blockchain.contract.Block;
import io.github.diiogofer.blockchain.contract.Transaction;
import io.github.diiogofer.blockchain.record.BlockRecord;
import io.github.diiogofer.blockchain.record.TransactionRecord;

public abstract class BlockToBlockRecord {

    public static BlockRecord blockToBlockRecord(Block block) {
        List<TransactionRecord> transactions = new ArrayList<>();

        for (Transaction tx : block.getTransactionsList()) {
            transactions.add(TransactionToRecord.transactionToRecord(tx));
        }

        return new BlockRecord(block.getBlockNumber(), transactions);
    }
}
