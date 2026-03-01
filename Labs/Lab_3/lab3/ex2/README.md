# Lab 3 — ex2 (Multi-airline flights via RMI + GUI)

This is a rewritten aerial flights system that still keeps the required functionality:
- Multiple airlines exist
- Client reserves airplane tickets (Seat objects)
- A travel can involve multiple airlines

Difference vs the original Lab_Tasks implementation:
- A single **FlightBroker** RMI service aggregates multiple airlines
- The GUI searches trips across airlines and reserves an entire itinerary at once

GUI notes:
- Trip search results display `seatsLeft=...` (minimum remaining seats across the legs).
- The **Restore seats** button resets all demo flights back to full capacity.

## Compile

From this folder:

```bash
javac *.java
```

## Run (2 terminals)

Terminal 1 (server):

```bash
java BrokerServer
```

Terminal 2 (GUI client):

```bash
java BrokerClientGUI
```

Notes:
- The server starts (or reuses) the RMI registry on port 2002 by default.
- You can override host/port:
  - `java BrokerServer 2001`
  - `java BrokerClientGUI 127.0.0.1 2001`
