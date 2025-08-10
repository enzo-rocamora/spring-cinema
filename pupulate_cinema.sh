#!/bin/bash

# Base URL for the API
BASE_URL="http://localhost:8080/api"

echo "Starting population of cinema database..."

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Function to make API calls and check response
call_api() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4

    echo -e "\n🔄 Testing: $description"
    
    if [ -z "$data" ]; then
        response=$(curl -s -X $method -H "Content-Type: application/json" "$BASE_URL$endpoint")
    else
        response=$(curl -s -X $method -H "Content-Type: application/json" -d "$data" "$BASE_URL$endpoint")
    fi

    if [ $? -eq 0 ]; then
        echo -e "${GREEN}✓ Success:${NC} $description"
        echo "Response: $response"
    else
        echo -e "${RED}✗ Failed:${NC} $description"
        echo "Error: $response"
    fi
    
    sleep 1
}

# Get tomorrow's date and time in ISO format
TOMORROW_DATE=$(date -d "tomorrow" +%Y-%m-%d)
TOMORROW_1430=$(date -d "tomorrow" +%d-%m-%Y)-14:30
TOMORROW_1500=$(date -d "tomorrow" +%d-%m-%Y)-15:00
TOMORROW_2000=$(date -d "tomorrow" +%d-%m-%Y)-20:00

# 1. Create Halls
echo -e "\n=== Creating Halls ==="
call_api "POST" "/halls" '{"name": "Hall 1"}' "Create Hall 1"
call_api "POST" "/halls" '{"name": "Hall 2"}' "Create Hall 2"
call_api "POST" "/halls" '{"name": "IMAX"}' "Create IMAX Hall"

# 2. Create Movies
echo -e "\n=== Creating Movies ==="
call_api "POST" "/movies" '{
    "name": "Inception",
    "duration": "2h28",
    "releaseDate": "2010-07-16",
    "synopsis": "A thief who steals corporate secrets through dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
    "posterFileName": "inception.jpg"
}' "Create Movie: Inception"

call_api "POST" "/movies" '{
    "name": "The Dark Knight",
    "duration": "2h32",
    "releaseDate": "2008-07-18",
    "synopsis": "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests of his ability to fight injustice.",
    "posterFileName": "dark_knight.jpg"
}' "Create Movie: The Dark Knight"

call_api "POST" "/movies" '{
    "name": "Interstellar",
    "duration": "2h49",
    "releaseDate": "2014-11-07",
    "synopsis": "A team of explorers travel through a wormhole in space in an attempt to ensure humanitys survival.",
    "posterFileName": "interstellar.jpg"
}' "Create Movie: Interstellar"

# 3. Create Sessions
echo -e "\n=== Creating Sessions ==="


# Session 1
call_api "POST" "/sessions" "{
    \"movieId\": 2,
    \"hallId\": 2,
    \"dateStr\": \"$TOMORROW_1430\"
}" "Create Session 1"

# Session 2
call_api "POST" "/sessions" "{
    \"movieId\": 3,
    \"hallId\": 3,
    \"dateStr\": \"$TOMORROW_1500\"
}" "Create Session 2"

# Session 3
call_api "POST" "/sessions" "{
    \"movieId\": 4,
    \"hallId\": 4,
    \"dateStr\": \"$TOMORROW_2000\"
}" "Create Session 3"

# 4. Verify Data
echo -e "\n=== Verifying Data ==="
call_api "GET" "/halls" "" "Get All Halls"
call_api "GET" "/movies" "" "Get All Movies"
call_api "GET" "/sessions" "" "Get All Sessions"

echo -e "\n✅ Population complete!"