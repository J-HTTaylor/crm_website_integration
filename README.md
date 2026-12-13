# Crm project overview
TODO add full description of this

## Required packages
Java 21+ and java JDK 21+
MySQL 8.0 or newer
mariaDB or mysql server
please ensure that the .env file is created if you change you root password or wish to use a different user

## Running the program
After install the required packages run
```
./start.sh
```
This will download any dependecies needed (so it may run longer on the first run).
To get the test to run, run the files on a different port or run it in develoment mode where changes are shown in real time use the following commands:

```
./start.sh            start the app on http://localhost:8080
./start.sh --port 4000  listen somewhere other than port 8080
./start.sh --help | --h    show this message
./start.sh --dev  | --d  switches the production mode to dev mode
./start.sh --test | --tswitches to a test run
```

```
./start.sh --test | --t
```
will only run the test file and will not keep the server running after it has completed