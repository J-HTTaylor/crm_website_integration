#!/usr/bin/env bash
#
# Start the Vaadin todo app on your own machine.
#
# Checks that everything the app needs is in place before starting it, so a
# missing tool or a skipped install gives you a sentence to read instead of a
# stack trace.
#
#   ./start.sh            start the app on http://localhost:8080
#   ./start.sh --port 4000  listen somewhere other than port 8080
#   ./start.sh --help     show this message
#   ./start.sh --dev    switches the production mode to dev mode
#   ./start.sh --test switches to a test run
#
# This is for development. On a server, systemd starts the app instead.
#
# Works on macOS and Linux.

set -euo pipefail

# Vaadin 24+ requires Java 21 or newer.
REQUIRED_JAVA_MAJOR=21
PORT_OVERRIDE=""
PRODUCTION_MODE=true #needed to bypass paywall requirements
TEST_RUN=false #test run flag
# --- helpers ----------------------------------------------------------------

say() {
    printf '==> %s\n' "$1"
}

die() {
    printf 'ERROR: %s\n' "$1" >&2
    exit 1
}

usage() {
    awk 'NR>1 { if (/^#/) { sub(/^# ?/, ""); print } else { exit } }' "$0"
    exit 0
}

# --- options ----------------------------------------------------------------

while [ $# -gt 0 ]; do
    case "$1" in
        -p|--port)
            [ $# -ge 2 ] || die "--port needs a number, for example: --port 4000"
            case "$2" in
                ''|*[!0-9]*) die "--port needs a number, got '$2'" ;;
            esac
            PORT_OVERRIDE="$2"
            shift 2
            ;;
        --dev|--d)
            PRODUCTION_MODE=false # Option to drop back to dev mode if needed
            shift
            ;;
        -h|--help)
            usage
            ;;
        --test|--t)
            TEST_RUN=true
            shift
            ;;
        *)
            die "unknown option '$1' (try --help)"
            ;;
    esac
done

# Run from the project root no matter where this script was called from.
PROJECT_DIR="$(cd -P -- "$(dirname -- "${BASH_SOURCE[0]:-$0}")" && pwd -P)"
cd "$PROJECT_DIR"

# --- Step 1: Check required tools -------------------------------------------

command -v java >/dev/null 2>&1 \
    || die "Java is not installed. Get JDK ${REQUIRED_JAVA_MAJOR} or newer from https://adoptium.net/"

command -v javac >/dev/null 2>&1 \
    || die "javac (Java compiler) is not installed. Please install the full JDK ${REQUIRED_JAVA_MAJOR} (e.g., openjdk-21-jdk)."

JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F. '{print $1}')
if [ "$JAVA_VERSION" = "1" ]; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F. '{print $2}')
fi

if [ "$JAVA_VERSION" -lt "$REQUIRED_JAVA_MAJOR" ]; then
    die "Java version is too old (found Java $JAVA_VERSION). This Vaadin app needs Java ${REQUIRED_JAVA_MAJOR} or newer."
fi

#MYSQL server check
command -v mysql >/dev/null 2>&1 \
    || die "MySQL is not installed. Please install MySQL server."

# --- Auto-Check if MySQL/MariaDB is Running & Responding ---
say "Checking if MySQL/MariaDB server is running..."

# Try a silent ping or a quick query to see if the server responds
if mysqladmin ping --silent 2>/dev/null; then
    say "Database server is up and running!"
else
    say "Warning: Database server is not responding."
    
    # Try to start it automatically if on a Linux/WSL system with systemctl
    say "Attempting to start database service..."
    sudo systemctl start mariadb 2>/dev/null || sudo systemctl start mysql 2>/dev/null || sudo net start MYSQL80 || true
    
    # check again to see if it started successfully
    if mysqladmin ping --silent 2>/dev/null; then
        say "Successfully started and connected to the database server!"
    else
        die "Could not start or connect to the database server. Please start it manually."
    fi
fi
[ -f pom.xml ] || die "no pom.xml here. Run this script from inside the project folder."
[ -f ./mvnw ] || die "no Maven wrapper (mvnw) found in project root."

# --- Step 2: Install project dependencies & build ---------------------------
# For Maven/Vaadin, running a quick compile/package ensures dependencies are 
# downloaded and the Vaadin frontend build runs successfully on first clone.

if [ "$PRODUCTION_MODE" = true ]; then
    say "Building production frontend assets (this will take a moment)..."
    # This generates a compressed production bundle and turns off devmode checks
    ./mvnw clean package -DskipTests
else
    say "Installing dependencies and building development frontend assets..."
    ./mvnw dependency:resolve compile
fi
# --- Step 3: Create anything the app needs (Database / Sample Data) ----------
# Spring Boot / Vaadin typically uses H2 or an embedded DB file for local dev.
# If your app uses an explicit file database (e.g., data/todo.db), ensure 
# the directory exists here:
# mkdir -p data

say "Ensuring db connection is valid"
if [ ! -f .env ]; then
    if [ -f .env.example ]; then
        cp .env.example .env
        say "Created .env file from .env.example template."
    else
        # Or generate default values directly in the script
        echo "DB_DATABASE=velorim_crm" > .env
        echo "DB_USERNAME=vaadin" >> .env
        echo "DB_PASSWORD=VelorimVaadin12!" >> .env
        echo "DB_VAADIN_USERNAME=vaadin" >> .env
        echo "DB_VAADIN_PASSWORD=Vaadin_Full_Stack!" >> .env
    fi
fi

if [ -f .env ]; then
    #check the vars exist in the db file
    required_vars=("DB_DATABASE" "DB_USERNAME" "DB_PASSWORD" "DB_VAADIN_USERNAME" "DB_VAADIN_PASSWORD")
    required_vals=("DB_DATABASE=velorim_crm" "DB_USERNAME=vaadin" "DB_PASSWORD=VelorimVaadin12!" "DB_VAADIN_USERNAME=vaadin" "DB_VAADIN_PASSWORD=Vaadin_Full_Stack!")

    sed -i -e '$a\' .env

    for i in "${!required_vars[@]}"; do
        var="${required_vars[$i]}"
        if ! grep -q "^${var}=" .env; then
            echo "${var} missing, adding it to .env file"
            echo "${required_vals[$i]}" >> .env
        fi
    done

    set -o allexport
    source .env
    set +o allexport
fi

say "Creating MYSQL Database and user if not already present"

sudo mysql <<EOF
CREATE DATABASE IF NOT EXISTS \`${DB_DATABASE}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER IF NOT EXISTS '${DB_VAADIN_USERNAME}'@'localhost' IDENTIFIED BY '${DB_VAADIN_PASSWORD}';
CREATE USER IF NOT EXISTS '${DB_VAADIN_USERNAME}'@'%' IDENTIFIED BY '${DB_VAADIN_PASSWORD}';
GRANT ALL PRIVILEGES ON \`${DB_DATABASE}\`.* TO '${DB_VAADIN_USERNAME}'@'localhost';
GRANT ALL PRIVILEGES ON \`${DB_DATABASE}\`.* TO '${DB_VAADIN_USERNAME}'@'%';
FLUSH PRIVILEGES;
EOF

say "Database and user setup completed."
say "Database and user setup completed."

#Table creation
COUNTRY_FILE="deploy/mysql/countries.sql"
if [ -f "$COUNTRY_FILE" ]; then
    say "Importing countries from $COUNTRY_FILE..."
    mysql -u"${DB_VAADIN_USERNAME}" -p"${DB_VAADIN_PASSWORD}" "${DB_DATABASE}" < "$COUNTRY_FILE"
    say "Countries imported successfully!"
else
    say "Warning: $COUNTRY_FILE not found, skipping country import."
fi
say "MySQL version: $(mysql --version)"

SCHEMA_FILE="deploy/mysql/schema.sql"
if [ -f "$SCHEMA_FILE" ]; then
    say "Importing schema from $SCHEMA_FILE..."
    mysql -u"${DB_VAADIN_USERNAME}" -p"${DB_VAADIN_PASSWORD}" "${DB_DATABASE}" < "$SCHEMA_FILE"
    say "Schema imported successfully!"
else
    say "Warning: $SCHEMA_FILE not found, skipping schema import."
fi

EXAMPLE_FILE="deploy/mysql/exampleData.sql"
if [ -f "$EXAMPLE_FILE" ]; then
    say "Importing example data from $EXAMPLE_FILE..."
    mysql -u"${DB_VAADIN_USERNAME}" -p"${DB_VAADIN_PASSWORD}" "${DB_DATABASE}" < "$EXAMPLE_FILE"
    say "Example data imported successfully!"
else
    say "Warning: $EXAMPLE_FILE not found, skipping example data import."
fi
say "MySQL version: $(mysql --version)"


# --- Step 4: Start the app and print the URL ----------------------------------


PORT_IN_USE="${PORT_OVERRIDE:-8080}"


if [ "$TEST_RUN" = true ]; then
    say "Running test files -- press Ctrl+C to stop"
    exec ./mvnw test
elif [ "$PRODUCTION_MODE" = true ]; then
    say "Starting Vaadin app in PRODUCTION MODE on http://localhost:${PORT_IN_USE} -- press Ctrl+C to stop"

    # Locate the compiled standalone jar created by step 2
    TARGET_JAR=$(ls target/*.jar 2>/dev/null | grep -v '\.original$' | head -n 1)

    # Run the compiled code directly so Spring Boot bypasses local licensing loops
    if [ -n "$PORT_OVERRIDE" ]; then
        exec java -jar "$TARGET_JAR" --server.port="$PORT_OVERRIDE"
    else
        exec java -jar "$TARGET_JAR"
    fi
else
    say "Starting Vaadin app in DEVELOPMENT MODE on http://localhost:${PORT_IN_USE} -- press Ctrl+C to stop"
    MAVEN_ARGS="spring-boot:run"
    if [ -n "$PORT_OVERRIDE" ]; then
        MAVEN_ARGS="spring-boot:run -Dspring-boot.run.arguments=--server.port=$PORT_OVERRIDE"
    fi
    exec ./mvnw $MAVEN_ARGS
fi