package pl.projekt.biblioteka;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KsiazkaRepository extends JpaRepository<Ksiazka, Long> {

    List<Ksiazka> findByAutorContainingIgnoreCase(String autor);
}
