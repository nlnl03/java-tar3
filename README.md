# Multi-Threaded Socket Server – Knock Knock & Registration

A Java networking project that implements a **multi-threaded TCP server** hosting two independent text-based services, and a **universal console client** that can connect to either one.

Each service is driven by a **state-machine protocol** class, and every client connection is handled on its own thread.

## Services

### 1. Knock Knock Jokes (port 4444)
A classic conversational protocol: the server says *"Knock! Knock!"*, expects *"Who's there?"*, sends a clue, expects *"&lt;clue&gt; who?"*, delivers the punchline and offers another joke. Wrong replies are handled gracefully and the conversation restarts.

### 2. Ruppin Registration System (port 4445)
An interactive registration and login flow:

- **Register**: choose a unique username, set a strong password, pick an academic status (`student` / `teacher` / `other`) and enter years at Ruppin
- **Log in**: returning users are greeted with the details they saved last time and can **update** their username, password or years of seniority
- **Password policy**: at least 9 characters with lowercase, uppercase and digits
- **Input validation** for every step (status, numeric years, existing / duplicate usernames)
- **Thread-safe shared store** (`ServerStore`, a synchronized singleton) holding all registered users
- **Automatic CSV backup**: every third registration writes a timestamped `backup_yyyy-MM-dd_HH-mm-ss.csv` file

## Architecture

```
            ┌─────────────────────────────┐
            │     MultiThreadedServer     │
            │  ┌──────────┐ ┌──────────┐  │
 client ──► │  │ :4444    │ │ :4445    │  │   one listener thread per port
            │  └────┬─────┘ └────┬─────┘  │
            │       ▼            ▼        │
            │  ClientHandler (thread per connection)
            │       │            │        │
            │ KnockKnockProtocol RuppinRegistrationProtocol
            │                    │        │
            │               ServerStore (singleton, synchronized)
            └─────────────────────────────┘
```

| File | Responsibility |
|------|----------------|
| `MultiThreadedServer.java` | Starts two listener threads (ports 4444 and 4445) and spawns a `ClientHandler` thread per connection |
| `ClientHandler.java` | Runs the read/respond loop between a socket and its protocol |
| `KnockKnockProtocol.java` | State machine for the jokes conversation |
| `RuppinRegistrationProtocol.java` | State machine for register / login / update |
| `ClientData.java` | User model with validation (password strength, non-empty fields) |
| `ServerStore.java` | Thread-safe in-memory user store with periodic CSV backup |
| `KnockKnockClient.java` | Universal console client with a service menu |
| `KnockKnockServer.java` | Original single-threaded Knock Knock server (for comparison) |

## Getting Started

Requires **Java 11+** (uses lambdas and try-with-resources).

```bash
# compile
javac *.java

# terminal 1: start the server
java MultiThreadedServer

# terminal 2 (and more, to test concurrency): start a client
java KnockKnockClient
```

Choose `1` for Knock Knock jokes, `2` for registration, or `3` to quit.

## Concepts Demonstrated

- TCP sockets (`ServerSocket`, `Socket`) and stream I/O
- Thread-per-connection concurrency
- Finite-state-machine protocol design
- Singleton pattern and synchronized shared state
- Input validation and file persistence

## Author

**Noam Lavi** · [GitHub](https://github.com/nlnl03)


**Nadav Meir** · [GitHub](https://github.com/nadavxmeir)
