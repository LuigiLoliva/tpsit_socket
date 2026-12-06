import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;


public class server {

    private ServerSocket serverSoc;
    private ArrayList<ObjectRap> list;
    private ReaderAndWriterCSV reader;
    private int ptVersion = 1; //variabile che traccia il numero di letture
    private ArrayList<ListUpdateListener> listeners = new ArrayList<ListUpdateListener>();
    

    public server(int port){
        try {
            serverSoc = new ServerSocket(port);
            System.out.println("Server avviato sulla porta " + port);
            reader = new ReaderAndWriterCSV("C:\\Users\\luigi\\Desktop\\EsercizioTPSITJava\\data\\lost.csv"); //lettura file
            list = reader.ReadCsv();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    //metodi di aggiunta e rimozione dei listner
    public void subscribe(ListUpdateListener listener){
        listeners.add(listener);
    }

    public void unsubscribe(ListUpdateListener listener){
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

    public ArrayList<ObjectRap> getList(){
        return this.list;
    }

    /*
    #################################################################
    #############AGGIORNAMENTO#######################################
    #################################################################
     */

    //sycn evita che due client aggiornino insieme
    public synchronized ObjectRap UpdateList(String color, String brand, String type) {
        //aggiungo l'oggetto (valueOf lancia un'eccezione se il tipo non esiste)
        // crea e registra il nuovo oggetto
        ObjectRap nuovo = new ObjectRap(ObjectType.valueOf(type), color, brand);
        this.list.add(nuovo);

        //aggiorno la versione PRIMA di avvisare
        this.ptVersion++;

        //avviso tutti gli iscritti
        for (ListUpdateListener listener : listeners) {
            listener.onListUpdate(String.valueOf(nuovo.getId()));
        }

        //scrivo la lista su file
        reader.WriteCsv(this.list);

        return nuovo;   // l'handler lo usa per rispondere 200 al client
    }

    //sync evita che due client modifichino la lista insieme
    public synchronized boolean RemoveFromList(int id) {
        //cerco l'oggetto da ritirare
        ObjectRap trovato = null;
        for (ObjectRap o : this.list) {
            if (o.getId() == id) {
                trovato = o;
                break;
            }
        }

        //se non esiste (già ritirato da un altro client) non cambio niente
        if (trovato == null) {
            return false;   // l'handler risponde 404
        }

        //rimuovo l'oggetto
        this.list.remove(trovato);

        //aggiorno la versione PRIMA di avvisare
        this.ptVersion++;

        //avviso tutti gli iscritti
        for (ListUpdateListener listener : listeners) {
            listener.onListUpdate(String.valueOf(id));
        }

        //scrivo la lista su file
        reader.WriteCsv(this.list);

        return true;   // l'handler risponde 200 al client
    }

    public int getVersion(){
        return this.ptVersion;
    }

    public void updateList(){
        //scrivo la lista su file
        reader.WriteCsv(this.list);
    }
    
}
