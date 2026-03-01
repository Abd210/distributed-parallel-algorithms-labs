# lab2part1 (Socket-based Client/Server)

Implement a **Pinterest-like** client/server application:
- Multiple clients can **POST (upload)** images to the server under a **keyword**.
- Any client can **SEARCH** images by keyword.
- Any client can **DOWNLOAD** an image by its returned id.

This version is a **real networked** client/server:
- TCP sockets (`ServerSocket` / `Socket`)
- Multi-client handling with threads
- Server stores uploaded files on disk and keeps an index

## Project

`image_storage_queue/imagestoreq/`

Main classes:
- `ImageServer.java` (listens on port `5050`)
- `ImageClient.java` (interactive client CLI)

## Compile

From `image_storage_queue`:

```bash
javac imagestoreq/*.java
```

## Run (2 terminals)

Terminal 1 (server):

```bash
java imagestoreq.ImageServer
```

Terminal 2 (client):

```bash
java imagestoreq.ImageClient
```

By default, the client runs a **scripted demo** (no user input): upload → search → download → quit.

To use the interactive CLI:

```bash
java imagestoreq.ImageClient --interactive
```

## Client commands

Inside the interactive client prompt (`--interactive`):
- `upload <keyword> [path-to-image]`
- `search <keyword>`
- `download <imageId> [output-path]`
- `quit`

Server saves files under `server_storage/` and the client can save downloads anywhere.

## Quick example (using included sample images)

From the client prompt, you can upload without typing any file path (client auto-picks a sample from `imagestoreq/Pics/`):

- `upload nature`
- `search nature`
- Copy an `id=` from the search output, then:
	- `download <id> downloads/`

Optional: pick a specific sample by number:
- `upload nature 1`
- `upload nature 2`
- `upload nature 3`
