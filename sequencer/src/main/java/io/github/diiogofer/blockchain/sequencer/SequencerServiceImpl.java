package io.github.diiogofer.blockchain.sequencer;
import io.grpc.stub.StreamObserver;
import io.github.diiogofer.blockchain.contract.BroadcastRequest;
import io.github.diiogofer.blockchain.contract.BroadcastResponse;
import io.github.diiogofer.blockchain.contract.DeliverTransactionRequest;
import io.github.diiogofer.blockchain.contract.DeliverTransactionResponse;
import io.github.diiogofer.blockchain.contract.SequencerServiceGrpc;

public class SequencerServiceImpl extends SequencerServiceGrpc.SequencerServiceImplBase {
    
    @Override
    public void broadcast(BroadcastRequest request, StreamObserver<BroadcastResponse> responseObserver) {
        BroadcastResponse response = null; // TODO
        // Send a single response through the stream.
        responseObserver.onNext(response);
		// Notify the client that the operation has been completed.
		responseObserver.onCompleted();
    }
    
    @Override
    public void deliverTransaction(DeliverTransactionRequest request, StreamObserver<DeliverTransactionResponse> responseObserver) {
        DeliverTransactionResponse response = null; // TODO
        // Send a single response through the stream.
        responseObserver.onNext(response);
		// Notify the client that the operation has been completed.
		responseObserver.onCompleted();
    }

} 