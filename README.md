# Distributed Blockchain

A distributed, permissioned blockchain for managing digital wallets, written in Java with gRPC.
Several organizations each run a replica node, a central sequencer imposes a total order on
transactions and packs them into signed blocks, and clients send requests to the nodes of
their organization.

## Features

- **Wallet operations**: create, delete, read balance and transfer between wallets.
- **Total ordering**: a sequencer orders every transaction and closes blocks by size (`N`) or timeout (`T`).
- **Replication**: nodes pull and store blocks from the sequencer so all replicas reach the same state.
- **Asynchronous client**: non-blocking requests with retry, and a gRPC interceptor that injects per-request delay for testing.
- **Optimistic transfers**: transfers can be answered before the sequencer delivers them, using pending-wallet tracking (deficit and pending-delete counters) to keep replicas consistent.
- **Digital signatures (RSA)**: clients sign transactions, the sequencer signs blocks, and nodes verify both.
- **Debug mode**: `-Ddebug=1` prints detailed traces.

## Architecture

| Module      | Responsibility                                        |
|-------------|-------------------------------------------------------|
| `contract`  | Protocol Buffers messages and gRPC services           |
| `common`    | Shared records, converters, status codes, auth, debug |
| `client`    | Command-line client                                   |
| `node`      | Replica node (wallet state, blocks, signatures)       |
| `sequencer` | Total-order sequencer and block creation              |
| `tests`     | Input/output test scripts                             |

See [ARCHITECTURE.md](ARCHITECTURE.md) for the request flow and [Edge_Cases.md](Edge_Cases.md)
for the concurrency edge cases that were handled.

## Tech Stack

Java 17 · Maven · gRPC · Protocol Buffers · OpenSSL (key generation)

## Getting Started

Every code block below contains only commands. Copy the whole block and paste it into the
terminal named above it. Output is shown in separate blocks.

### Prerequisites

You need JDK 17 or later, Maven, OpenSSL and `nc` (netcat). On Ubuntu or Debian, install them with:

```sh
sudo apt install openjdk-17-jdk maven openssl netcat-openbsd
```

To check that they are installed:

```sh
java -version
mvn -version
openssl version
```

### 1. Download, generate the keys and build

Open a terminal and run:

```sh
cd ~
git clone https://github.com/diiogofer/distributed-blockchain.git
cd ~/distributed-blockchain
for user in Alice BC Bob Charlie David Emma Fred Ginger Henry Iris Seq; do ./genkeys.sh "$user"; done
mvn clean install
```

This downloads the project to `~/distributed-blockchain`, generates one RSA key pair per user
(the keys are not stored in the repository), and builds every module. The build is finished
when Maven prints `BUILD SUCCESS`.

### 2. Start the sequencer and the nodes

**Terminal 1.** Run:

```sh
cd ~/distributed-blockchain/tests
./start.sh
```

This starts the sequencer and three nodes (one per organization). Wait until it prints:

```text
All services running. Press Ctrl+C to stop.
```

Leave terminal 1 open. It shows the debug logs of the nodes.

### 3. Start the client

**Terminal 2.** Open a new terminal and run:

```sh
cd ~/distributed-blockchain/client
mvn -q exec:java -Dexec.args="localhost:2001:OrgA localhost:2002:OrgB localhost:2003:OrgC"
```

The client prints `ClientMain` and a `>` prompt. Type the commands from [Usage](#usage) in this terminal.

### 4. Stop everything

**Terminal 2.** Type:

```text
X
```

**Terminal 1.** Press `Ctrl+C`.

## Usage

### Users and organizations

Each user belongs to one organization. A user can only submit transactions through the node of
their own organization. Balances can be read from any node.

| Organization | Node index | Users                           |
|--------------|------------|---------------------------------|
| `OrgA`       | `0`        | `BC`, `Alice`, `Bob`, `Charlie` |
| `OrgB`       | `1`        | `David`, `Emma`, `Fred`         |
| `OrgC`       | `2`        | `Ginger`, `Henry`, `Iris`       |

User `BC` owns the `bc` wallet, which starts with a balance of `1000`. It is the only source of money.

### Commands

| Command | Syntax | Description |
|---------|--------|-------------|
| Create wallet | `C <user_id> <wallet_id> <node_index> <delay>` | Create a wallet owned by the user |
| Delete wallet | `E <user_id> <wallet_id> <node_index> <delay>` | Delete a wallet. The balance must be `0` |
| Read balance | `S <wallet_id> <node_index> <delay>` | Print the balance of a wallet |
| Transfer | `T <src_user_id> <src_wallet_id> <dst_wallet_id> <amount> <node_index> <delay>` | Move money between wallets |
| Blockchain state | `B <node_index>` | Print the transactions in the node's blockchain |
| Pause | `P <seconds>` | Wait before reading the next command |
| Exit | `X` | Close the client |

- **Blocking and asynchronous**: uppercase commands (`C`, `E`, `S`, `T`) wait for the answer.
  Lowercase commands (`c`, `e`, `s`, `t`) return at once, and the answer is printed when it arrives.
- **`delay`**: the node waits this many seconds before it handles the request. Use `0` for no delay.
- **Output**: each command gets a number. A success prints `OK <number>` (and the balance, for `S`).
  An error prints `<status>: <reason> <number>`.

### Walkthrough

Start the services and the client as described in [Getting Started](#getting-started).
Then paste each block below into **terminal 2**, in order. The expected output (without the
`>` prompts) is shown under each block.

**1. Create wallets** for Alice (`OrgA`, node `0`) and David (`OrgB`, node `1`):

```text
C Alice alice 0 0
C David david 1 0
```

```text
OK 1
OK 2
```

**2. Give Alice 100 from the bank** and read her balance:

```text
T BC bc alice 100 0 0
S alice 0 0
```

```text
OK 3
OK 4
100
```

**3. Alice sends 30 to David.** Read David's balance from his own node (`1`):

```text
T Alice alice david 30 0 0
S david 1 0
```

```text
OK 5
OK 6
30
```

**4. Asynchronous read.** The prompt comes back at once, and the answer arrives a moment later.
This read goes to node `2`, which belongs to another organization:

```text
s alice 2 0
```

```text
OK 7
70
```

**5. Asynchronous transfer with a 3-second delay on the node.** David sends 10 back to Alice:

```text
t David david alice 10 1 3
```

Wait until `OK 8` appears (about 10 seconds), then read Alice's balance:

```text
S alice 0 0
```

```text
OK 9
80
```

**6. Errors.** David uses a node of another organization, Alice sends more money than she has,
and Alice deletes a wallet that still has money:

```text
C David nope 0 0
T Alice alice david 1000 0 0
E Alice alice 0 0
```

```text
Permission Required: User does not belong to this organization 10
PreCondition Required: balance is not enough 11
PreCondition Required: balance needs to be zero 12
```

**7. Empty the wallet and delete it:**

```text
T Alice alice bc 80 0 0
E Alice alice 0 0
```

```text
OK 13
OK 14
```

**8. Show the blockchain of node `0`.** Every transaction appears with its unique ID:

```text
B 0
```

```text
OK 15
transactions {
  create_wallet {
    uuid: "..."
    userId: "Alice"
    walletId: "alice"
  }
}
...
```

**9. Exit the client:**

```text
X
```

Then press `Ctrl+C` in terminal 1.

## Tests

### Input/output tests

These tests start their own sequencer and nodes, so nothing else can be running. If terminal 1
from [Getting Started](#getting-started) is still running, press `Ctrl+C` there first.

**Terminal 1.** Run:

```sh
cd ~/distributed-blockchain/tests
./start_run_tests.sh
```

The script prints logs from the nodes together with the results. The test passes when all six
result lines appear:

```text
[01] TEST PASSED
[02] TEST PASSED
[03] TEST PASSED
[04] TEST PASSED
[05] TEST PASSED
[06] TEST PASSED
```

### Concurrency test

Two clients send transfers back and forth between `bc` and `cA` at the same time. Then a third
client checks that the balance of `cA` is `0`.

**Terminal 1.** Start the services:

```sh
cd ~/distributed-blockchain/tests
./start.sh
```

Wait until it prints `All services running. Press Ctrl+C to stop.`

**Terminal 2.** Open a new terminal and run:

```sh
cd ~/distributed-blockchain/tests/paralel
./run_tests.sh
```

```text
TEST PASSED
```

Then press `Ctrl+C` in terminal 1.

## Context and Credits

This is a portfolio version of a university group project for a Distributed Systems course
(academic year 2025/2026).

The project was built as a team of three:

- **Diogo Fernandes** ([@diiogofer](https://github.com/diiogofer))
- **Michael Maycock**
- **Pedro Antunes**

The initial project skeleton and the base test files were provided by the course teaching staff.

The commit history of this repository was reconstructed for this portfolio. It follows the
order in which features were developed, but it does not show who wrote each part: the code
was designed and written jointly by the whole team.

The delivery report (`Relatorio.md`) and the edge-case notes are kept in their original Portuguese.
