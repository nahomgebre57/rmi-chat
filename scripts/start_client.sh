#!/bin/bash

if [ $# -ne 1 ]; then
    echo "Usage: $0 <server-ip>"
    exit 1
fi

SERVER_IP=$1

echo "Starting Chat Client connecting to $SERVER_IP..."
java -cp bin/common:bin/client -Djava.security.policy=policy/client.policy client.ChatClient $SERVER_IP
