package pl.projekt.biblioteka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class KsiazkaController {

    private final KsiazkaRepository repo;

    @Value("${app.wersja:dev}")
    private String wersja;

    @Value("${app.srodowisko:local}")
    private String srodowisko;

    public KsiazkaController(KsiazkaRepository repo) {
        this.repo = repo;
    }

    // informacja o wersji - przydatne zeby sprawdzic co jest wdrozone
    @GetMapping("/info")
    public Map<String, String> info() {
        return Map.of("aplikacja", "biblioteka", "wersja", wersja, "srodowisko", srodowisko);
    }

    @GetMapping("/ksiazki")
    public List<Ksiazka> wszystkie(@RequestParam(required = false) String autor) {
        if (autor != null) {
            return repo.findByAutorContainingIgnoreCase(autor);
        }
        return repo.findAll();
    }

    @GetMapping("/ksiazki/{id}")
    public ResponseEntity<Ksiazka> jedna(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/ksiazki")
    public ResponseEntity<Ksiazka> dodaj(@RequestBody Ksiazka k) {
        if (k.getTytul() == null || k.getTytul().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(k));
    }

    @PutMapping("/ksiazki/{id}/wypozycz")
    public ResponseEntity<Ksiazka> wypozycz(@PathVariable Long id) {
        Ksiazka k = repo.findById(id).orElse(null);
        if (k == null) {
            return ResponseEntity.notFound().build();
        }
        if (k.isWypozyczona()) {
            // juz wypozyczona
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        k.setWypozyczona(true);
        return ResponseEntity.ok(repo.save(k));
    }

    @PutMapping("/ksiazki/{id}/zwroc")
    public ResponseEntity<Ksiazka> zwroc(@PathVariable Long id) {
        Ksiazka k = repo.findById(id).orElse(null);
        if (k == null) {
            return ResponseEntity.notFound().build();
        }
        k.setWypozyczona(false);
        return ResponseEntity.ok(repo.save(k));
    }

    @DeleteMapping("/ksiazki/{id}")
    public ResponseEntity<Void> usun(@PathVariable Long id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
