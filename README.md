# Crm project overview
This program was  built and designed to run in Vaadin 25 and java 21+ makinguse of MYSQL 8.0 or mariaDB database servers

The system will build a full stack website with a custom integration with a crm style addon that is user locked. On running the start command the system will create the needed databases and populate them with example information.
When running the user will have the abilty to access 5 pages without haivng to loing (Home, Find your centre, About us, Contact us and the login pages).
To access the rest of the pages the user must log into the system with details that can be found in the exampleData.sql file, found in 
```
deploy\mysql\exampleData.sql
```
Once logged in the user will be able to traverse the rest of the the website gaining access to: Overview, Locations, Products, Dilveries and collections and the profile page.

Through the entirity of the the website a user will be able to:
- Learn more about the company and its scheme
- Find centres that are part of the scheme that are near to the user and take the desired items from them
- contact the company directly via the use of a fill form or they can contact the directly with the email and phone number provided
- Gain an overview of the company and upcoming events
- see all products, the details about them and filter though them
- see all locations, their detials and filter through them
- See all past and future colections and filter through them
- update their account's name, password, email, avatar image and delete the account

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