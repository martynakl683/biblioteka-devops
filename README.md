# Biblioteka - projekt DevOps

Prosta aplikacja w Javie (Spring Boot) do zarzadzania ksiazkami w bibliotece:
dodawanie ksiazek, wypozyczanie i zwracanie. Aplikacja jest budowana i wdrazana
automatycznie przez pipeline w Jenkinsie.

## Technologie
- Java 17, Spring Boot, Spring Data JPA
- PostgreSQL (w kontenerze), H2 do testow
- Docker, Docker Compose
- Jenkins (Pipeline as Code - Jenkinsfile)

## Uruchomienie lokalnie (bez Jenkinsa)
```
docker build -t biblioteka:latest .
docker compose -p biblioteka-dev up -d
```
Aplikacja: http://localhost:8081

## Pipeline (Jenkinsfile)
Etapy:
1. **Checkout** - pobranie kodu z GitHuba
2. **Testy** - testy jednostkowe (JUnit) w kontenerze z Mavenem
3. **Budowanie obrazu** - obraz Docker z wersja `1.0.<numer builda>`
4. **Wdrozenie** - `docker compose` (aplikacja + baza Postgres)
5. **Sprawdzenie** - smoke test przez `/actuator/health`

Parametry:
- `SRODOWISKO` - `dev` (port 8081) albo `prod` (port 8082)
- `SYMULUJ_BLAD` - celowo psuje wdrozenie, zeby pokazac automatyczny rollback

Jesli wdrozenie sie nie uda, pipeline sam przywraca poprzednia dzialajaca wersje.

## API
| Metoda | Adres | Opis |
|---|---|---|
| GET | /api/ksiazki | lista ksiazek (opcjonalnie `?autor=`) |
| GET | /api/ksiazki/{id} | jedna ksiazka |
| POST | /api/ksiazki | dodanie ksiazki |
| PUT | /api/ksiazki/{id}/wypozycz | wypozyczenie |
| PUT | /api/ksiazki/{id}/zwroc | zwrot |
| DELETE | /api/ksiazki/{id} | usuniecie |
| GET | /api/info | wersja i srodowisko |
