/*
 * autore: luigi loliva
 * mail: luigiloliva08@gmail.com
 * data: 10/12/2026
 * v: 1.01
 * descrizione: Rappresenta un oggetto smarrito con ID, tipo, colore e marca.
 */

// Un oggetto smarrito: ID, TYPE (vedi ObjectType.java), COLOR, BRAND
public class ObjectRap {
    private static int nextId = 1;

    private int id;
    private ObjectType type;
    private String color;
    private String brand;

    //Nuovo oggetto (server): l'ID viene assegnato in automatico
    public ObjectRap(ObjectType type, String color, String brand) {
        this.id = nextId++;
        this.type = type;
        this.color = color;
        this.brand = brand;
    }

    //Oggetto con ID già noto (lettura dal CSV, client che riceve dal server)
    public ObjectRap(int id, ObjectType type, String color, String brand) {
        this.id = id;
        this.type = type;
        this.color = color;
        this.brand = brand;
        if (id >= nextId) {
            nextId = id + 1;   //così i nuovi ID non si ripetono
        }
    }

    public int getId() { return id; }
    public ObjectType getType() { return type; }
    public String getColor() { return color; }
    public String getBrand() { return brand; }

    //Per i messaggi del protocollo: "3|T_SHIRT|ROSSO|ADIDAS"
    public String toProtocolString() {
        return id + "|" + type + "|" + color + "|" + brand;
    }

    @Override
    public String toString() {
        return "ObjectRap{id=" + id + ", type=" + type
                + ", color='" + color + "', brand='" + brand + "'}";
    }
}