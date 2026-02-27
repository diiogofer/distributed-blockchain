package io.github.diiogofer.blockchain.node.domain;

import io.github.diiogofer.blockchain.contract.CreateWalletResponse;

public class NodeState {
    
    // TODO Declare state maintained by each node
    // - The set of wallets, indexed by their identifiers, and their owner user identifiers (including the 'bc' wallet)
    // - The balance of each wallet
    // - The transaction ledger (first a chain of individual transactions, later a chain of blocks)

    public NodeState() {
        // TODO
    }

    public void createWallet(String userId, String walletId) {
        // TODO

        System.out.println("NodeState: createWallet called!\n" + userId + "\n" + walletId);
    }

    public void deleteWallet(String userId, String walletId) {
        // TODO
        System.out.println("NodeState: deleteWallet called!\n" + userId + "\n" + walletId); 
    }

    public void transfer(String srcUserId, String srcWalletId, String dstWalletId, Long amount) {
        // TODO
    }

    public long readBalance(String walletId) {
        // TODO
        return -1L;
    }

    // TODO Add other operations (e.g., getBlockchainState)

}
