package bg.tues.paytues.repository;

import java.util.function.Supplier;

/**
 * Изпълнява няколко операции с хранилищата като едно цяло: или всички се записват, или нито една.
 * Ако вече тече такава операция, новата се присъединява към нея.
 */
public interface UnitOfWork {

    <T> T execute(Supplier<T> work);

    default void run(Runnable work) {
        execute(() -> {
            work.run();
            return null;
        });
    }
}
