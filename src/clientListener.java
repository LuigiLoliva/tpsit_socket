/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Gestisce i messaggi ricevuti dal server in un thread dedicato.
 */

//classe che gestisce i messaggi che arrivano dal server

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class clientListener implements Runnable{

    private Socket socket;
    private client parent;
    private BufferedReader reader;
    private PrintWriter writer;
    private ArrayList<ObjectRap> temp;
    private int version = 0;
    private int id_comm = 0;

    public clientListener(Socket s, client parent, BufferedReader buffR, PrintWriter printW){
        this.socket = s;
        this.parent = parent;
        this.reader = buffR;
        this.writer = printW;
        temp = new ArrayList<ObjectRap>();
    }

    private void handleMessage(String s){
        String[] st = lostAndFoundPt.parse(s);
        String code = st[0];
        if ("RSP".equals(code) && st.length > 1) {
            code = st[1];
        }

        switch (code) {
            case "F00":
                // Gestione inizio lista
                //inizio ricezione
                id_comm = Integer.parseInt(st[1]);
                version = Integer.parseInt(st[2]);
                if(parent.CheckVersion(Integer.parseInt(st[2]))){
                    //invio 200
                    writer.println(lostAndFoundPt.response(200, "LI"));
                }else{
                    //invio 304|LI
                    writer.println(lostAndFoundPt.response(304, "LI"));
                }
                break;
            case "F01":
                // Gestione oggetto della lista
                //split della stringa (payload) F01|ID_COMM|ID|TYPE|COLOR|BRAND
                temp.add(new ObjectRap(Integer.parseInt(st[2]), ObjectType.valueOf(st[3]), st[4], st[5]));
                break;
            case "F02":
                // Gestione fine lista
                //quando arriva pusho la lista sul thread princiale
                parent.CreateList(temp);
                temp.clear();
                parent.UpdateVersion(version);
                parent.set_id_comm(id_comm);
                break;
            case "N00":
                // N00|VERSION|ID|TYPE|COLOR|BRAND
                if (parent.CheckVersion(Integer.parseInt(st[1]))) {
                    parent.AddList(new ObjectRap(Integer.parseInt(st[2]),
                            ObjectType.valueOf(st[3]), st[4], st[5]));
                    parent.UpdateVersion(Integer.parseInt(st[1]));      //aggiorno la versione
                }
                break;
            case "N01":
                // N01|VERSION|ID
                if (parent.CheckVersion(Integer.parseInt(st[1]))) {
                    int id = Integer.parseInt(st[2]);
                    parent.RemoveList(id);
                    parent.UpdateVersion(Integer.parseInt(st[1]));      //aggiorno la versione
                    //System.out.println("Oggetto ritirato: " + id);
                }
                break;
            //questi messaggi possono sovrpporsi con il ciclo principale del client problema estetico
            case "200":
                System.out.println("Operazione riuscita");
                break;
            case "304":
                System.out.println("Nessuna modifica, la lista è già aggiornata");
                break;
            case "400":
                System.out.println("Messaggio non valido");
                break;
            case "404":
                System.out.println("Oggetto non trovato");
                break;
            default:
                System.out.println("Codice sconosciuto: " + st[0]);
                break;
            }
    }

    @Override
    public void run(){
        //resta in ascolto dei messaggi del server
         try {
            String line;
            while ((line = reader.readLine()) != null) {
                handleMessage(line);
            }
            System.out.println("Server disconnesso.");
        } catch (IOException e) {
            if (!socket.isClosed()) {
                System.out.println("Errore nella ricezione: " + e.getMessage());
            }
        }
    }
}