// JEP 512 (Java 25, finalno): Compact Source Files and Instance Main Methods
// Nema deklaracije klase, nema "public static", nema String[] args.
// Pokrenite izravno bez prevođenja:   java src/main/java/Pozdrav.java
// Klasa java.lang.IO nudi jednostavan ulaz/izlaz za početnike.

void main() {
    IO.println("Pozdrav s tečaja napredne Jave!");
    var jezici = List.of("Java", "Kotlin", "Scala");   // java.base se uvozi automatski
    for (var j : jezici) {
        IO.println(" - " + j);
    }
}
