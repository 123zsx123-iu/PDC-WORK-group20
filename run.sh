#!/bin/bash

# Who Wants to Be a Millionaire - Launch Script
# This script builds and runs the game

echo "===================================="
echo "Who Wants to Be a Millionaire"
echo "===================================="
echo ""

# Change to project directory
cd "$(dirname "$0")"

# Check if Maven is installed
if ! command -v mvn &> /dev/null
then
    echo "Error: Maven is not installed. Please install Maven first."
    exit 1
fi

# Check if Java is installed
if ! command -v java &> /dev/null
then
    echo "Error: Java is not installed. Please install Java 21 or higher."
    exit 1
fi

# Check if project is already built
if [ ! -f "target/who-wants-to-be-millionaire-1.0.0.jar" ]; then
    echo "Building project for the first time..."
    mvn clean package -DskipTests
    if [ $? -ne 0 ]; then
        echo "Build failed. Please check the errors above."
        exit 1
    fi
    echo "Build completed successfully!"
    echo ""
fi

# Run the game
echo "Starting the game..."
echo ""
java -cp "target/who-wants-to-be-millionaire-1.0.0.jar:target/lib/*" com.millionaire.Main

# Exit message
echo ""
echo "Game closed. Thank you for playing!"
