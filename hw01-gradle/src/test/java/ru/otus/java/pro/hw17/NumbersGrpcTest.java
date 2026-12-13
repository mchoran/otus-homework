package ru.otus.java.pro.hw17;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import ru.otus.java.pro.hw17.client.ClientStreamObserver;
import ru.otus.java.pro.hw17.client.NumbersClient;
import ru.otus.java.pro.hw17.generated.NumberRequest;
import ru.otus.java.pro.hw17.generated.NumberResponse;
import ru.otus.java.pro.hw17.generated.NumbersServiceGrpc;
import ru.otus.java.pro.hw17.server.NumbersServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NumbersGrpcTest {

    @Test
    void serverStreamsFromFirstPlusOneToLast() throws Exception {
        Server server = ServerBuilder.forPort(0)
                .addService(new NumbersServiceImpl(0))
                .build()
                .start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort())
                .usePlaintext()
                .build();
        try {
            List<Integer> values = new ArrayList<>();
            CountDownLatch done = new CountDownLatch(1);
            NumbersServiceGrpc.newStub(channel).generateNumbers(
                    NumberRequest.newBuilder().setFirstValue(0).setLastValue(5).build(),
                    new StreamObserver<>() {
                        @Override
                        public void onNext(NumberResponse response) {
                            values.add(response.getValue());
                        }

                        @Override
                        public void onError(Throwable error) {
                            done.countDown();
                        }

                        @Override
                        public void onCompleted() {
                            done.countDown();
                        }
                    });

            assertTrue(done.await(5, TimeUnit.SECONDS));
            assertEquals(List.of(1, 2, 3, 4, 5), values);
        } finally {
            channel.shutdownNow();
            server.shutdownNow();
        }
    }

    @Test
    void serverValueIsAppliedOnceAndOnlyTheLatestOneIsKept() {
        ClientStreamObserver observer = new ClientStreamObserver();
        observer.onNext(NumberResponse.newBuilder().setValue(2).build());
        observer.onNext(NumberResponse.newBuilder().setValue(3).build());

        int current = 0;
        current = NumbersClient.nextCurrentValue(current, observer.takeLastValue());
        assertEquals(4, current);

        current = NumbersClient.nextCurrentValue(current, observer.takeLastValue());
        assertEquals(5, current);
    }
}
