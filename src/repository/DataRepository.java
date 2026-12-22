package src.repository;
import java.util.List;
import java.util.Optional;
import java.io.IOException;
    public interface DataRepository<T>{
        List<T> load() throws IOException;
        void save(List<T> items) throws IOException;
        Optional<T> findByCode(String code) throws IOException;





    }

