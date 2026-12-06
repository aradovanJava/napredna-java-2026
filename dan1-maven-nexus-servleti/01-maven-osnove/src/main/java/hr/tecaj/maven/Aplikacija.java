package hr.tecaj.maven;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Jednostavna aplikacija koja demonstrira korištenje vanjske biblioteke
 * (Apache Commons Lang) i resource filteringa u Mavenu.
 */
public class Aplikacija {

    public static void main(String[] args) throws IOException {
        Properties p = new Properties();
        try (InputStream in = Aplikacija.class.getResourceAsStream("/aplikacija.properties")) {
            p.load(in);
        }
        System.out.println("Aplikacija: " + p.getProperty("aplikacija.naziv"));
        System.out.println("Verzija:    " + p.getProperty("aplikacija.verzija"));
        System.out.println("Okruženje:  " + p.getProperty("aplikacija.okruzenje"));

        TekstUtil util = new TekstUtil();
        System.out.println(util.naslov("dobrodošli na tečaj napredne jave"));
        System.out.println("Inicijali: " + util.inicijali("Ivan Horvat Kovač"));
    }
}
