# Lab 4 — ex1 (Calculator RPC, rewritten)

This is a rewritten version of the Lab 4 calculator RPC.

Changes vs `Labs_Tasks`:
- Uses **TCP** sockets instead of UDP
- Uses a small **binary RPC** protocol (`DataInputStream` / `DataOutputStream`)
- Different console output format

Supported operations:
- add
- sub
- mul
- div (division-by-zero protected)

## Compile

From this folder:

```bash
javac *.java
```

## Run (2 terminals)

Terminal 1 (server):

```bash
java CalcRpcServer
```

Terminal 2 (client):

```bash
java CalcRpcClient
```

## Example input (copy/paste)

After starting the client, paste these lines into the client prompt:

```text
add 3 4
sub 10 7
mul 6 5
div 7 2
div 10 0
q
```

Defaults:
- Server listens on port `9104`
- You can override it: `java CalcRpcServer 9200`
- Client can override host/port: `java CalcRpcClient 127.0.0.1 9200`
