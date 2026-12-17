/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Avvia il server, gestisce la lista e accetta le connessioni dei client.
 */

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Paths;
import java.util.ArrayList;


public class server {

    private ServerSocket serverSoc;
    private ArrayList<ObjectRap> list;
    private ReaderAndWriterCSV reader;
    private int ptVersion = 1; //variabile che traccia il numero di letture
    private ArrayList<ListUpdateListener> listeners = new ArrayList<ListUpdateListener>();
    

    public server(int port) throws IOException {
        reader = new ReaderAndWriterCSV(Paths.get("data", "lost.csv").toString());
        list = reader.ReadCsv();
        serverSoc = new ServerSocket(port);
        System.out.println("Server avviato sulla porta " + port);
    }


    //metodi di aggiunta e rimozione dei listner
    public synchronized void subscribe(ListUpdateListener listener){
        listeners.add(listener);
    }

    public synchronized void unsubscribe(ListUpdateListener listener){
        listeners.remove(listener);
    }

    public void listen() throws IOException {
        Socket socket = serverSoc.accept();
        System.out.println("Nuovo client connesso: " + socket.getInetAddress().getHostAddress() + ":" + socket.getPort());

        //gestione thread
        Thread thread = new Thread(new requestHandler(socket, this));
        thread.start();
    }

    public static void main(String[] args) {
        //creazione socket
        int serverPort = 53221;
        try {
            server server = new server(serverPort);
            // Il server continua ad accettare nuovi client
            while (true) {
                server.listen();
            }
        } catch (IOException e) {

            System.out.println("Errore durante l'avvio del server: " + e);
        }
    }

    public synchronized ArrayList<ObjectRap> getList(){
        return new ArrayList<ObjectRap>(this.list);
    }

    /*
    #################################################################
    #############AGGIORNAMENTO#######################################
    #################################################################
     */

    //sycn evita che due client aggiornino insieme
    public synchronized ObjectRap UpdateList(String color, String brand, String type) {
        //aggiungo l'oggetto (valueOf lancia un'eccezione se il tipo non esiste)
        //crea e registra il nuovo oggetto
        if (color == null || brand == null || color.trim().isEmpty()
                || brand.trim().isEmpty() || color.contains("|") || brand.contains("|")
                || color.contains(",") || brand.contains(",")) {
            throw new IllegalArgumentException("Colore o marca non validi");
        }

        ObjectRap nuovo = new ObjectRap(
                ObjectType.valueOf(type), color.trim(), brand.trim());
        this.list.add(nuovo);

        if (!reader.WriteCsv(this.list)) {
            this.list.remove(nuovo);
            return null;
        }

        this.ptVersion++;
        for (ListUpdateListener listener : new ArrayList<ListUpdateListener>(listeners)) {
            listener.onListUpdate(String.valueOf(nuovo.getId()));
        }

        return nuovo;   // l'handler lo usa per rispondere 200 al client
    }

    //sync evita che due client modifichino la lista insieme
    public synchronized boolean RemoveFromList(int id) {
        //cerco l'oggetto da ritirare
        ObjectRap trovato = null;
        int foundIndex = -1;
        for (ObjectRap o : this.list) {
            if (o.getId() == id) {
                trovato = o;
                foundIndex = this.list.indexOf(o);
                break;
            }
        }

        //se non esiste (già ritirato da un altro client) non cambio niente
        if (trovato == null) {
            return false;   // l'handler risponde 404
        }

        //rimuovo l'oggetto
        this.list.remove(trovato);

        if (!reader.WriteCsv(this.list)) {
            this.list.add(foundIndex, trovato);
            return false;
        }

        this.ptVersion++;
        for (ListUpdateListener listener : new ArrayList<ListUpdateListener>(listeners)) {
            listener.onListUpdate(String.valueOf(id));
        }

        return true;   // l'handler risponde 200 al client
    }

    public synchronized int getVersion(){
        return this.ptVersion;
    }

    public synchronized void updateList(){
        //scrivo la lista su file
        reader.WriteCsv(this.list);
    }
    
}
