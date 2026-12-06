package hr.tecaj.knjiznica.cli;

import hr.tecaj.knjiznica.model.Katalog;

/** Konzolna aplikacija koja koristi modul knjiznica-model. */
public class KnjiznicaCli {

    public static void main(String[] args) {
        Katalog katalog = new Katalog();
        katalog.dodaj("Povratak Filipa Latinovicza", "Miroslav Krleža", 1932, "978-953-0-1");
        katalog.dodaj("Zlato i srebro Zadra", "Marija Jurić Zagorka", 1913, "978-953-0-2");
        katalog.dodaj("Čudnovate zgode šegrta Hlapića", "Ivana Brlić-Mažuranić", 1913, "978-953-0-3");

        String pojam = args.length > 0 ? args[0] : "";
        System.out.println("Rezultati pretrage za '" + pojam + "':");
        katalog.trazi(pojam).forEach(k -> System.out.printf(" - %s (%s, %d)%n", k.naslov(), k.autor(), k.godinaIzdanja()));
    }
}
