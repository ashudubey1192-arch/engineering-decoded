import java.util.concurrent.*;

public class QuoteLab {
    public static void main(String[] args) throws Exception {
        Thread caller = Thread.currentThread();
        Runnable audit = () -> System.out.println("On caller? " +
            (Thread.currentThread() == caller));
        Thread worker = Thread.ofPlatform().unstarted(audit);
        worker.run();
        System.out.println(worker.getState());
        worker.start();
        worker.join();
        System.out.println(worker.getState());

        try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
            var entered = new CountDownLatch(1);
            var release = new CountDownLatch(1);
            var exited = new CountDownLatch(1);
            Callable<Integer> quote = () -> {
                try {
                    entered.countDown();
                    release.await();
                    return 8125;
                } finally {
                    exited.countDown();
                }
            };
            Future<Integer> f = pool.submit(quote);
            try {
                entered.await();
                try {
                    f.get(10, TimeUnit.MILLISECONDS);
                    throw new AssertionError("Gate was closed");
                } catch (TimeoutException expected) {
                    System.out.println("After timeout " + f.state());
                }
                System.out.println("Cancelled " + f.cancel(false));
                System.out.println("Task still inside " + (exited.getCount() == 1));
                try {
                    f.get();
                } catch (CancellationException expected) {
                    System.out.println("Result unavailable");
                }
            } finally {
                release.countDown();
            }
            exited.await();
            System.out.println("Fresh quote " + pool.submit(quote).get());
            Future<Integer> failed = pool.submit((Callable<Integer>) () -> {
                throw new java.io.IOException("Feed disconnected");
            });
            try {
                failed.get();
            } catch (ExecutionException e) {
                System.out.println(e.getCause());
            }
        }
    }
}
