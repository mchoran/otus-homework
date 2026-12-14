package ru.otus.java.pro.hw17.server;

import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.otus.java.pro.hw17.generated.NumberRequest;
import ru.otus.java.pro.hw17.generated.NumberResponse;
import ru.otus.java.pro.hw17.generated.NumbersServiceGrpc;

public class NumbersServiceImpl extends NumbersServiceGrpc.NumbersServiceImplBase {

    public static final long PAUSE_MILLIS = 2_000;

    private static final Logger log = LoggerFactory.getLogger(NumbersServiceImpl.class);

    private final long pauseMillis;

    public NumbersServiceImpl() {
        this(PAUSE_MILLIS);
    }

    public NumbersServiceImpl(long pauseMillis) {
        this.pauseMillis = pauseMillis;
    }

    @Override
    public void generateNumbers(NumberRequest request, StreamObserver<NumberResponse> responseObserver) {
        int first = request.getFirstValue();
        int last = request.getLastValue();
        log.info("request firstValue={} lastValue={}", first, last);
        try {
            for (int value = first + 1; value <= last; value++) {
                if (Context.current().isCancelled()) {
                    log.info("client cancelled the stream");
                    return;
                }
                responseObserver.onNext(NumberResponse.newBuilder().setValue(value).build());
                if (value < last && pauseMillis > 0) {
                    Thread.sleep(pauseMillis);
                }
            }
            responseObserver.onCompleted();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            responseObserver.onError(Status.CANCELLED.withCause(exception).asRuntimeException());
        } catch (RuntimeException exception) {
            responseObserver.onError(Status.INTERNAL.withCause(exception).asRuntimeException());
        }
    }
}
