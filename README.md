# Property Management Service

A secure Spring Boot REST API for managing properties with comprehensive security features including encryption at rest and in transit, JWT authentication, and protection against man-in-the-middle attacks.

## Security Features

### 1. Data Encryption at Rest
- **AES-256 encryption** for sensitive property fields (name, address)
- **BCrypt password hashing** for user passwords
- **Jasypt encryption** for database credentials and secrets in configuration files

### 2. Data Encryption in Transit
- **HTTPS/TLS 1.2 & 1.3** for all API communications
- **PostgreSQL SSL connection** for database communications
- **JWT tokens** for secure stateless authentication

### 3. Protection Against Man-in-the-Middle Attacks
- TLS/SSL certificates for encrypted connections
- Secure cookie settings (HttpOnly, Secure, SameSite)
- Strong cipher suites
- Certificate validation

### 4. Authentication & Authorization
- **JWT (JSON Web Token)** based authentication
- Role-based access control (RBAC)
- Secure password requirements
- User ownership verification for all CRUD operations

## Technology Stack

- **Spring Boot 3.2.1**
- **PostgreSQL** (with SSL support)
- **Spring Security** (authentication & authorization)
- **JWT** (io.jsonwebtoken)
- **Jasypt** (property encryption)
- **Maven** (build tool)
- **Java 17**

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- PostgreSQL 12 or higher
- OpenSSL (for generating SSL certificates)

## Database Setup

### 1. Install PostgreSQL

```bash
# Ubuntu/Debian
sudo apt-get install postgresql postgresql-contrib

# macOS
brew install postgresql
```

### 2. Create Database

```bash
sudo -u postgres psql

CREATE DATABASE propertydb;
CREATE USER postgres WITH ENCRYPTED PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE propertydb TO postgres;
\q
```

### 3. Enable SSL in PostgreSQL

Edit `postgresql.conf`:
```
ssl = on
ssl_cert_file = 'server.crt'
ssl_key_file = 'server.key'
```

## SSL Certificate Setup

### 1. Generate Self-Signed Certificate for Development

```bash
# Generate keystore for Spring Boot
keytool -genkeypair -alias property-service -keyalg RSA -keysize 2048 \
  -storetype PKCS12 -keystore keystore.p12 -validity 3650 \
  -dname "CN=localhost, OU=Development, O=PropertyManagement, L=City, ST=State, C=US"

# Move keystore to resources folder
mv keystore.p12 src/main/resources/
```

**Note**: For production, use certificates from a trusted Certificate Authority (CA) like Let's Encrypt.

## Configuration Setup

### 1. Encrypt Sensitive Properties

Set your master encryption password as an environment variable:

```bash
export JASYPT_ENCRYPTOR_PASSWORD=YourVerySecureMasterPassword123!
```

### 2. Encrypt Database Password

```bash
mvn jasypt:encrypt-value \
  -Djasypt.encryptor.password=${JASYPT_ENCRYPTOR_PASSWORD} \
  -Djasypt.plugin.value="your_database_password"
```

This will output something like:
```
ENC(pK9mL8nH7jG6fD5sA4qW3eR2tY1uI0oP)
```

### 3. Encrypt Other Secrets

Encrypt the following values and update `application.properties`:

```bash
# Encrypt database username
mvn jasypt:encrypt-value -Djasypt.encryptor.password=${JASYPT_ENCRYPTOR_PASSWORD} -Djasypt.plugin.value="postgres"

# Encrypt JWT secret key (must be at least 256 bits)
mvn jasypt:encrypt-value -Djasypt.encryptor.password=${JASYPT_ENCRYPTOR_PASSWORD} -Djasypt.plugin.value="MyVerySecureJWTSecretKeyThatIsAtLeast256BitsLongForSecurity12345"

# Encrypt AES encryption key (must be exactly 32 characters for AES-256)
mvn jasypt:encrypt-value -Djasypt.encryptor.password=${JASYPT_ENCRYPTOR_PASSWORD} -Djasypt.plugin.value="12345678901234567890123456789012"

# Encrypt keystore password
mvn jasypt:encrypt-value -Djasypt.encryptor.password=${JASYPT_ENCRYPTOR_PASSWORD} -Djasypt.plugin.value="changeit"
```

### 4. Update application.properties

Replace the ENC(...) values in `src/main/resources/application.properties` with your encrypted values.

## Running the Application

### 1. Build the Project

```bash
mvn clean install
```

### 2. Run the Application

```bash
# Set the Jasypt encryption password
export JASYPT_ENCRYPTOR_PASSWORD=YourVerySecureMasterPassword123!

# Run the application
mvn spring-boot:run
```

Or run the JAR file:

```bash
java -jar target/property-management-service-1.0.0.jar
```

The application will start on **https://localhost:8443** (HTTPS)

## API Endpoints

### Authentication Endpoints (Public)

#### Register a New User
```bash
curl -k -X POST https://localhost:8443/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "SecurePass123!"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "username": "john_doe",
  "email": "john@example.com",
  "role": "USER"
}
```

#### Login
```bash
curl -k -X POST https://localhost:8443/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "SecurePass123!"
  }'
```

### Property Endpoints (Requires Authentication)

**Note**: Include the JWT token in the Authorization header for all property endpoints.

#### Create Property
```bash
curl -k -X POST https://localhost:8443/api/properties \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "Sunset Apartments",
    "address": "123 Main Street, City, State 12345",
    "units": 24
  }'
```

#### Get All Properties
```bash
curl -k -X GET https://localhost:8443/api/properties \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Get Property by ID
```bash
curl -k -X GET https://localhost:8443/api/properties/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

#### Update Property
```bash
curl -k -X PUT https://localhost:8443/api/properties/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "Sunset Apartments Updated",
    "address": "123 Main Street, City, State 12345",
    "units": 26
  }'
```

#### Delete Property
```bash
curl -k -X DELETE https://localhost:8443/api/properties/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Security Architecture

### Encryption Flow

1. **Registration/Login**:
   - User password is hashed with BCrypt (10 rounds)
   - JWT token is generated and signed with HS512

2. **Property Creation**:
   - Client sends data over HTTPS (TLS encrypted)
   - Property name and address are encrypted with AES-256
   - Encrypted data is stored in PostgreSQL
   - PostgreSQL connection uses SSL

3. **Property Retrieval**:
   - JWT token validates user authentication
   - Ownership verification ensures user can only access their properties
   - Encrypted data is decrypted before sending to client
   - Response sent over HTTPS

### Security Layers

```
┌─────────────────────────────────────┐
│   Client (HTTPS/TLS)                │
└──────────────┬──────────────────────┘
               │ TLS 1.3 Encryption
┌──────────────▼──────────────────────┐
│   Spring Security + JWT Filter      │
│   - Token Validation                │
│   - Authentication                  │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Service Layer                     │
│   - AES-256 Encryption/Decryption   │
│   - Authorization Check             │
└──────────────┬──────────────────────┘
               │ PostgreSQL SSL
┌──────────────▼──────────────────────┐
│   PostgreSQL Database               │
│   - Encrypted Data at Rest          │
│   - BCrypt Passwords                │
└─────────────────────────────────────┘
```

## Password Management

### Hidden Passwords

All passwords are hidden using Jasypt encryption:

1. **Application Properties**: Database passwords, JWT secrets, and encryption keys are encrypted
2. **User Passwords**: Stored as BCrypt hashes in the database
3. **Environment Variable**: Master encryption password (`JASYPT_ENCRYPTOR_PASSWORD`) must be set

### Working with Hidden Passwords

The application decrypts configuration passwords automatically at runtime:

```java
// Jasypt automatically decrypts ENC(...) values
@Value("${spring.datasource.password}")
private String dbPassword; // This will be the decrypted value
```

## Production Deployment Checklist

- [ ] Use certificates from a trusted CA (e.g., Let's Encrypt)
- [ ] Store `JASYPT_ENCRYPTOR_PASSWORD` in a secure secrets manager
- [ ] Use strong, unique passwords for all services
- [ ] Enable PostgreSQL SSL with proper certificates
- [ ] Set up firewall rules to restrict database access
- [ ] Use environment-specific configuration files
- [ ] Enable application monitoring and logging
- [ ] Implement rate limiting for API endpoints
- [ ] Set up regular security audits
- [ ] Keep dependencies updated

## Troubleshooting

### Issue: "Unable to decrypt properties"
**Solution**: Ensure `JASYPT_ENCRYPTOR_PASSWORD` environment variable is set correctly.

### Issue: "SSL handshake failed"
**Solution**: Check that `keystore.p12` exists in `src/main/resources/` and password is correct.

### Issue: "Access Denied"
**Solution**: Verify JWT token is valid and user has permission to access the resource.

### Issue: "Connection refused to PostgreSQL"
**Solution**: Ensure PostgreSQL is running and SSL is properly configured.

## Testing

Run tests with:
```bash
mvn test
```

## License

MIT License

## Support

For issues or questions, please open an issue in the repository.
