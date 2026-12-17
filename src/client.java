/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Gestisce la connessione del client al server e il menu delle operazioni.
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class client {
    private final Socket socket;
    private ArrayList<ObjectRap> list;
    private BufferedReader reader;
    private int version;
    private PrintWriter writer;
    private int id_comm = 0;

    public client(String host, int port) throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        writer = new PrintWriter(socket.getOutputStream(), true);
        this.list = new ArrayList<ObjectRap>();
        System.out.println("Connesso al server " + host + ":" + port);
    }


    public int get_id_comm(){
        return id_comm;
    }

    public void set_id_comm(int x){
        id_comm = x;
    }

    public Boolean UpdateVersion(int v){
        if(this.version >= v || v<0){
            return false;
        }else{
            this.version = v;
            return true;
        }
    }

    public Boolean CheckVersion(int v){
        //contralla se la versione può essere valida
        if(this.version >= v || v<0){
            return false;
        }else{
            return true;
        }
    }

    public void CreateList(ArrayList<ObjectRap> o){
        list.clear();
        for(ObjectRap p : o){
            list.add(p);
        }
    }

    public void AddList(ObjectRap o) {
        list.add(o);
    }

    public boolean RemoveList(int id) {
        return list.removeIf(o -> o.getId() == id);   //true se l'oggetto c'era
    }


    private void startReceiver(){
        Thread receiver = new Thread(new clientListener(socket, this, reader, writer));
        receiver.setDaemon(true);
        receiver.start();
    }

    public void send(String message) {
        writer.println(message);
    }

    public void close() throws IOException {
        send(lostAndFoundPt.disconnect());
        socket.close();
    }

    public static void main(String[] args) {
        //avvia il client e il menu principale
        String host = "127.0.0.1";
        int port = lostAndFoundPt.PORT;

        try (Scanner input = new Scanner(System.in)) {
            client client = new client(host, port);
            client.startReceiver();
            boolean running = true;
            while (running) {
                String choice = menu.showMenu();
                switch (choice) {
                    case "1":
                    //caso inserimento
                        System.out.print("Tipo (PC, SHOES, T_SHIRT): ");
                        String typeText = input.nextLine().trim().toUpperCase(Locale.ROOT);
                        try {
                            //consversione senza controlli in fase successiva sara fatta con la validazione
                            ObjectType type = ObjectType.valueOf(typeText);
                            System.out.print("Colore: ");
                            String color = input.nextLine().trim();
                            System.out.print("Marca: ");
                            String brand = input.nextLine().trim();
                            client.send(lostAndFoundPt.insert(type, color, brand));
                        } catch (IllegalArgumentException e) {
                            System.out.println("Tipo non valido.");
                        }
                        break;

                    case "2":
                        System.out.print("ID oggetto: ");
                        try {
                            int id = Integer.parseInt(input.nextLine().trim());
                            client.send(lostAndFoundPt.remove(id));
                        } catch (NumberFormatException e) {
                            System.out.println("ID non valido.");
                        }
                        break;

                    case "3":
                        System.out.print("Versione locale: ");
                        try {
                            int version = Integer.parseInt(input.nextLine().trim());
                            client.send(lostAndFoundPt.requestUpdate(version));
                        } catch (NumberFormatException e) {
                            System.out.println("Versione non valida.");
                        }
                        break;
                    case "4":
                        System.out.println("Richiesta Lista");
                        if(client.list.isEmpty()){
                            System.out.println("LISTA VUOTA FASE DI BOOT");
                        }else{
                            System.out.println("LISTA PIENA:");
                            int index = 1;
                            for(ObjectRap o : client.list){
                                System.out.println(index+")"+o.toProtocolString()); //stampo elemento
                                index++;
                            }
                        }
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Scelta non valida.");
                        break;
                }
            }

            client.close();
        } catch (NumberFormatException e) {
            System.out.println("Porta non valida.");
        } catch (IOException e) {
            System.out.println("Impossibile connettersi al server: " + e.getMessage());
        }
    }
}
