#!/bin/bash

echo "Compiling..."
javac -d out src/compiler/*.java

echo "Starting server..."
java -cp out compiler.Main