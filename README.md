# Real Estate Backend Application

This is a full-stack backend application built with Java and Micronaut for a Real Estate platform. It integrates an RDF Graph Database using Apache Jena and executes SPARQL queries.

## Features

- REST APIs for managing Properties, Cities, Agents, and Amenities
- Micronaut framework for controllers and dependency injection
- RDF data storage with Apache Jena TDB2
- SPARQL queries for data retrieval and manipulation
- JSON responses
- Exception handling and validation
- Dockerized application

## Project Structure

```
src/
├── main/
│   ├── java/com/realestate/
│   │   ├── controller/     # REST controllers
│   │   ├── model/          # Data models
│   │   ├── service/        # Business logic
│   │   ├── repository/     # RDF repository
│   │   └── exception/      # Exception handlers
│   └── resources/
│       ├── application.yml # Configuration
│       └── rdf-schema.ttl  # RDF ontology
└── test/
    └── java/com/realestate/ # Tests
```

## Entities

- **Property**: id, name, description, price, cityId, agentId, amenityIds
- **City**: id, name, country
- **Agent**: id, name, email, phone
- **Amenity**: id, name, description

Relationships are modeled using RDF triples.

## API Endpoints

### Properties
- `GET /properties` - Get all properties
- `GET /properties/{id}` - Get property by ID
- `GET /properties/city/{cityId}` - Get properties by city
- `POST /properties` - Create property
- `PUT /properties/{id}` - Update property
- `DELETE /properties/{id}` - Delete property

### Cities
- `GET /cities` - Get all cities
- `GET /cities/{id}` - Get city by ID
- `POST /cities` - Create city
- `PUT /cities/{id}` - Update city
- `DELETE /cities/{id}` - Delete city

### Agents
- `GET /agents` - Get all agents
- `GET /agents/{id}` - Get agent by ID
- `POST /agents` - Create agent
- `PUT /agents/{id}` - Update agent
- `DELETE /agents/{id}` - Delete agent

### Amenities
- `GET /amenities` - Get all amenities
- `GET /amenities/{id}` - Get amenity by ID
- `POST /amenities` - Create amenity
- `PUT /amenities/{id}` - Update amenity
- `DELETE /amenities/{id}` - Delete amenity

## SPARQL Query Examples

### Get all properties
```sparql
PREFIX : <http://realestate.org/>
SELECT ?id ?name ?description ?price ?cityId ?agentId WHERE {
  ?property a :Property ;
  :id ?id ;
  :name ?name ;
  OPTIONAL { ?property :description ?description } ;
  :price ?price ;
  :hasCity ?city .
  ?city :id ?cityId .
  :hasAgent ?agent .
  ?agent :id ?agentId
}
```

### Get properties by city
```sparql
PREFIX : <http://realestate.org/>
SELECT ?id ?name ?description ?price ?agentId WHERE {
  ?property a :Property ;
  :id ?id ;
  :name ?name ;
  OPTIONAL { ?property :description ?description } ;
  :price ?price ;
  :hasCity <http://realestate.org/city/{cityId}> ;
  :hasAgent ?agent .
  ?agent :id ?agentId
}
```

## Building and Running

### Prerequisites
- Java 17
- Maven 3.6+

### Build
```bash
mvn clean compile
```

### Run
```bash
mvn mn:run
```

The application will start on http://localhost:8080

### Build JAR
```bash
mvn clean package
```

### Docker
```bash
docker build -t realestate-backend .
docker run -p 8080:8080 realestate-backend
```

## RDF Data Model

The RDF schema is defined in `src/main/resources/rdf-schema.ttl`. It includes classes for Property, City, Agent, Amenity and their properties and relationships.

Data is stored in a TDB2 dataset in the `realestate.tdb` directory.

## Validation

Input validation is handled using Micronaut's validation annotations. Invalid requests return a 400 Bad Request with error details.

## Exception Handling

Global exception handler catches validation exceptions and returns appropriate error responses.