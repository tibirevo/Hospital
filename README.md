# Hospital Management System

Webanwendung zur Verwaltung eines Krankenhausnetzwerks – einschließlich Krankenhäusern, Abteilungen, Zimmern, medizinischem Personal (Ärzte und Pflegekräfte), Patienten, Terminen und Personalzuweisungen.

## Technologien

- **Sprache & Framework:** Java 17, Spring Boot 4, Spring MVC
- **Frontend:** Thymeleaf, HTML5, CSS3 (lokales Stylesheet, offline-fähig)
- **Persistenz:**
    - In-Memory (`memory`)
    - JSON-Dateien mit Jackson (`file`)
    - MySQL 8+ mit Spring Data JPA & Hibernate (`mysql`)
- **Validierung & Tests:** Jakarta Bean Validation (`@Valid`), JUnit 5
- **Build-Tool:** Apache Maven

## Architektur & Datenmodell

Das Projekt folgt einer klassischen Schichtenarchitektur (`controller`, `service`, `repository`, `model`, `config`). Der Datenzugriff ist über ein generisches `CrudRepository<T>`-Interface vollständig von der Service- und Controller-Schicht entkoppelt.

Das Domänenmodell umfasst **8 Kernentitäten** (abgebildet auf **9 Tabellen** in MySQL):
- `Hospital` → `Department` → `Room`
- `MedicalStaff` (Basisklasse) → `Doctor` & `Nurse` (Vererbung)
- `Patient` → `Appointment`
- `MedicalStaffAppointment` (explizite Zwischentabelle für die *Many-to-Many*-Beziehung zwischen Personal und Terminen)

Beim Start befüllt der `DataInitializer` jede leere Datenquelle automatisch mit je **10 konsistenten Datensätzen** pro Entität.

## Voraussetzungen

- **JDK 17** oder neuer
- **Maven 3.9+** (alternativ der enthaltene Maven Wrapper `./mvnw` bzw. `mvnw.cmd`)
- **MySQL Server 8+** (nur für das Profil `mysql` erforderlich; `memory` und `file` starten ohne laufenden MySQL-Server)

## Konfiguration & Start der drei Spring-Profile

Nach dem Start ist die Anwendung unter **http://localhost:8080/** erreichbar. Das aktive Profil wird direkt auf dem Dashboard angezeigt und kann entweder in `src/main/resources/application.properties` (`spring.profiles.active=...`) oder per Kommandozeile gewählt werden.

### 1. Profil `memory` (In-Memory – ohne MySQL lauffähig)

Speichert alle Daten temporär im Arbeitsspeicher. Nach jedem Neustart werden die 10 Anfangsdatensätze pro Entität neu geladen.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=memory
```

Oder in `src/main/resources/application.properties`:
```properties
spring.profiles.active=memory
```

### 2. Profil `file` (JSON-Dateien – ohne MySQL lauffähig)

Speichert alle Änderungen persistent in lokalen JSON-Dateien (inkl. `LocalDate`- und `LocalDateTime`-Unterstützung via Jackson). Änderungen bleiben über Neustarts hinweg erhalten.

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=file
```

Oder in `src/main/resources/application.properties`:
```properties
spring.profiles.active=file
```

### 3. Profil `mysql` (Relationale Datenbank mit MySQL & JPA)

1. Sicherstellen, dass der lokale MySQL-Server auf Port `3306` läuft.
2. Zugangsdaten in `src/main/resources/application-mysql.properties` anpassen:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/hospital_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=root
   spring.datasource.password=IHR_PASSWORT
   spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   spring.jpa.properties.hibernate.format_sql=true
   ```
3. Anwendung starten:
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

Die Datenbank `hospital_db`, alle 9 Tabellen inklusive Fremdschlüssel-Constraints sowie die Initialdaten werden beim ersten Start automatisch erstellt.

## Funktionen

- **Vollständiges CRUD & Detailnavigation:** Erstellen, Anzeigen, Bearbeiten und Löschen (mit Bestätigungsdialog) für alle 8 Entitäten sowie direkte Verlinkung aller verknüpften Objekte auf den `Details`-Seiten.
- **Kombinierbare Backend-Filterung:** Mindestens zwei frei kombinierbare Filterkriterien pro Entität, Trefferzähler, Empty-State-Hinweis sowie `Reset`-Button.
- **Backend-Sortierung:** Auf- und absteigende Sortierung (`▲` / `▼`) über die Tabellenköpfe unter vollständiger Beibehaltung der aktiven Filter (und umgekehrt).
- **Validierung & Fehlerbehandlung:** Feldvalidierung (`@NotBlank`, `@Past`, `@FutureOrPresent` etc.) und Geschäftslogik-Fehlermeldungen direkt im Formular sowie Erfolgsbenachrichtigungen nach CRUD-Aktionen – ohne *Whitelabel Error Pages*.
- **Erweiterte Geschäftslogik:**
    - Automatische Synchronisation des Zimmerstatus (`AVAILABLE` / `OCCUPIED`) anhand der aktiven `SCHEDULED`-Termine
    - Prüfung von Zimmerzugehörigkeit zur Abteilung und maximaler Zimmerkapazität (inkl. Schutz vor Kapazitätsreduzierung unter die aktuelle Auslastung)
    - Verhinderung von Doppelbuchungen für Patienten sowie Zeitkonflikten beim medizinischen Personal (max. 5 Personen pro Termin, keine Zuweisung zu `CANCELLED`-Terminen)
    - Schutz vor ungültigen Statusübergängen (`COMPLETED` → `CANCELLED`)
    - Eindeutigkeitsprüfungen (u. a. Krankenhaus pro Stadt, Abteilung pro Krankenhaus, Zimmernummer pro Abteilung, ärztliche Lizenznummer, gemeinsame ID-Prüfung zwischen `Doctor` und `Nurse`)
    - Kontrollierte Kaskadenlöschungen über die gesamte Entitätshierarchie ohne zirkuläre Bean-Abhängigkeiten

## Tests ausführen

```bash
mvn test
```

## Autoren

- Tiberiu Gagea
- Luca Fratila