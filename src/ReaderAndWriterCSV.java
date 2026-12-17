/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Legge e aggiorna la lista degli oggetti smarriti nel file CSV.
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

//questo file si occupera di leggere il file csv restituendo una lista di oggetto e aggiornarlo
public class ReaderAndWriterCSV {
    // campi della classe
    private String pathFile = "..\\data\\lost.csv";
    private final String firstLine = "ID,TYPE,COLOR,BRAND";

    // costruttore
    ReaderAndWriterCSV(String path) throws IOException {
        //imposta il file dei dati
        this.pathFile = path;
    }

    // lettura file
    public ArrayList<ObjectRap> ReadCsv() throws IOException {
        ArrayList<ObjectRap> list = new ArrayList<>();
        Path path = Paths.get(pathFile);

        if (!Files.exists(path)) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(pathFile))) {
            String header = br.readLine();
            if (header == null || !firstLine.equals(header.trim())) {
                System.out.println("Intestazione CSV non valida: " + path);
                return list;
            }

            String line;
            int lineNumber = 1;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] fields = line.split(",", -1); //il -1 mantiene l'ultimo campo dopo la virgola
                if (fields.length == 4) {
                    try {
                        int id = Integer.parseInt(fields[0].trim());
                        ObjectType type = ObjectType.valueOf(fields[1].trim());
                        String color = fields[2].trim();
                        String brand = fields[3].trim();

                        if (id <= 0 || color.isEmpty() || brand.isEmpty()
                                || color.contains("|") || brand.contains("|")) {
                            throw new IllegalArgumentException("dati non validi");
                        }

                        list.add(new ObjectRap(id, type, color, brand));
                    } catch (RuntimeException e) {
                        System.out.println("Riga CSV ignorata " + lineNumber
                                + " in " + path + ": " + e.getMessage());
                    }
                } else {
                    System.out.println("Riga CSV ignorata " + lineNumber
                            + " in " + path + ": numero di campi non valido");
                }
            }
        }
        return list;
    }

    public boolean WriteCsv(ArrayList<ObjectRap> a) {
        Path path = Paths.get(pathFile);
        try {
            //creo le cartelle che stanno tra me e il file se queste non estistono
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(pathFile, false))) {
                bw.write(firstLine);
                bw.newLine();

                for (ObjectRap object : a) {
                    bw.write(object.getId() + ","
                            + object.getType() + ","
                            + object.getColor() + ","
                            + object.getBrand());
                    bw.newLine();
                }
            }

            return true;
        } catch (IOException | RuntimeException e) {
            System.out.println("Errore durante la scrittura del CSV: " + e.getMessage());
            return false;
        }
    }
}
