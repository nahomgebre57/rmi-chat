#!/bin/bash

SERVER_IP=${1:-$(hostname -I | awk '{print $1}')}

echo "Starting Chat Server on $SERVER_IP..."
java -cp bin/common:bin/server -Djava.rmi.server.hostname=$SERVER_IP -Djava.security.policy=policy/server.policy server.ChatServer $SERVER_IP
