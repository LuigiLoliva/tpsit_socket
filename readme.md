# TCP Lost-and-Found Application
**Author: Luigi Loliva** \
**Mail: luigiloliva08@gmail.com** \
**Date: 09/12/2026** \
**Version: 1.0**

## Introduction

This is a little client and server multithreads java application. \
The project is based on TCP socket and it's own lost and found protocol. \
This Java project implements a TCP client-server lost-and-found service. Multiple clients can connect to the server, display the lost-item list, add items, remove items, and receive real-time update notifications. \
The main server thread will notify each thread for every lost .csv modify.

## Requirements

- Java 8 or later
- A terminal for the server
- One or more terminals for the clients

## Project Structure

| File | Responsibility |
|---|---|
| `src/server.java` | Starts the TCP server and accepts client connections. |
| `src/requestHandler.java` | Handles one connected client and notifies clients about list changes. |
| `src/client.java` | Provides the interactive client menu and connects to the server. |
| `src/clientListener.java` | Receives server messages asynchronously. |
| `src/lostAndFoundPt.java` | Defines the shared TCP message protocol. |
| `src/ObjectRap.java` | Represents a lost item. |
| `src/ObjectType.java` | Defines `PC`, `SHOES`, and `T_SHIRT`. |
| `src/ReaderAndWriterCSV.java` | Reads and writes `data/lost.csv`. |
| `src/ListUpdateListener.java` | Defines the real-time update callback. |
| `data/lost.csv` | Persistent lost-item database. |

## Run the Application

Compile from the repository root:

```powershell
javac src/*.java
```

Start the server:

```powershell
java -cp src server
```

The server listens on TCP port `53221`.

Open another terminal and start a client:

```powershell
java -cp src client
```

Additional client terminals can be opened in the same way.

## Communication Protocol

Client and server exchange one text message per TCP line/packet. Fields are separated by `|`, and there are some fixed field with codified value (ex first block indicates the message type).

### Object Format

Each object contains:

- `ID`: integer assigned by the server
- `TYPE`: `PC`, `SHOES`, or `T_SHIRT`
- `COLOR`: item color
- `BRAND`: item brand

### Client Messages

| Code | Format | Purpose |
|---|---|---|
| `I00` | `I00\|TYPE\|COLOR\|BRAND` | Add an object. |
| `R00` | `R00\|ID` | Remove an object. |
| `R03` | `R03\|VERSION` | Request an update. |
| `INT` | `INT\|01` | Disconnect from the server. |

### Server Messages

A full list is sent in three phases:

1. `F00|ID_COMM|VERSION`: start of list
2. `F01|ID_COMM|ID|TYPE|COLOR|BRAND`: one object
3. `F02|ID_COMM`: end of list

Real-time notifications:

- `N00|VERSION|ID|TYPE|COLOR|BRAND`: object added
- `N01|VERSION|ID`: object removed

Responses use `RSP|CODE|TEXT`:

| Code | Meaning |
|---|---|
| `200` | Operation successful |
| `304` | No modification |
| `400` | Invalid message |
| `404` | Object not found |

## Concurrency and Persistence

The server accepts connections in a loop and creates a thread for each client. Insert and remove operations are synchronized. Every modification increases the server version and updates `data/lost.csv`. Connected clients receive real-time notifications through the `ListUpdateListener` callbacks.

`synchronized` allows only one thread at a time to access the protected code on the same server object. While a client is receiving a list, changes to that list wait until the send is complete; this prevents updates and list contents from getting out of order.

The server reads `data/lost.csv` relative to the project root. For an `R03` request, it sends the full list when the client's version is older; otherwise it responds with `304`.
