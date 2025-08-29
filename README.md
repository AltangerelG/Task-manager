# 📝 Task Management Backend Service

A RESTful backend service for managing tasks, built with **Java** and **Quarkus**.

---

## 🚀 Features

- CRUD operations for tasks
- Task status management (`TODO`, `IN_PROGRESS`, `DONE`)
- Automatic timestamp tracking
- Pagination for task listing
- Input validation
- Comprehensive error handling

---

## ⚙️ Prerequisites

- **Java 17** or higher
- **Maven 3.8+**

---

## ▶️ Running the Application

1. **Clone the repository**
2. **Navigate to the project directory**
3. **Run the application:**
   ```bash
   mvn quarkus:dev
   ```

---

## 🧪 Testing

**Run the test suite:**
```bash
./mvnw test
```

**Run the stress test for concurrent requests:**
```bash
./mvnw test -Dtest=TaskResourceTest#testConcurrentRequests
```

---

## 📚 API Documentation

### Base URL

```
http://localhost:8080
```

---

### Welcome Endpoint

**GET /**

**Response:**
```json
{
  "message": "Welcome to Task Management API",
  "version": "1.0.0",
  "endpoints": {
    "tasks": "/tasks",
    "get_all_tasks": "GET /tasks",
    "get_task": "GET /tasks/{id}",
    "create_task": "POST /tasks",
    "update_task": "PUT /tasks/{id}",
    "update_task_status": "PATCH /tasks/{id}/status",
    "delete_task": "DELETE /tasks/{id}"
  },
  "documentation": "See README.md for detailed API documentation"
}
```

---

### Task Endpoints

#### 1. Get All Tasks (with pagination)

**GET** `/tasks?page=0&size=10`

- **Parameters:**
  - `page` (optional): Page number (default: 0)
  - `size` (optional): Number of items per page (default: 10, max: 100)

**Response:**
```json
[
  {
    "id": 1,
    "title": "Complete project proposal",
    "description": "Draft and submit the project proposal for client review",
    "status": "TODO",
    "createdAt": "2023-05-01T10:00:00",
    "updatedAt": "2023-05-01T10:00:00"
  },
  {
    "id": 2,
    "title": "Research new technologies",
    "description": "Explore potential new frameworks and tools for the project",
    "status": "IN_PROGRESS",
    "createdAt": "2023-05-02T14:30:00",
    "updatedAt": "2023-05-03T09:15:00"
  }
]
```
- **Headers:** `X-Total-Count: <total number of tasks>`

---

#### 2. Get a Specific Task

**GET** `/tasks/{id}`

**Response:**
```json
{
  "id": 1,
  "title": "Complete project proposal",
  "description": "Draft and submit the project proposal for client review",
  "status": "TODO",
  "createdAt": "2023-05-01T10:00:00",
  "updatedAt": "2023-05-01T10:00:00"
}
```

---

#### 3. Create a New Task

**POST** `/tasks`  
**Content-Type:** `application/json`

**Request Body:**
```json
{
  "title": "Task title",
  "description": "Task description",
  "status": "TODO"
}
```
- **Required fields:**
  - `title` (string, required, max 100 chars)
  - `description` (string, optional, max 500 chars)
  - `status` (string, optional, default: TODO; values: TODO, IN_PROGRESS, DONE)

**Response (201 Created):**
```json
{
  "id": 3,
  "title": "Task title",
  "description": "Task description",
  "status": "TODO",
  "createdAt": "2023-05-04T09:30:00",
  "updatedAt": "2023-05-04T09:30:00"
}
```

---

#### 4. Update a Task

**PUT** `/tasks/{id}`  
**Content-Type:** `application/json`

**Request Body:**
```json
{
  "title": "Updated title",
  "description": "Updated description",
  "status": "IN_PROGRESS"
}
```
- All fields are optional; only provided fields will be updated.

**Response:**
```json
{
  "id": 1,
  "title": "Updated title",
  "description": "Updated description",
  "status": "IN_PROGRESS",
  "createdAt": "2023-05-01T10:00:00",
  "updatedAt": "2023-05-04T10:30:00"
}
```

---

#### 5. Update Task Status

**PATCH** `/tasks/{id}/status`  
**Content-Type:** `application/json`

**Request Body:**
```json
"DONE"
```

**Response:**
```json
{
  "id": 1,
  "title": "Updated title",
  "description": "Updated description",
  "status": "DONE",
  "createdAt": "2023-05-01T10:00:00",
  "updatedAt": "2023-05-04T11:45:00"
}
```

---

#### 6. Delete a Task

**DELETE** `/tasks/{id}`

**Response:**  
`204 No Content`

---

### ❗ Error Responses

All error responses follow this format:
```json
{
  "error": "Error message description"
}
```
- **Common HTTP status codes:**
  - `200`: Success
  - `201`: Created
  - `400`: Bad Request (validation errors)
  - `404`: Not Found (task not found)
  - `500`: Internal Server Error

---

## 🧑‍💻 Example API Calls

**Create a task**
```bash
curl -X POST "http://localhost:8080/tasks" \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Quarkus","description":"Study Quarkus framework","status":"TODO"}'
```

**Get all tasks**
```bash
curl "http://localhost:8080/tasks?page=0&size=10"
```

**Get a specific task**
```bash
curl "http://localhost:8080/tasks/1"
```

**Update a task**
```bash
curl -X PUT "http://localhost:8080/tasks/1" \
  -H "Content-Type: application/json" \
  -d '{"title":"Learn Quarkus Advanced","description":"Study advanced Quarkus features","status":"IN_PROGRESS"}'
```

**Update task status**
```bash
curl -X PATCH "http://localhost:8080/tasks/1/status" \
  -H "Content-Type: application/json" \
  -d '"DONE"'
```

**Delete a task**
```bash
curl -X DELETE "http://localhost:8080/tasks/1"
```

---