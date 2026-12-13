package pl.projekt.biblioteka;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// dodaje kilka ksiazek na start, jak baza jest pusta
@Component
public class DaneStartowe implements CommandLineRunner {

    private final KsiazkaRepository repo;

    public DaneStartowe(KsiazkaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            repo.save(new Ksiazka("Lalka", "Boleslaw Prus", 1890));
            repo.save(new Ksiazka("Pan Tadeusz", "Adam Mickiewicz", 1834));
            repo.save(new Ksiazka("Solaris", "Stanislaw Lem", 1961));
        }
    }
}
