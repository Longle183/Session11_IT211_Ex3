package btvn.ex3;

import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findById(String id);
}