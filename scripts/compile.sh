#!/bin/bash

echo "Compiling RMI Chat System..."

# Create directories
mkdir -p bin/common bin/server bin/client

# Compile common interfaces
javac -d bin/common common/*.java

# Compile server
javac -cp bin/common -d bin/server server/*.java

# Compile client
javac -cp bin/common -d bin/client client/*.java

echo "Compilation completed!"
echo ""
echo "To run:"
echo "1. Server: java -cp bin/common:bin/server -Djava.security.policy=policy/server.policy server.ChatServer <server-ip>"
echo "2. Client: java -cp bin/common:bin/client -Djava.security.policy=policy/client.policy client.ChatClient <server-ip>"
