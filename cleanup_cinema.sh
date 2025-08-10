#!/bin/bash

# Base URL for the API
BASE_URL="http://localhost:8080/api"

echo "Starting cleanup of cinema database..."

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to make API calls and check response
call_api() {
    local method=$1
    local endpoint=$2
    local description=$3

    echo -e "\n🔄 $description"
    
    response=$(curl -s -X $method -H "Content-Type: application/json" "$BASE_URL$endpoint")
    
    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Success:${NC} $description"
    else
        echo -e "${RED}✗ Failed:${NC} $description"
        echo "Error: $response"
    fi
    
    sleep 1
}

# Get tomorrow's date in correct format (Linux compatible)
TOMORROW=$(date -d "tomorrow" +%Y-%m-%d)

# 1. Get all resources first
echo -e "\n=== Getting all resources ==="
sessions=$(curl -s -X GET "$BASE_URL/sessions")
movies=$(curl -s -X GET "$BASE_URL/movies")
halls=$(curl -s -X GET "$BASE_URL/halls")

# 2. Delete Sessions
echo -e "\n=== Deleting Sessions ==="
call_api "DELETE" "/sessions/2/2/${TOMORROW}-14-30" "Delete Session 1"
call_api "DELETE" "/sessions/3/3/${TOMORROW}-15-00" "Delete Session 2"
call_api "DELETE" "/sessions/4/4/${TOMORROW}-20-00" "Delete Session 3"

# 3. Delete Movies
echo -e "\n=== Deleting Movies ==="
call_api "DELETE" "/movies/2" "Delete Movie 1"
call_api "DELETE" "/movies/3" "Delete Movie 2"
call_api "DELETE" "/movies/4" "Delete Movie 3"

# 4. Delete Halls
echo -e "\n=== Deleting Halls ==="
call_api "DELETE" "/halls/2" "Delete Hall 1"
call_api "DELETE" "/halls/3" "Delete Hall 2"
call_api "DELETE" "/halls/4" "Delete Hall 3"

# 5. Verify Deletion
echo -e "\n=== Verifying Deletion ==="
call_api "GET" "/halls" "Verify Halls Deleted"
call_api "GET" "/movies" "Verify Movies Deleted"
call_api "GET" "/sessions" "Verify Sessions Deleted"

echo -e "\n✅ Cleanup complete!"
