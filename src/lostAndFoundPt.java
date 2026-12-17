/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Definisce la formattazione e la lettura dei messaggi del protocollo.
 */

//Formatta e legge i messaggi, secondo il protocollo del README.
//Si usa sia nel client sia nel server: i due non possono scrivere i messaggi in modo diverso.
public class lostAndFoundPt{

    public static final int PORT = 53221;
    private static final String SEP = "|";

    //Messaggi client

    public static String insert(ObjectType type, String color, String brand) {
        return "I00" + SEP + type + SEP + color + SEP + brand;
    }

    public static String remove(int id) {
        return "R00" + SEP + id;
    }

    public static String requestUpdate(int version) {
        return "R03" + SEP + version;
    }

    public static String disconnect() {
        return "INT" + SEP + "01";
    }

    //Messaggi server

    public static String listStart(int idComm, int version) {
        return "F00" + SEP + idComm + SEP + version;
    }

    public static String listItem(int idComm, ObjectRap o) {
        return "F01" + SEP + idComm + SEP + o.toProtocolString();
    }

    public static String listEnd(int idComm) {
        return "F02" + SEP + idComm;
    }

    //notifiche

    public static String notifyAdded(int version, ObjectRap o) {
        return "N00" + SEP + version + SEP + o.toProtocolString();
    }

    public static String notifyRemoved(int version, int id) {
        return "N01" + SEP + version + SEP + id;
    }


    //Risposta

    public static String response(int code, String text) {
        return "RSP" + SEP + code + SEP + text;
    }

    //Lettura messaggi

    // Divide la riga nei suoi campi: il primo (posizione 0) è il codice
    public static String[] parse(String line) {
        return line.split("\\|", -1);
    }
}