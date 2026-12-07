package autograder;

import static org.junit.jupiter.api.Assertions.fail;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import javafx.application.Platform;

/** Autograder helper: starts JavaFX once without a screen and runs code on the JavaFX thread. */
final class FxTestSupport {

    private static boolean started = false;

    private FxTestSupport() {
    }

    static synchronized void startToolkit() throws InterruptedException {
        if (started) {
            return;
        }
        CountDownLatch ready = new CountDownLatch(1);
        try {
            Platform.startup(ready::countDown);
        } catch (IllegalStateException alreadyRunning) {
            ready.countDown();
        }
        Platform.setImplicitExit(false);
        if (!ready.await(20, TimeUnit.SECONDS)) {
            fail("JavaFX did not start.");
        }
        started = true;
    }

    static <T> T onFx(Callable<T> work, int timeoutSeconds) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> error = new AtomicReference<>();
        CountDownLatch done = new CountDownLatch(1);
        Platform.runLater(() -> {
            try {
                result.set(work.call());
            } catch (Throwable t) {
                error.set(t);
            } finally {
                done.countDown();
            }
        });
        if (!done.await(timeoutSeconds, TimeUnit.SECONDS)) {
            fail("Your game took too long to run " + timeoutSeconds
                    + " seconds of test play. Is there an endless loop (a while loop that never stops) in update or render?");
        }
        if (error.get() instanceof Error e) {
            throw e;
        }
        if (error.get() instanceof Exception e) {
            throw e;
        }
        return result.get();
    }
}
