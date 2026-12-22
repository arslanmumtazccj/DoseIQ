package src.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class InMemoryRepository<T> implements DataRepository<T> {
    private final List<T> store = new ArrayList<>();
    private final Function<T, String> codeExtractor;

    public InMemoryRepository(Function<T, String> codeExtractor) {
        this.codeExtractor = codeExtractor;
    }

    @Override
    public List<T> load() {
        return new ArrayList<>(store);
    }

    @Override
    public void save(List<T> items) {
        store.clear();
        store.addAll(items);
    }

    @Override
    public Optional<T> findByCode(String code) {
        return store.stream()
                .filter(item -> codeExtractor.apply(item).equalsIgnoreCase(code))
                .findFirst();
    }
}
