# LogiCore 3PL

Σύστημα διαχείρισης παλετών και αποστολών για εταιρεία 3PL (Capstone Project, Ομάδα 5).
Υποδοχή παλέτας, ενοποίηση παραγγελιών ανά ΤΚ, επιλογή οχήματος, φύλλο οδηγιών και παλετοημέρες.

## Τι χρειάζεσαι
- Java 17 ή νεότερη (JDK)
- Maven 3.8+ (ή το ενσωματωμένο Maven του IntelliJ / Eclipse)
- MySQL 8+ (σχήμα στο `logicore_db.sql`)

## Πώς τρέχει
```bash
mvn verify          # compile + Checkstyle + tests + SpotBugs + coverage
mvn exec:java       # τρέχει το com.logicore.Main στο terminal
mvn exec:java -Dexec.args=gui   # το ίδιο πρόγραμμα με Swing GUI
mvn exec:java -Dexec.args="gui --memory"   # χωρίς βάση, δεδομένα μόνο στη μνήμη
```
Στο IntelliJ: File → Open → διαλέγεις τον φάκελο. Το αναγνωρίζει αυτόματα ως Maven project.

## Βάση δεδομένων (MySQL)
1. Τρέχεις το `logicore_db.sql` (π.χ. στο MySQL Workbench). Φτιάχνει τη βάση `logicore` και τους πίνακες.
2. Προαιρετικά τρέχεις το `db/logicore_demo_data.sql` για ένα έτοιμο σενάριο (παραλαβή, παραγγελία, φόρτωση).
3. Αντιγράφεις το `src/main/resources/db.properties.example` ως `db.properties` (στον ίδιο φάκελο ή
   στη ρίζα του project) και βάζεις τον χρήστη και τον κωδικό σου. Το `db.properties` δεν ανεβαίνει στο Git.
4. Τρέχεις την εφαρμογή. Στην εκκίνηση γράφει `Σύνδεση στη βάση ...`. Αν η βάση είναι άδεια, βάζει
   μόνη της τους χρήστες, τους πελάτες, τις θέσεις και τα φορτηγά της επίδειξης.

Χωρίς `db.properties`, ή αν η σύνδεση αποτύχει, η εφαρμογή τρέχει με δεδομένα στη μνήμη και το λέει
(στο terminal και στον τίτλο του παραθύρου). Τότε οι αλλαγές χάνονται στο κλείσιμο.

Πώς δουλεύει: το `DataStore` κρατά τα δεδομένα στη μνήμη για τις οθόνες και γράφει κάθε αλλαγή
στη βάση μέσω της `JdbcPersistence` (ένας DAO ανά πίνακα στο `dao/`). Οι ενέργειες με πολλές εγγραφές
(παραλαβή, παραγγελία, αλλαγή κατάστασης) γίνονται σε μία συναλλαγή: ή γράφονται όλες ή καμία.

Τα tests της βάσης (`MySqlPersistenceTest`) τρέχουν όταν δοθεί βάση δοκιμών με μεταβλητές περιβάλλοντος.
Η βάση αυτή σβήνεται και ξαναφτιάχνεται σε κάθε test, οπότε μη δώσεις τη `logicore`:
```bash
LOGICORE_TEST_DB_URL="jdbc:mysql://localhost:3306/logicore_test?createDatabaseIfNotExist=true" \
LOGICORE_TEST_DB_USER=root LOGICORE_TEST_DB_PASSWORD=... mvn verify
```
Στο GitHub Actions τρέχουν πάντα, με MySQL 8 ως service.

## Δομή
```
src/main/java/com/logicore/
├── model/     Οντότητες και enums (ενοποιημένο Domain Model, Τελικές Αποφάσεις 22/11)
├── service/   Επιχειρησιακοί κανόνες, έλεγχος ρόλων, δεδομένα (DataStore) και συναλλαγές
├── ui/        Εφαρμογή στο terminal (ConsoleApp, ConsoleInput)
│   └── swing/ Swing GUI: σύνδεση, κεντρικό παράθυρο και μία οθόνη ανά ενότητα του μενού
├── util/      Κοινοί έλεγχοι τιμών (Validation)
├── dao/       Βάση MySQL με JDBC: ένας DAO ανά πίνακα, JdbcPersistence, AppData (εκκίνηση)
└── Main.java  Σημείο εκκίνησης
src/main/resources/   Ρυθμίσεις (db.properties.example)
src/test/java/        JUnit 5 tests (ίδια packages με τον κώδικα)
config/               Κανόνες Checkstyle και SpotBugs
.github/              CI (GitHub Actions) και πρότυπο Pull Request
docs/                 Έγγραφα του project (Case Study, σχήμα βάσης)
logicore_db.sql       Σχήμα της βάσης (MySQL)
```

Χρήστες δοκιμής (κωδικός `1234`): `admin`, `clerk`, `warehouse`, `manager`.
Κάθε ρόλος βλέπει μόνο τις δικές του επιλογές στο μενού (Τ23).

Οι πρώτες κλάσεις του Σταμάτη (`Classes.Logicor`) φυλάσσονται στο branch
`archive/stamatis-classes-22-11` και θα μπουν στα packages όταν ξεκινήσει ο κώδικας.

## Κανόνες ομάδας
1. Κανείς δεν κάνει push απευθείας στο `main`.
2. Κάθε εργασία έχει branch με τον κωδικό Jira: `feature/LC-12-pallet-service`, `fix/LC-30-null-vehicle`.
3. Commit με τον κωδικό Jira μπροστά: `LC-12 Προσθήκη ελέγχου διπλής παλέτας`.
4. Pull Request προς `main`, με 1 έγκριση από άλλο μέλος και πράσινο build.
5. Πριν το PR τρέχεις `mvn verify` τοπικά.
6. Κωδικοί και αρχεία IDE δεν ανεβαίνουν ποτέ.
