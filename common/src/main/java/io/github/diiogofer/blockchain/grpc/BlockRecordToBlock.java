package io.github.diiogofer.blockchain.grpc;

import io.github.diiogofer.blockchain.contract.Block;
import io.github.diiogofer.blockchain.record.BlockRecord;
import io.github.diiogofer.blockchain.record.TransactionRecord;

public abstract class BlockRecordToBlock {
    
    public static Block blockRecordToBlock(BlockRecord record) {
        Block.Builder builder = Block.newBuilder().setBlockNumber(record.getBlockNumber());

        for (TransactionRecord tx : record.getTransactions()) {
            builder.addTransactions(RecordToTransaction.recordToTransaction(tx));
        }

        return builder.build();
    }
}
