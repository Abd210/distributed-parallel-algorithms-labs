# Lab 4 — ex2 (GCD/LCM RPC, rewritten)

This is a rewritten RPC program that computes:
- GCD (c.m.m.d.c.) of several numbers taken from the keyboard
- LCM (c.m.m.m.c.) of several numbers taken from the keyboard

Changes vs `Labs_Tasks`:
- Uses **TCP** sockets (not UDP)
- Client can request `gcd`, `lcm`, or `both` in one call
- Uses `BigInteger` internally (avoids overflow surprises)

## Compile

From this folder:

```bash
javac *.java
```

## Run (2 terminals)

Terminal 1 (server):

```bash
java NumbersRpcServer
```

Terminal 2 (client):

```bash
java NumbersRpcClient
```

## Example input (copy/paste)

After starting the client, paste these lines into the client prompt:

```text
gcd 12 18 24
lcm 3 4 5
both 12 18 24
q
```

Defaults:
- Server listens on port `9105`
- Override: `java NumbersRpcServer 9300`
- Client override: `java NumbersRpcClient 127.0.0.1 9300`
