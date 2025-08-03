# Inventory Management System - REST API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication
- Basic authentication is configured (admin/admin for development)
- JWT can be implemented later for production

## Common Response Format
```json
{
  "success": true/false,
  "message": "Success message or error description",
  "data": {...},
  "errors": ["error1", "error2"] // Only for validation errors
}
```

## Pagination Response Format
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "content": [...],
    "page": 0,
    "size": 20,
    "totalElements": 100,
    "totalPages": 5,
    "first": true,
    "last": false
  }
}
```

## REST Endpoints

### 1. Party Management
- `POST /api/parties` - Create new party
- `GET /api/parties/{id}` - Get party by ID
- `GET /api/parties` - Get all parties (with pagination, sorting, search)
- `PUT /api/parties/{id}` - Update party
- `DELETE /api/parties/{id}` - Soft delete party

**Query Parameters for GET /api/parties:**
- `page` (default: 0) - Page number
- `size` (default: 20) - Page size
- `sortBy` (default: "partyId") - Sort field
- `sortDir` (default: "asc") - Sort direction (asc/desc)
- `search` - Search in party name or GSTN

### 2. Store Management
- `POST /api/stores` - Create new store
- `GET /api/stores/{id}` - Get store by ID
- `GET /api/stores` - Get all stores (with pagination, sorting, search)
- `PUT /api/stores/{id}` - Update store
- `DELETE /api/stores/{id}` - Soft delete store

**Query Parameters for GET /api/stores:**
- `page`, `size`, `sortBy`, `sortDir` - Standard pagination
- `search` - Search in store name, city, or state
- `city` - Filter by city

### 3. Warehouse Management
- `POST /api/warehouses` - Create new warehouse
- `GET /api/warehouses/{id}` - Get warehouse by ID
- `GET /api/warehouses` - Get all warehouses (with pagination, sorting, search)
- `PUT /api/warehouses/{id}` - Update warehouse
- `DELETE /api/warehouses/{id}` - Soft delete warehouse

### 4. Item Group Management
- `POST /api/item-groups` - Create new item group
- `GET /api/item-groups/{id}` - Get item group by ID
- `GET /api/item-groups` - Get all item groups (with pagination, sorting, search)
- `PUT /api/item-groups/{id}` - Update item group
- `DELETE /api/item-groups/{id}` - Soft delete item group

### 5. Item Management
- `POST /api/items` - Create new item
- `GET /api/items/{id}` - Get item by ID
- `GET /api/items` - Get all items (with pagination, sorting, search)
- `GET /api/items/by-group/{itemGroupId}` - Get items by item group
- `PUT /api/items/{id}` - Update item
- `DELETE /api/items/{id}` - Soft delete item

### 6. Stock In Management
- `POST /api/stock-ins` - Create new stock in entry
- `GET /api/stock-ins/{id}` - Get stock in by ID
- `GET /api/stock-ins` - Get all stock ins (with pagination, sorting, filtering)
- `GET /api/stock-ins/by-item/{itemId}` - Get stock ins by item
- `GET /api/stock-ins/by-warehouse/{warehouseId}` - Get stock ins by warehouse
- `PUT /api/stock-ins/{id}` - Update stock in
- `DELETE /api/stock-ins/{id}` - Soft delete stock in

### 7. Stock Out Management
- `POST /api/stock-outs` - Create new stock out entry
- `GET /api/stock-outs/{id}` - Get stock out by ID
- `GET /api/stock-outs` - Get all stock outs (with pagination, sorting, filtering)
- `GET /api/stock-outs/by-item/{itemId}` - Get stock outs by item
- `GET /api/stock-outs/by-warehouse/{warehouseId}` - Get stock outs by warehouse
- `PUT /api/stock-outs/{id}` - Update stock out
- `DELETE /api/stock-outs/{id}` - Soft delete stock out

### 8. Stock Item Management (Serial Number Tracking)
- `POST /api/stock-items` - Create new stock item
- `GET /api/stock-items/{id}` - Get stock item by ID
- `GET /api/stock-items` - Get all stock items (with pagination, sorting, filtering)
- `GET /api/stock-items/by-serial/{serialNo}` - Get stock item by serial number
- `PUT /api/stock-items/{id}` - Update stock item
- `DELETE /api/stock-items/{id}` - Soft delete stock item

### 9. Lookup/Category Management
- Stock In Categories: `/api/stock-in-categories`
- Stock Out Categories: `/api/stock-out-categories`
- Delivery Statuses: `/api/delivery-statuses`
- Installation Statuses: `/api/installation-statuses`
- Logistics Provider Categories: `/api/logistics-provider-categories`

### 10. User & Role Management
- `POST /api/users` - Create new user
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users` - Get all users
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Soft delete user
- `POST /api/users/{userId}/roles/{roleId}` - Assign role to user
- `DELETE /api/users/{userId}/roles/{roleId}` - Remove role from user

## HTTP Status Codes Used
- `200 OK` - Successful GET requests
- `201 Created` - Successful POST requests
- `400 Bad Request` - Validation errors or malformed requests
- `404 Not Found` - Resource not found
- `409 Conflict` - Duplicate resource (e.g., duplicate GSTN)
- `500 Internal Server Error` - Unexpected server errors

## Features Implemented
- Full CRUD operations for all entities
- Soft delete functionality
- Pagination, sorting, and search
- Input validation with proper error messages
- Foreign key validation before inserts/updates
- Consistent API response format
- Global exception handling
- Audit fields (created_at, updated_at, created_by, etc.)

## Database Schema
- All entities extend BaseEntity for common audit fields
- Foreign key relationships properly defined
- Soft delete support with is_deleted flag
- Serial number management for items requiring it
- User-role many-to-many relationship
