In questo repository si chiede di creare una applicazione client server che risponda a un problema non banale, usando la comunicazione basata su TCP.

La soluzione dell'esercizio parte da questi punti:
1. Identificazione problema
2. Strutturare e ideare il protocollo di comunicazione
3. Creare un ambiente di simulazione (esempio con file di testo provvisori) che permetta di testare quello appena creato

Punto 1:
Il problema che si è scelto di rislvere tramite comunicazione TCP in java è la simulazione di un servizo di lost and found gestito da un server a cui si potranno connetere N client.
Il client dovrà poter inserire un oggetto smarrito o ritirare un oggetto, analogamente il server dovrà poter inserire i nuovi oggetti o ridare un oggetto al client.
Perciò il repository sarà composto dai i seguenti file:
1. lost.csv (file dove si memorizzano gli oggetti smarriti) id,e,e,e
2. client.java (client tcp)
3. server.java (client udp)
4. object_rap.java (classe usata sia in client che server)

## Punto 2: Protocollo di comunicazione

Client e server comunicano via TCP sulla porta 53221.

### 2.1 Rappresentazione dell'oggetto
Ogni oggetto smarrito ha quattro campi:
- ID: numero intero crescente, assegnato dal server
- TYPE: PC, SHOES oppure T_SHIRT
- COLOR e BRAND: testo in maiuscolo, senza i caratteri `|` e `,`

I dati sono salvati nel file `lost.csv`.

### 2.2 Regole generali dei messaggi
- Un messaggio per riga, terminato da `\n`.
- Campi separati da `|`; il primo campo è il codice del messaggio.
- Il server tiene un numero di versione, che aumenta a ogni inserimento o ritiro.

### 2.3 Messaggi del client
| Codice | Formato | Significato |
|---|---|---|
| I00 | `I00\|TYPE\|COLOR\|BRAND` | Inserisce un oggetto. Il server aggiorna `lost.csv`. |
| R00 | `R00\|ID` | Ritira un oggetto. |
| R03 | `R03\|VERSION` | Chiede aggiornamenti. Se la versione è uguale risponde 304, altrimenti rimanda la lista completa. |
| INT | `INT\|01` | Chiude la comunicazione. |

### 2.4 Messaggi del server
**Invio della lista** (alla connessione e dopo un R03 con versione diversa):
1. `F00|ID_COMM|VERSION`: inizio lista; ID_COMM identifica il flusso, VERSION è la versione attuale
2. `F01|ID_COMM|ID|TYPE|COLOR|BRAND`: un oggetto (uno per messaggio)
3. `F02|ID_COMM`: fine lista

**Notifiche in tempo reale** (ai client collegati):
- `N00|VERSION|ID|TYPE|COLOR|BRAND`: oggetto aggiunto
- `N01|VERSION|ID`: oggetto ritirato
  

**Risposte** (formato `CODICE|TESTO`):
| Codice | Significato |
|---|---|
| 200 | Operazione riuscita |
| 304 | Nessuna modifica |
| 400 | Messaggio non valido |
| 404 | Oggetto non trovato |

Program structure:
1. Start the server
2. Server will listen on port 53221, and it will create a thread for manage every request that he recived
3. In the first phase of communication server will send 3.1 message, and will attend the client response after that it can start to send objcet in the form (2.1)
4. And it will menage client request (1, 2)
5. It will communicate to the client the modify in the lost array "attraverso" a callback, and update lost.txt, so the client will be able to recive r.t. notification of new objs added and removed objs

Client Structure:
1. Start client
2. Recive obj list
3. Manage request