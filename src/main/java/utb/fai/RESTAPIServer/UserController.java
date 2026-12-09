package utb.fai.RESTAPIServer;

import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserRepository repository;

    public UserController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MyUser> getUsers() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<MyUser> getUser(@PathVariable("id") Long id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @GetMapping("/search")
    public List<MyUser> search(@RequestParam(name = "name", required = false) String name,
                               @RequestParam(name = "email", required = false) String email,
                               @RequestParam(name = "phoneNumber", required = false) String phoneNumber) {
        return repository.findAll().stream()
            .filter(user -> containsIgnoreCase(user.getName(), name))
            .filter(user -> containsIgnoreCase(user.getEmail(), email))
            .filter(user -> phoneNumber == null || user.getPhoneNumber().contains(phoneNumber))
            .toList();
    }

    private boolean containsIgnoreCase(String value, String filter) {
        return filter == null || value.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT));
    }

    @PostMapping
    public ResponseEntity<MyUser> create(@RequestBody MyUser user) {
        if (!user.isUserDataValid()) return ResponseEntity.badRequest().build();
        user.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.saveAndFlush(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MyUser> update(@PathVariable("id") Long id, @RequestBody MyUser user) {
        var existing = repository.findById(id);
        if (existing.isEmpty()) return ResponseEntity.notFound().build();
        if (!user.isUserDataValid()) return ResponseEntity.badRequest().build();
        MyUser saved = existing.get();
        saved.setName(user.getName());
        saved.setEmail(user.getEmail());
        saved.setPhoneNumber(user.getPhoneNumber());
        return ResponseEntity.ok(repository.saveAndFlush(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MyUser> delete(@PathVariable("id") Long id) {
        var existing = repository.findById(id);
        if (existing.isEmpty()) return ResponseEntity.badRequest().build();
        repository.delete(existing.get());
        return ResponseEntity.ok(existing.get());
    }

    @DeleteMapping
    public ResponseEntity<List<MyUser>> deleteAll() {
        repository.deleteAllInBatch();
        return ResponseEntity.ok(List.of());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Void> databaseError(DataAccessException exception) {
        return ResponseEntity.badRequest().build();
    }
}
