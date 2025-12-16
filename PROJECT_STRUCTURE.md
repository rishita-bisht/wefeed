# 🗺️ WeFeed Project Directory Map

## Complete Project Structure

```
wefeed-project/
│
├── 📄 README.md                          ← START HERE! Complete guide
├── 📄 QUICKSTART.md                      ← 30-minute quick start
├── 📄 TESTING_CHECKLIST.md               ← All test cases
├── 📄 PROJECT_SUMMARY.md                 ← What was created
├── 📄 setup.bat                          ← Windows setup script
│
├── 📁 backend/                           ← Spring Boot REST API
│   │
│   ├── 📄 pom.xml                        ← Maven configuration
│   │                                      (Spring Boot, MySQL, JPA)
│   │
│   └── src/main/
│       │
│       ├── java/com/wefeed/
│       │   │
│       │   ├── 📄 WeFeedApplication.java
│       │   │   └─ @SpringBootApplication entry point
│       │   │   └─ Starts server on port 8080
│       │   │
│       │   ├── 📁 model/                 ← Database Entities
│       │   │   ├── 📄 User.java
│       │   │   │   └─ @Entity, @Table(name = "users")
│       │   │   │   └─ Fields: id, email, password, name, userType
│       │   │   │   └─ Extra: organizationName, registrationNumber (for NGO)
│       │   │   │
│       │   │   ├── 📄 FoodDonation.java
│       │   │   │   └─ @Entity, @Table(name = "food_donations")
│       │   │   │   └─ Fields: id, donor, foodType, quantity, status
│       │   │   │   └─ Statuses: AVAILABLE, CLAIMED, COMPLETED
│       │   │   │
│       │   │   └── 📄 FoodRequest.java
│       │   │       └─ @Entity, @Table(name = "food_requests")
│       │   │       └─ Fields: id, user, foodType, quantity, status
│       │   │       └─ Statuses: PENDING, APPROVED, REJECTED, COMPLETED
│       │   │
│       │   ├── 📁 repository/            ← Database Repositories
│       │   │   ├── 📄 UserRepository.java
│       │   │   │   └─ extends JpaRepository<User, Long>
│       │   │   │   └─ Methods: findByEmail(), findById()
│       │   │   │
│       │   │   ├── 📄 FoodDonationRepository.java
│       │   │   │   └─ extends JpaRepository<FoodDonation, Long>
│       │   │   │   └─ Methods: findByStatus(), findByDonorId()
│       │   │   │
│       │   │   └── 📄 FoodRequestRepository.java
│       │   │       └─ extends JpaRepository<FoodRequest, Long>
│       │   │       └─ Methods: findByUserId(), findByStatus()
│       │   │
│       │   └── 📁 controller/            ← REST API Endpoints
│       │       ├── 📄 AuthController.java
│       │       │   ├─ @RestController @RequestMapping("/api/auth")
│       │       │   ├─ POST /auth/register   → Create new user
│       │       │   ├─ POST /auth/login      → Login user
│       │       │   └─ GET  /auth/user/{id}  → Get user details
│       │       │
│       │       ├── 📄 FoodDonationController.java
│       │       │   ├─ @RestController @RequestMapping("/api/donations")
│       │       │   ├─ GET  /donations/available      → List available
│       │       │   ├─ POST /donations                → Create donation
│       │       │   ├─ GET  /donations/donor/{id}     → Donor's donations
│       │       │   └─ PUT  /donations/{id}/claim     → Claim donation
│       │       │
│       │       └── 📄 FoodRequestController.java
│       │           ├─ @RestController @RequestMapping("/api/requests")
│       │           ├─ POST /requests                 → Create request
│       │           ├─ GET  /requests/user/{id}       → User's requests
│       │           ├─ PUT  /requests/{id}/approve    → Approve request
│       │           ├─ PUT  /requests/{id}/reject     → Reject request
│       │           └─ GET  /requests/status/{status} → By status
│       │
│       └── resources/
│           └── 📄 application.properties
│               ├─ server.port=8080
│               ├─ Database: jdbc:mysql://localhost:3306/wefeed
│               ├─ Username: root
│               └─ Password: root123
│
│
└── 📁 frontend/                          ← JavaFX Desktop App
    │
    ├── 📄 pom.xml                        ← Maven configuration
    │                                      (JavaFX 21, Gson, HTTP Client)
    │
    └── src/main/java/com/wefeed/
        │
        ├── 📁 ui/                        ← UI Screens
        │   │
        │   ├── 📄 WeFeedApp.java
        │   │   └─ extends Application
        │   │   └─ start(Stage) → Shows LoginScreen
        │   │   └─ Main entry point
        │   │
        │   ├── 📄 LoginScreen.java
        │   │   ├─ Email & password input fields
        │   │   ├─ Login button
        │   │   ├─ "Create Account" button
        │   │   ├─ Calls ApiClient.post("/auth/login")
        │   │   └─ Routes to appropriate dashboard
        │   │
        │   ├── 📄 RegisterScreen.java      ← WITH AUTO-LOGIN! ✨
        │   │   ├─ Supports 3 user types (DONOR, NGO, END_USER)
        │   │   ├─ Conditional NGO fields
        │   │   ├─ Calls ApiClient.post("/auth/register")
        │   │   ├─ AUTO-CALLS login endpoint on success
        │   │   ├─ Automatically navigates to dashboard
        │   │   └─ No manual login needed!
        │   │
        │   ├── 📄 DonorDashboard.java
        │   │   ├─ Green header (color: #27ae60)
        │   │   ├─ CREATE SECTION:
        │   │   │  └─ Form to create food donations
        │   │   │  └─ Fields: foodType, description, quantity, unit, location
        │   │   │  └─ Calls ApiClient.post("/donations")
        │   │   │
        │   │   └─ MY DONATIONS SECTION:
        │   │      └─ TextArea showing all donations
        │   │      └─ Calls ApiClient.get("/donations/donor/{id}")
        │   │      └─ Refresh button to update
        │   │
        │   ├── 📄 NGODashboard.java
        │   │   ├─ Purple header (color: #8e44ad)
        │   │   ├─ AVAILABLE DONATIONS SECTION:
        │   │   │  └─ TextArea showing all available donations
        │   │   │  └─ Calls ApiClient.get("/donations/available")
        │   │   │  └─ Refresh button to update
        │   │   │
        │   │   └─ PENDING REQUESTS SECTION:
        │   │      └─ TextArea showing pending food requests
        │   │      └─ Calls ApiClient.get("/requests/status/PENDING")
        │   │      └─ Refresh button to update
        │   │
        │   └── 📄 EndUserDashboard.java
        │       ├─ Orange header (color: #e67e22)
        │       ├─ REQUEST FOOD SECTION:
        │       │  └─ Form to request food
        │       │  └─ Fields: foodType, description, quantity, deliveryAddress
        │       │  └─ Calls ApiClient.post("/requests")
        │       │
        │       └─ MY REQUESTS SECTION:
        │          └─ TextArea showing all requests
        │          └─ Calls ApiClient.get("/requests/user/{id}")
        │          └─ Refresh button to update
        │
        └── 📁 utils/                     ← Utilities
            └── 📄 ApiClient.java
                ├─ Static class for HTTP calls
                ├─ BASE_URL = "http://localhost:8080/api"
                ├─ get(endpoint) → HttpGet request
                ├─ post(endpoint, body) → HttpPost request
                ├─ put(endpoint, body) → HttpPut request
                ├─ Uses Gson for JSON serialization
                ├─ Uses HttpClient5 for HTTP
                └─ Error handling with try-catch


═══════════════════════════════════════════════════════════════

## Data Flow Example: DONOR Registration → Create Donation

Frontend (JavaFX)
    ↓
RegisterScreen.java → Fill form → Click "Register"
    ↓
ApiClient.post("/auth/register", userData)
    ↓
Backend REST API
    ↓
AuthController.register()
    ↓
UserRepository.save(user)
    ↓
MySQL: INSERT INTO users (email, name, password, userType) ...
    ↓
Response: {id, name, email, userType}
    ↓
AUTO-LOGIN: ApiClient.post("/auth/login", credentials)
    ↓
Backend returns: {id, name, userType}
    ↓
Frontend: Navigate to DonorDashboard(userId, userName)
    ↓
DonorDashboard.show() → Display green dashboard
    ↓
User enters: Food Type, Quantity, Location
    ↓
User clicks: "Create Donation"
    ↓
ApiClient.post("/donations", donationData)
    ↓
Backend: FoodDonationController.createDonation()
    ↓
FoodDonationRepository.save(donation)
    ↓
MySQL: INSERT INTO food_donations (donor_id, foodType, status, ...)
    ↓
Response: {id, foodType, quantity, status: AVAILABLE}
    ↓
Frontend: Show "✓ Donation created successfully!"
    ↓
User clicks: "Refresh" in "My Donations"
    ↓
ApiClient.get("/donations/donor/" + userId)
    ↓
Backend returns JSON with all donations
    ↓
Frontend displays in TextArea


═══════════════════════════════════════════════════════════════

## Key Classes & Their Responsibilities

### Model (Database)
├─ User.java
│  └─ Represents a user (Donor, NGO, or End User)
├─ FoodDonation.java
│  └─ Represents food available for donation
└─ FoodRequest.java
   └─ Represents a request for food

### Repository (Data Access)
├─ UserRepository
│  └─ Query users by email, id
├─ FoodDonationRepository
│  └─ Query donations by status, donor
└─ FoodRequestRepository
   └─ Query requests by user, status

### Controller (API Endpoints)
├─ AuthController
│  └─ Handle registration & login
├─ FoodDonationController
│  └─ Handle donation operations
└─ FoodRequestController
   └─ Handle food request operations

### UI (Frontend)
├─ WeFeedApp
│  └─ Main application class
├─ LoginScreen
│  └─ Login interface
├─ RegisterScreen
│  └─ Registration with auto-login ✨
├─ DonorDashboard
│  └─ Dashboard for donors
├─ NGODashboard
│  └─ Dashboard for NGOs
└─ EndUserDashboard
   └─ Dashboard for end users

### Utils
└─ ApiClient
   └─ HTTP communication with backend


═══════════════════════════════════════════════════════════════

## Configuration Files

### backend/pom.xml
- Spring Boot Starter Web
- Spring Boot Data JPA
- MySQL Connector
- Lombok (optional)

### backend/application.properties
- Database connection: localhost:3306/wefeed
- Hibernate auto schema update
- Server port: 8080

### frontend/pom.xml
- JavaFX 21 Controls, FXML, Graphics
- Gson 2.10.1
- Apache HttpClient 5

═══════════════════════════════════════════════════════════════

## File Statistics

Backend Files:        11 Java files
Frontend Files:       8 Java files
Configuration Files:  2 files (pom.xml + properties)
Documentation Files:  4 files (README, QUICKSTART, CHECKLIST, PROJECT_SUMMARY)
Setup Scripts:        1 file (setup.bat)

Total Lines of Code:  2000+
Total Files:          26+

═══════════════════════════════════════════════════════════════
