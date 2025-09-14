# User Data API

A Spring Boot REST API for managing user data with parent-child relationship functionality.

## Features

- **User Types**: Parent and Child user types
- **Parent Management**: Full CRUD operations for parents with address information
- **Child Management**: Full CRUD operations for children with parent relationship
- **Cascade Deletion**: Automatic deletion of children when a parent is deleted
- **Validation**: Comprehensive input validation and error handling
- **Database**: MySQL integration with JPA
- **Testing**: Comprehensive unit tests

## Requirements

- Java 21
- MySQL 8.0+
- Maven 3.6+

## Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd user_data_api_java
   ```

2. **Set up MySQL database**
   Create the database (you can use an existing MySQL user or create a new one):
   ```sql
   CREATE DATABASE userdata_db;
   ```
   
   Optionally create a dedicated user:
   ```sql
   CREATE USER 'userdata_user'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON userdata_db.* TO 'userdata_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

   Alternatively, you can import the provided database schema:
   ```bash
   mysql -u root -p userdata_db < userdata_db.sql
   ```

3. **Configure database connection**
   Update `src/main/resources/application.properties` with your MySQL credentials:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/userdata_db
   spring.datasource.username=userdata_user
   spring.datasource.password=password
   ```

4. **Install dependencies and build**
   ```bash
   mvn clean install
   ```
   Or using the Maven wrapper:
   ```bash
   ./mvnw clean install
   ```

## Running the Application

1. **Start MySQL server**
   Make sure your MySQL server is running on localhost:3306

2. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

   Or using the Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```

3. **Access the API**
   The application will be available at `http://localhost:8080`

4. **Stop the application**
   Press `Ctrl+C` in the terminal to gracefully stop the Spring Boot server

## API Endpoints

### Parents

- `GET /api/parents` - Get all parents
- `GET /api/parents/{id}` - Get parent by ID
- `POST /api/parents` - Create a new parent
- `PUT /api/parents/{id}` - Update parent by ID
- `DELETE /api/parents/{id}` - Delete parent by ID

### Children

- `GET /api/children` - Get all children
- `GET /api/children/{id}` - Get child by ID
- `GET /api/children/parent/{parentId}` - Get children by parent ID
- `POST /api/children` - Create a new child
- `PUT /api/children/{id}` - Update child by ID
- `DELETE /api/children/{id}` - Delete child by ID

## Request/Response Examples

### Create Parent (using curl)
```bash
curl -X POST http://localhost:8080/api/parents \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001"
  }'
```

### Create Child (using curl)
```bash
curl -X POST http://localhost:8080/api/children \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alice",
    "lastName": "Doe",
    "parent": {
      "id": 1
    }
  }'
```

### Testing API Endpoints (using PowerShell on Windows)
After starting the application, you can fetch JSON responses directly from PowerShell:

**GET Requests (Return expected JSON structures with 200 OK):**

- Get all parents:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/parents" | ConvertTo-Json
```

- Get all children:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/children" | ConvertTo-Json
```

- Get parent by ID (replace 1 with actual ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/parents/1" | ConvertTo-Json
```

- Get child by ID (replace 2 with actual ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/children/2" | ConvertTo-Json
```

- Get children by parent ID (replace 1 with actual parent ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/children/parent/1" | ConvertTo-Json
```

**POST Requests (Create new entities with required fields and relationships, 201 Created, returns created object):**

- Create parent:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/parents" -Method Post -Body '{"firstName":"New","lastName":"Parent","street":"New St","city":"New City","state":"NC","zipCode":"12345"}' -ContentType "application/json"
```

- Create child (replace 1 with existing parent ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/children" -Method Post -Body '{"firstName":"NewChild","lastName":"Child","parent":{"id":1}}' -ContentType "application/json"
```

**PUT Requests (Update existing entities, 200 OK, returns updated object):**

- Update parent (replace 1 with ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/parents/1" -Method Put -Body '{"firstName":"Updated","lastName":"Parent","street":"Updated St","city":"Updated City","state":"UC","zipCode":"54321"}' -ContentType "application/json"
```

- Update child (replace 2 with ID, optional new parent ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/children/2" -Method Put -Body '{"firstName":"UpdatedChild","lastName":"Child","parent":{"id":1}}' -ContentType "application/json"
```

**DELETE Requests (Remove entities, 204 No Content for success; cascades for parents):**

- Delete child (replace 2 with ID):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/children/2" -Method Delete
```

- Delete parent (replace 1 with ID; cascades to children):
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/parents/1" -Method Delete
```

For POST/PUT requests, use `-Method Post`/`-Method Put` and `-Body` for JSON data. DELETE returns 204 No Content on success (no body). These commands will display the JSON output in a formatted way, including any pre-populated data from the database.

## Response Examples

### GET All Parents (Sample Output with Pre-populated Data)
```json
[
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "userType": "PARENT",
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "children": [
      {
        "id": 2,
        "firstName": "Jane",
        "lastName": "Doe",
        "userType": "CHILD"
      }
    ]
  }
]
```

### GET All Children (Sample Output with Pre-populated Data)
```json
[
  {
    "id": 2,
    "firstName": "Jane",
    "lastName": "Doe",
    "userType": "CHILD",
    "parent": {
      "id": 1,
      "firstName": "John",
      "lastName": "Doe",
      "userType": "PARENT"
    }
  }
]
```

### Create Parent (Request Body Example)
```json
{
  "firstName": "John",
  "lastName": "Doe",
  "street": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001"
}
```

### Parent Response (After Creation)
```json
{
  "id": 1,
  "firstName": "John",
  "lastName": "Doe",
  "userType": "PARENT",
  "street": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001"
}
```

### Create Child (Request Body Example)
```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "parent": {
    "id": 1
  }
}
```

### Child Response (After Creation)
```json
{
  "id": 2,
  "firstName": "Jane",
  "lastName": "Doe",
  "userType": "CHILD",
  "parent": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "userType": "PARENT"
  }
}
```

## Testing

Run the test suite:

```bash
mvn test
```

Or using the Maven wrapper (recommended for consistent builds across environments):

```bash
./mvnw test
```

(Or `.\mvnw.cmd test` on Windows)

The test suite includes comprehensive unit tests for:
- Parent service functionality
- Child service functionality
- Validation and error handling

## Database Schema

The application uses JPA with table-per-class inheritance strategy:

- `users` - Base table with common user fields
- `parents` - Extended table with address fields
- `children` - Extended table with parent relationship

A database schema export (`userdata_db.sql`) is included in the project root for easy database setup.

## Validation Rules

- **Parent**: All fields (firstName, lastName, street, city, state, zipCode) are required
- **Child**: firstName, lastName, and parent ID are required
- **Parent-child relationship**: Child must belong to an existing parent
- **Cascade deletion**: Deleting a parent automatically deletes all associated children

## Error Handling

The API returns appropriate HTTP status codes:
- `200 OK` - Successful request
- `201 Created` - Resource created successfully
- `400 Bad Request` - Validation errors or invalid input
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server-side errors

## Development Standards

- **Java 21** with modern language features
- **Spring Boot 3.5.5** with embedded Tomcat server
- **JPA/Hibernate** for database operations
- **Jakarta Validation** for input validation
- **JUnit 5** and **Mockito** for testing
- **Maven** for dependency management and build automation
- **RESTful API design** principles
- **Proper error handling** and validation
- **Clean code** and proper documentation
- **Checkstyle** for code quality and linting

## Code Quality and Linting

The project includes Checkstyle configuration to enforce coding standards:

- **Checkstyle configuration**: `checkstyle.xml` in project root
- **Run checkstyle**: `mvn checkstyle:check`
- **Checkstyle is integrated** into the Maven build process and will run automatically during `mvn install`
- **Code style rules** include:
  - Proper naming conventions
  - Import organization
  - Whitespace rules
  - Code complexity limits
  - Documentation requirements
  - And many other best practices

## Troubleshooting

1. **Database connection issues**: Verify MySQL is running and credentials are correct
2. **Port conflicts**: Change `server.port` in `application.properties`
3. **Build issues**: Run `mvn clean install` to refresh dependencies

## License

This project is created for interview purposes.
