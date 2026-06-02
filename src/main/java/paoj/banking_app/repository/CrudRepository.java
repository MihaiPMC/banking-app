package paoj.banking_app.repository;

import java.util.List;
import java.util.Optional;

public interface CrudRepository<T, K>
{
    void create(T entity);

    Optional<T> read(K id);

    List<T> readAll();

    void update(T entity);

    void delete(K id);
}
