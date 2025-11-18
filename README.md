# 🍊 Citrus API v2

A comprehensive RESTful and GraphQL API built with Kotlin and Ktor, featuring OAuth2 authentication, API key management, webhooks, rate limiting, and full OpenAPI documentation.

## Features

- ✅ **Full CRUD REST API** - Complete product management endpoints
- ✅ **GraphQL API** - Flexible query and mutation support
- ✅ **JWT Authentication** - OAuth2-style token-based auth
- ✅ **API Key Management** - Generate and manage API keys
- ✅ **Webhooks** - Event-driven notifications for product changes
- ✅ **Rate Limiting** - Protect your API from abuse
- ✅ **OpenAPI Documentation** - Interactive Swagger UI
- ✅ **Postman Collection** - Pre-configured API requests
- ✅ **In-Memory Storage** - Fast, simple data persistence

## Tech Stack

- **Kotlin** - Modern JVM language
- **Ktor** - Lightweight web framework
- **GraphQL-Kotlin** - Type-safe GraphQL server
- **JWT** - Secure token authentication
- **Kotlinx Serialization** - JSON handling
- **Gradle** - Build automation

## Quick Start

### Prerequisites

- Java 11 or higher
- Gradle 7.0 or higher

### Running the API

```bash
# Build the project
./gradlew build

# Run the server
./gradlew run
```

The API will start on `http://localhost:8080`

## Authentication

### JWT Authentication

1. **Login to get a JWT token:**

```bash
curl -X POST http://localhost:8080/api/v2/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'
```

Response:
```json
{
  "accessToken": "eyJ0eXAiOiJKV1QiLCJhbGc...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

2. **Use the token in subsequent requests:**

```bash
curl -X GET http://localhost:8080/api/v2/products \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### API Key Authentication

1. **Create an API key (requires JWT token):**

```bash
curl -X POST http://localhost:8080/api/v2/api-keys \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name": "My Application"}'
```

2. **Use the API key:**

```bash
curl -X GET http://localhost:8080/api/v2/products \
  -H "Authorization: Bearer YOUR_API_KEY"
```

### Default Credentials

- Username: `admin` / Password: `admin123`
- Username: `demo` / Password: `demo123`

## API Endpoints

### Health Check

```bash
GET /              # API information
GET /health        # Health status
```

### Authentication

```bash
POST /api/v2/auth/login                 # Login and get JWT token
GET  /api/v2/api-keys                   # List API keys (JWT required)
POST /api/v2/api-keys                   # Create API key (JWT required)
DELETE /api/v2/api-keys/{key}           # Delete API key (JWT required)
```

### Products (REST)

```bash
GET    /api/v2/products                 # List all products
GET    /api/v2/products/{id}            # Get product by ID
POST   /api/v2/products                 # Create product
PUT    /api/v2/products/{id}            # Update product
DELETE /api/v2/products/{id}            # Delete product
```

### Webhooks

```bash
GET    /api/v2/webhooks                 # List webhooks
GET    /api/v2/webhooks/{id}            # Get webhook by ID
POST   /api/v2/webhooks                 # Create webhook
DELETE /api/v2/webhooks/{id}            # Delete webhook
```

### GraphQL

```bash
GET    /api/v2/graphql                  # GraphQL info
POST   /api/v2/graphql                  # Execute GraphQL query/mutation
```

## REST API Examples

### Create a Product

```bash
curl -X POST http://localhost:8080/api/v2/products \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Orange Juice",
    "description": "Fresh squeezed",
    "price": 4.99,
    "category": "beverages",
    "inStock": true
  }'
```

### Update a Product

```bash
curl -X PUT http://localhost:8080/api/v2/products/{product-id} \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "price": 5.99,
    "inStock": false
  }'
```

### Delete a Product

```bash
curl -X DELETE http://localhost:8080/api/v2/products/{product-id} \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## GraphQL Examples

### Query All Products

```bash
curl -X POST http://localhost:8080/api/v2/graphql \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "{ products { id name description price category inStock } }"
  }'
```

### Query Product by ID

```bash
curl -X POST http://localhost:8080/api/v2/graphql \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query GetProduct($id: String!) { product(id: $id) { id name price } }",
    "variables": {"id": "your-product-id"}
  }'
```

### Query Products by Category

```bash
curl -X POST http://localhost:8080/api/v2/graphql \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "query { productsByCategory(category: \"beverages\") { id name price } }"
  }'
```

### Create Product Mutation

```bash
curl -X POST http://localhost:8080/api/v2/graphql \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "mutation CreateProduct($input: CreateProductInput!) { createProduct(input: $input) { id name price } }",
    "variables": {
      "input": {
        "name": "Lemon Tart",
        "description": "Delicious dessert",
        "price": 6.99,
        "category": "desserts",
        "inStock": true
      }
    }
  }'
```

### Update Product Mutation

```bash
curl -X POST http://localhost:8080/api/v2/graphql \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "mutation UpdateProduct($id: String!, $input: UpdateProductInput!) { updateProduct(id: $id, input: $input) { id name price } }",
    "variables": {
      "id": "your-product-id",
      "input": {"price": 7.99}
    }
  }'
```

### Delete Product Mutation

```bash
curl -X POST http://localhost:8080/api/v2/graphql \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "mutation DeleteProduct($id: String!) { deleteProduct(id: $id) }",
    "variables": {"id": "your-product-id"}
  }'
```

## Webhooks

### Create a Webhook Subscription

```bash
curl -X POST http://localhost:8080/api/v2/webhooks \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://webhook.site/your-unique-url",
    "events": ["product.created", "product.updated", "product.deleted"],
    "secret": "my-secret-key"
  }'
```

### Webhook Events

The API triggers webhooks for these events:
- `product.created` - When a product is created
- `product.updated` - When a product is updated
- `product.deleted` - When a product is deleted

### Webhook Payload

```json
{
  "id": "event-uuid",
  "event": "product.created",
  "timestamp": 1234567890,
  "data": {
    "id": "product-id",
    "name": "Product Name",
    "category": "Category"
  }
}
```

Webhooks include these headers:
- `X-Webhook-Secret`: Your webhook secret
- `X-Webhook-Event`: Event type (e.g., "product.created")

## Rate Limiting

The API implements rate limiting to prevent abuse:
- **API endpoints**: 100 requests per 60 seconds
- **Auth endpoints**: 10 requests per 60 seconds

When rate limited, you'll receive a `429 Too Many Requests` response.

## OpenAPI Documentation

Interactive API documentation is available via Swagger UI:

```
http://localhost:8080/swagger
```

The OpenAPI specification is located at:
```
src/main/resources/openapi/documentation.yaml
```

## Postman Collection

Import the Postman collection for easy API testing:

1. Open Postman
2. Import `postman_collection.json`
3. Set the `baseUrl` variable to `http://localhost:8080`
4. Use the "Login" request to get a token
5. The token is automatically saved to the `token` variable

## Project Structure

```
citrus-api-v2/
├── src/main/kotlin/com/citrus/
│   ├── Application.kt              # Main application entry
│   ├── models/
│   │   └── Models.kt               # Data models
│   ├── storage/
│   │   └── Storage.kt              # In-memory storage
│   ├── plugins/
│   │   ├── Serialization.kt        # JSON configuration
│   │   ├── Monitoring.kt           # Logging
│   │   ├── Security.kt             # Authentication
│   │   ├── RateLimiting.kt         # Rate limiting
│   │   └── Routing.kt              # Route configuration
│   ├── routes/
│   │   ├── ProductRoutes.kt        # Product endpoints
│   │   ├── AuthRoutes.kt           # Auth endpoints
│   │   ├── WebhookRoutes.kt        # Webhook endpoints
│   │   └── GraphQLRoutes.kt        # GraphQL endpoint
│   ├── services/
│   │   └── WebhookService.kt       # Webhook delivery
│   └── graphql/
│       └── GraphQLSchema.kt        # GraphQL schema
├── src/main/resources/
│   ├── application.conf            # App configuration
│   └── openapi/
│       └── documentation.yaml      # OpenAPI spec
├── build.gradle.kts                # Build configuration
├── gradle.properties               # Gradle properties
├── settings.gradle.kts             # Gradle settings
└── postman_collection.json         # Postman collection
```

## Configuration

Edit `src/main/resources/application.conf` to configure:

- Server port (default: 8080)
- JWT secret and settings
- Other application settings

## Development

### Build the project

```bash
./gradlew build
```

### Run tests

```bash
./gradlew test
```

### Run the application

```bash
./gradlew run
```

### Build a fat JAR

```bash
./gradlew shadowJar
```

## Production Considerations

Before deploying to production:

1. **Change JWT secret** in `application.conf`
2. **Use environment variables** for sensitive configuration
3. **Implement proper database** instead of in-memory storage
4. **Enable HTTPS**
5. **Add request validation**
6. **Implement proper error handling**
7. **Add logging and monitoring**
8. **Set up rate limiting per user/API key**
9. **Implement webhook retry logic**
10. **Add API versioning strategy**

## License

Part of Citrus Enterprise Platform

## Support

For issues or questions, please contact the Citrus API Team.
