package io.github.diiogofer.blockchain.client.grpc;

import io.grpc.stub.StreamObserver;
import io.github.diiogofer.blockchain.client.*;
import io.grpc.StatusRuntimeException;
import io.github.diiogofer.blockchain.contract.*;
import io.github.diiogofer.blockchain.debug.Debug;

public class ClientAsyncResponseObserver<Response> implements StreamObserver<Response> {
    
    private CommandProcessor processor;
    private String uuid;

    public ClientAsyncResponseObserver(CommandProcessor processor, String uuid) {
        this.processor = processor;
        this.uuid = uuid;
    }

    @Override
    public void onNext(Response response) {
        //Aqui deve estar o código a executar no caso de resposta normal
        String extraOutput = null;
        if (response instanceof ReadBalanceResponse){
            ReadBalanceResponse readResponse = (ReadBalanceResponse) response;
            extraOutput = String.valueOf(readResponse.getBalance());
            processor.setLastReadBlock(readResponse.getBlockNumber());
        }
        Debug.log("\n-----\nClient: Received async response of type: " + response.getClass().getSimpleName() + "!\n");
        processor.concludeOperation(uuid, extraOutput);
    }

    @Override
    public void onError(Throwable throwable) {
        processor.handleError(this.uuid, (StatusRuntimeException) throwable );
    }

    @Override
    public void onCompleted() {}
}


