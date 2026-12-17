/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Gestisce le richieste di un singolo client e invia gli aggiornamenti.
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class requestHandler implements Runnable, ListUpdateListener {
    private Socket socket;
    private server parent;
    private volatile boolean running = true;
    BufferedReader in;
    PrintWriter out;
    private int idS = 0; //utile per identificare in questa versione specifica ogni lista inviata (pure che appartengono alla stessa versione)

    public requestHandler(Socket socket, server parent) throws IOException {
        this.socket = socket;
        this.parent = parent; //usato per iscriversi alle call back, e leggere il rev number
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        out = new PrintWriter(socket.getOutputStream(), true);
        parent.subscribe(this); //mi iscrivo alle call back
    }

    public void SendList(){
        synchronized (parent) {
            // Invio iniziale della lista
            int version = parent.getVersion();
            ArrayList<ObjectRap> currentList = parent.getList();
            out.println(lostAndFoundPt.listStart(idS, version));
            for (ObjectRap o : currentList) {
                if (!running) {
                    return;
                }
                out.println(lostAndFoundPt.listItem(idS, o));
            }
            if (running) {
                out.println(lostAndFoundPt.listEnd(idS));
                idS++;
            }
        }
    }

    @Override
    public void run() {

        //Ciclo principale: legge le richieste e le risposte inviate dal client
        //gestisce i messaggi ricevuti dal client
        try {
            SendList();
            String line;
            while (running && (line = in.readLine()) != null) {
                String[] fields = lostAndFoundPt.parse(line);
                if (fields.length == 0) {
                    continue;
                }

                try {
                    switch (fields[0]) {
                        case "I00":
                            if (fields.length != 4) {
                                out.println(lostAndFoundPt.response(400, "Messaggio non valido"));
                                break;
                            }
                            out.println(HandleInsert(fields[2], fields[3], fields[1]));
                            break;
                        case "R00":
                            if (fields.length != 2) {
                                out.println(lostAndFoundPt.response(400, "Messaggio non valido"));
                                break;
                            }
                            out.println(HandleRemove(Integer.parseInt(fields[1])));
                            break;
                        case "R03":
                            if (fields.length != 2) {
                                out.println(lostAndFoundPt.response(400, "Messaggio non valido"));
                                break;
                            }
                            HandleInformation(Integer.parseInt(fields[1]));
                            break;
                        case "RSP":
                            handleResponse(fields);
                            break;
                        case "INT":
                            if (fields.length != 2) {
                                out.println(lostAndFoundPt.response(400, "Messaggio non valido"));
                                break;
                            }
                            socket.close();
                            return;
                        default:
                            out.println(lostAndFoundPt.response(400, "Messaggio non valido"));
                            break;
                    }
                } catch (NumberFormatException e) {
                    out.println(lostAndFoundPt.response(400, "Messaggio non valido"));
                }
            }
        } catch (IOException e) {
            if (!socket.isClosed()) {
                System.out.println("Errore nella lettura dalla socket: " + e.getMessage());
            }
        } finally {
            parent.unsubscribe(this);
            parent.updateList();
        }
    }

    private void handleResponse(String[] fields) {
        if (fields.length < 3) {
            System.out.println("Risposta non valida ricevuta dal client.");
            return;
        }

        String code = fields[1];
        String text = fields[2];

        switch (code) {
            case "200":
                System.out.println("Client: operazione riuscita (" + text + ")");
                break;
            case "304":
                break;
            case "400":
                System.out.println("Client: richiesta non valida (" + text + ")");
                break;
            case "404":
                System.out.println("Client: oggetto non trovato (" + text + ")");
                break;
            default:
                System.out.println("Codice di risposta non riconosciuto: " + code);
                break;
        }
    }

    public void ListSend(){
        SendList();
    }

    //gestione delle richieste di inserimento, rimozion e informazioni
    public String HandleInsert(String color, String Brand, String Type){
        try {
            ObjectRap nuovo = this.parent.UpdateList(color, Brand, Type);
            if (nuovo != null) {
                return lostAndFoundPt.response(200, "YES");
            }
            return lostAndFoundPt.response(400, "Errore durante il salvataggio");
        } catch (IllegalArgumentException e) {
            return lostAndFoundPt.response(400, e.getMessage());
        }
    }

    public String HandleRemove(int id){
        if (id <= 0) {
            return lostAndFoundPt.response(400, "ID non valido");
        }
        if (this.parent.RemoveFromList(id)) {
            return lostAndFoundPt.response(200, "YES");
        }
        return lostAndFoundPt.response(404, "Oggetto non trovato");
    }

    public void HandleInformation(int version){
        if (version < this.parent.getVersion()) {
            SendList();
        } else {
            out.println(lostAndFoundPt.response(304, "LI"));
        }
    }


    //metodo invocato quando la lista viene aggiornata, invia il client di appartenenza la notifica di aggiornamento
    @Override
    public void onListUpdate(String id) {
        int idObj = Integer.parseInt(id); //prendo l'id
        int version = parent.getVersion(); //versione che sarà stata aggiornata

        // cerco l'oggetto nella lista del server (già aggiornata)
        ObjectRap trovato = null;
        for (ObjectRap o : parent.getList()) {
            if (o.getId() == idObj) {
                trovato = o;
                break;
            }
        }

        if (trovato != null) {
            out.println(lostAndFoundPt.notifyAdded(version, trovato));    // N00|VERSION|ID|TYPE|COLOR|BRAND
        } else {
            out.println(lostAndFoundPt.notifyRemoved(version, idObj));    // N01|VERSION|ID
        }
    }
    //metodo per chiudere la connessione e rimuovere il client dalla lista di aggiornamento
    public void close() {
        running = false;
        try {
            socket.close();
            //disconnetto il client dal server e mi rimuovo dalla lista di aggiornamento
            parent.unsubscribe(this);
        } catch (IOException e) {
            System.out.println("Errore durante la chiusura della socket: " + e.getMessage());
        }
    }
}
