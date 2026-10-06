<div align="center">

# 🐾 Critter Keeper

**A multi-client Java shelter simulation built with TCP sockets, commands, shared state and configurable creature behaviour.**

![Java](https://img.shields.io/badge/Java-Maven-orange?logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)
![Networking](https://img.shields.io/badge/networking-TCP-blue)
![Testing](https://img.shields.io/badge/testing-JUnit%20%2B%20Mockito-brightgreen)

</div>

Critter Keeper is a client-server application where multiple users can connect to a shared virtual shelter, interact with creatures and issue commands over a TCP connection.

I built it to practise Java networking, object-oriented design, command handling, shared application state and automated testing in a system larger than a single-process console application.

## What you can do

Clients can connect to the shelter and issue commands such as:

```text
look
forward
back
left
right
feed
play
rest
adopt
release
state
help
quit
```

Different actions affect the state of the shelter and the creatures inside it.

## How it fits together

```mermaid
flowchart LR

  C1["Client 1"] -->|TCP| S["Critter Keeper Server"]
  C2["Client 2"] -->|TCP| S
  C3["Client 3"] -->|TCP| S

  S --> H["Client Handler"]
  H --> F["Command Factory"]

  F --> C["Commands"]

  C --> SH["Shared Shelter State"]

  SH --> CR["Creatures"]
  SH --> CF["shelter.json"]
```

Each client connects to the same server, so multiple users can interact with the same running shelter.

## Why I built it

I wanted to understand what changes when an application has more than one client.

A normal console application owns its state locally.

A networked application has to think about:

- connections
- request handling
- shared state
- concurrent users
- message formats
- failures
- clean disconnects

Critter Keeper gave me a way to practise those problems while still working with familiar object-oriented concepts.

## Architecture

The project separates responsibilities into several areas:

```text
src/main/java/com/zinhle/critterkeeper/
├── client/
├── commands/
├── config/
├── creatures/
├── server/
└── ...
```

### Client

The client connects to the server over TCP and sends commands entered by the user.

### Server

The server accepts client connections and handles requests against the shared shelter state.

### Command layer

Commands are represented as individual classes.

Examples include:

```text
AdoptCommand
FeedCommand
ForwardCommand
LookCommand
PlayCommand
ReleaseCommand
RestCommand
StateCommand
```

A `CommandFactory` is responsible for converting incoming command names into the appropriate command implementation.

This keeps command parsing separate from command behaviour.

## Configuration

The shelter can be configured using:

```text
shelter.json
```

That allows parts of the environment to be changed without hard-coding everything directly into the Java source.

## Run the server

```bash
./server.sh
```

Or run it through Maven if preferred.

## Run a client

Open another terminal:

```bash
./client.sh
```

Open additional terminals to connect more clients to the same server.

## Testing

The project includes automated tests using Maven, JUnit and Mockito.

Run them with:

```bash
mvn test
```

The test suite covers the behaviour of the application's commands, creatures and supporting logic.

## What I learned

### Networked applications change how state works

Once several clients can interact with the same system, state is no longer isolated to one user.

That means changes need to be handled carefully so one client's actions do not leave the shared world in an inconsistent state.

### Commands are easier to grow when behaviour is separated

Using separate command classes made it easier to add new actions without putting every possible operation inside one large conditional block.

### Tests became more valuable as the project grew

As more commands and creature behaviours were added, automated tests made it much easier to change one part of the project without accidentally breaking another.

## Tech stack

| Area | Technology |
|---|---|
| **Language** | Java |
| **Build** | Maven |
| **Networking** | TCP sockets |
| **Architecture** | Client-server |
| **Design** | Command Pattern, Factory Pattern |
| **Configuration** | JSON |
| **Testing** | JUnit, Mockito |

## What's next

- [ ] Add GitHub Actions CI
- [ ] Add persistent shelter state
- [ ] Improve concurrent access to shared state
- [ ] Add a bounded thread pool for client connections
- [ ] Add structured request and response messages
- [ ] Improve handling of unexpected client disconnects
- [ ] Add Docker support
- [ ] Record a terminal demo with multiple connected clients

---

<p align="center">Built by <a href="https://github.com/ZinhleHlongwane">Zinhle Hlongwane</a> · Johannesburg 🇿🇦 · <a href="https://www.linkedin.com/in/zinhle-hlongwane-872354209">LinkedIn</a></p>
