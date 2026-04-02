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

On another terminal open /node and run:
```s
mvn exec:java
```

Finally
 - either open /client on another terminal and run:
    ```s
    mvn exec:java
    ```

 - Or open /tests on another terminal and run:
    ```s
    ./run_tests.sh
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