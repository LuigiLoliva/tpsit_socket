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
            br.readLine(); //salta l'intestazione

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] fields = line.split(",", -1); //il -1 mantiene l'ultimo campo dopo la virgola
                if (fields.length == 4) {
                    list.add(new ObjectRap(
                            Integer.parseInt(fields[0].trim()),
                            ObjectType.valueOf(fields[1].trim()),
                            fields[2].trim(),
                            fields[3].trim()));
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
