# Distributed Blockchain

## Getting Started

The overall system is made up of several modules.
The definition of messages and services is in _Contract_.

### Prerequisites

The Project is configured with Java 17 (which is only compatible with Maven >= 3.8), but if you want to use Java 11 you
can too -- just downgrade the version in the POMs.

To confirm that you have them installed and which versions they are, run in the terminal:

```s
javac -version
mvn -version
```

### Installation

To compile and install all modules:

```s
mvn clean install
```

## Built With

* [Maven](https://maven.apache.org/) - Build and dependency management tool;
* [gRPC](https://grpc.io/) - RPC framework.

## How to Run
Compile in the root directory:  
```s
mvn clean install
```

Open directory /sequencer and run:
```s
mvn exec:java
```

On another 3 terminals open /node and run:
```s
mvn -Ddebug=1 exec:java -Dexec.args="2001 OrgA localhost:3001"
```
```s
mvn -Ddebug=1 exec:java -Dexec.args="2002 OrgB localhost:3001"
```
```s
mvn -Ddebug=1 exec:java -Dexec.args="2003 OrgC localhost:3001"
```

Finally
 - open /client on another terminal and run:
    ```s
    mvn exec:java -Dexec.args="localhost:2001:OrgA localhost:2002:OrgB localhost:2003:OrgC"
    ```

Alternatively:
Compile in the root directory:  
```s
mvn clean install
```

- Open directory /tests and run:
```s
./start.sh
```

- On another terminal open /client and run:
```s
mvn exec:java -Dexec.args="localhost:2001:OrgA localhost:2002:OrgB localhost:2003:OrgC"
```

## Debug

An extra argument can be used to run on Debug (`-Ddebug=1`) mode that adds extra information.
```s
mvn -Ddebug=1 exec:java
```

## Arguments

Pass runtime arguments with `-Dexec.args`, for example on the sequencer (port number, blocksize , createBlockTimeout).
```s
mvn exec:java -Dexec.args="5000 4 5"
```

## Run tests

Open directory /tests and run:
```s
./start_run_tests.sh
```