package bg.tues.paytues.support;

import bg.tues.paytues.repository.UnitOfWork;

import java.util.function.Supplier;

/** В паметта няма транзакции: действието просто се изпълнява. */
public class DirectUnitOfWork implements UnitOfWork {

    @Override
    public <T> T execute(Supplier<T> work) {
        return work.get();
    }
}
