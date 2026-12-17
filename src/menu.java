/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Mostra il menu principale e restituisce la scelta dell'utente.
 */

import java.util.Scanner;

public class menu {
    private static final Scanner input = new Scanner(System.in);

    public static String showMenu() {
        while (true) {
            System.out.println("\n1. Inserisci oggetto");
            System.out.println("2. Ritira oggetto");
            System.out.println("3. Chiedi aggiornamenti");
            System.out.println("4. Mostra lista");
            System.out.println("0. Esci");
            System.out.print("Scelta: ");

            String choice = input.nextLine().trim();
            if (choice.matches("[0-4]")) {
                return choice;
            }

            System.out.println("Scelta non valida.");
        }
    }
}
