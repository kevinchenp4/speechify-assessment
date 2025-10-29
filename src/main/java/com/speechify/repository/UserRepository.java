import com.speechify.model.User;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public interface UserRepository {
    CompletableFuture<Optional<User>> findById(String id);
    CompletableFuture<Optional<User>> findByEmail(String email);
    CompletableFuture<List<User>> findAll();
    CompletableFuture<User> save(User user);
    CompletableFuture<Boolean> update(User user);
    CompletableFuture<Boolean> delete(String id);
    CompletableFuture<Boolean> existsByEmail(String email);
}