# Lab 3 — ex1 (RMI MathOps)

This is a rewritten version of the RMI calculator:
- Keeps the calculator idea
- Changes the API and output
- Supports: addition, multiplication, division

## Compile

From this folder:

```bash
javac *.java
```

## Run

Terminal 1 (server):

```bash
java MathOpsServer
```

Terminal 2 (client):

```bash
java MathOpsClient
```

Notes:
- The server starts (or reuses) the RMI registry on port 1099.
- You can override host/port:
  - `java MathOpsServer 2001`
  - `java MathOpsClient 127.0.0.1 2001`
