# 🎯 WeFeed - Food Donation Management System

## 📋 Project Overview

WeFeed is a complete food donation ecosystem connecting:
- **DONORS**: People who have extra food to donate
- **NGOs**: Organizations that collect and distribute food
- **END USERS**: People in need of food assistance

---

## 🏗️ Project Structure

```
wefeed-project/
├── backend/                          # Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/com/wefeed/
│       ├── WeFeedApplication.java    # Main Spring Boot app
│       ├── model/                    # Database entities
│       │   ├── User.java
│       │   ├── FoodDonation.java
│       │   └── FoodRequest.java
│       ├── repository/               # Database repositories
│       │   ├── UserRepository.java
│       │   ├── FoodDonationRepository.java
│       │   └── FoodRequestRepository.java
│       └── controller/               # REST API endpoints
│           ├── AuthController.java
│           ├── FoodDonationController.java
│           └── FoodRequestController.java
│
└── frontend/                         # JavaFX Desktop Application
    ├── pom.xml
    └── src/main/java/com/wefeed/
        ├── ui/                       # UI Screens
        │   ├── WeFeedApp.java        # Main JavaFX entry point
        │   ├── LoginScreen.java      # Login interface
        │   ├── RegisterScreen.java   # Registration (WITH AUTO-LOGIN ✨)
        │   ├── DonorDashboard.java
        │   ├── NGODashboard.java
        │   └── EndUserDashboard.java
        └── utils/
            └── ApiClient.java        # HTTP client for API calls
```

---

## ⚙️ Prerequisites

Before you start, make sure you have:

1. **Java 17+** - [Download](https://www.oracle.com/java/technologies/downloads/)
   ```bash
   java -version
   ```

2. **Maven 3.8+** - [Download](https://maven.apache.org/)
   ```bash
   mvn -version
   ```

3. **MySQL 8.0+** - [Download](https://dev.mysql.com/downloads/mysql/)
   ```bash
   mysql --version
   ```

4. **Git** (optional) - [Download](https://git-scm.com/)

---

## 🚀 Setup Instructions

### Step 1: Start MySQL Server

**Windows (Command Prompt as Admin):**
```cmd
mysql -u root -p
```
When prompted, enter password: `root123`

Once connected, create the database:
```sql
CREATE DATABASE IF NOT EXISTS wefeed;
SHOW DATABASES;
EXIT;
```

**OR if MySQL is running as a service**, it should be automatically available.

### Step 2: Build and Run Backend

Open a terminal in `backend` folder:

```bash
# Build the project
mvn clean install

# Run Spring Boot server
mvn spring-boot:run
```

You should see:
```
Started WeFeedApplication in X seconds
Tomcat started on port(s): 8080
```

✅ Backend is ready at `http://localhost:8080`

### Step 3: Build and Run Frontend

Open a **NEW terminal** in `frontend` folder:

```bash
# Build and run JavaFX application
mvn javafx:run
```

The WeFeed login window should open! 🎉

---

## 🧪 Testing the Complete System

### 🔹 TEST FLOW 1: DONOR Registration & Donation

1. **On Login Screen:**
   - Click "Create Account" button

2. **On Registration Screen:**
   - Select Account Type: **DONOR**
   - Fill in:
     - Full Name: `John Donor`
     - Email: `donor@test.com`
     - Password: `password123`
     - Phone: `9876543210`
   - Click "Register & Login"

3. **What Happens:**
   - ✨ Auto-login triggers automatically!
   - Taken straight to **Donor Dashboard** (no extra login needed!)
   - Beautiful green header says "Donor Dashboard - Welcome, John Donor!"

4. **Create a Donation:**
   - Food Type: `Rice`
   - Description: `20kg of basmati rice, fresh`
   - Quantity: `20`
   - Unit: `kg`
   - Location: `123 Main Street, City`
   - Click "Create Donation"
   - See: ✓ Donation created successfully!

5. **Verify Donation:**
   - Click "Refresh" in "My Donations" section
   - See JSON with your donation details

---

### 🔹 TEST FLOW 2: NGO Registration & Claiming Donations

1. **Back at Login Screen:**
   - Email: `donor@test.com`
   - Password: `password123`
   - Click "Logout" on dashboard to return to login
   - Click "Create Account" again

2. **On Registration Screen:**
   - Select Account Type: **NGO**
   - Fill in:
     - Full Name: `Hope NGO`
     - Email: `ngo@test.com`
     - Password: `password123`
     - Phone: `9876543211`
     - **Organization Name:** `Hope Food Foundation`
     - **Registration Number:** `NGO2024001`
   - Click "Register & Login"

3. **What Happens:**
   - ✨ Auto-login again! Straight to **NGO Dashboard**
   - Purple header says "NGO Dashboard - Hope NGO"

4. **See Available Donations:**
   - Click "Refresh" in "Available Food Donations" section
   - See the rice donation you created as donor

5. **Claim a Donation:**
   - Note the donation ID from the JSON
   - In terminal, test with curl (advanced):
   ```bash
   curl -X PUT http://localhost:8080/api/donations/1/claim \
     -H "Content-Type: application/json" \
     -d '{"ngoName":"Hope Food Foundation"}'
   ```
   - Or manually verify it appears in the list

---

### 🔹 TEST FLOW 3: END USER Registration & Food Request

1. **Go Back to Login Screen** (click Logout)
2. **Click "Create Account"**

3. **On Registration Screen:**
   - Select Account Type: **END_USER**
   - Fill in:
     - Full Name: `Priya Kumar`
     - Email: `enduser@test.com`
     - Password: `password123`
     - Phone: `9876543212`
   - Click "Register & Login"

4. **What Happens:**
   - ✨ Auto-login! Straight to **End User Dashboard**
   - Orange header says "End User Dashboard - Priya Kumar"

5. **Request Food:**
   - Food Type Needed: `Rice`
   - Description: `Need rice for family of 4`
   - Quantity: `5`
   - Delivery Address: `456 Elm Street, City, Apt 202`
   - Click "Submit Request"
   - See: ✓ Request submitted successfully!

6. **Check Your Request:**
   - Click "Refresh" in "My Requests"
   - See JSON with status: `PENDING`

---

### 🔹 TEST FLOW 4: NGO Approves Food Requests

1. **Switch back to NGO login:**
   - Click Logout
   - Email: `ngo@test.com`
   - Password: `password123`
   - Login

2. **On NGO Dashboard:**
   - Click "Refresh" in "Pending Food Requests"
   - See the end user's rice request

3. **Approve Request (Advanced):**
   - Use curl in terminal:
   ```bash
   curl -X PUT http://localhost:8080/api/requests/1/approve \
     -H "Content-Type: application/json" \
     -d '{"ngoName":"Hope Food Foundation"}'
   ```

4. **End User Checks Status:**
   - Logout, login as enduser@test.com
   - Click "Refresh" in "My Requests"
   - Status changed to: `APPROVED`! 🎉

---

## 🔑 API Endpoints Summary

### Authentication
```
POST /api/auth/register          → Register new user
POST /api/auth/login              → Login user
GET  /api/auth/user/{id}          → Get user details
```

### Donations
```
GET  /api/donations/available     → List available donations
GET  /api/donations/{id}          → Get donation details
POST /api/donations               → Create donation (Donor)
GET  /api/donations/donor/{id}    → Get donor's donations
PUT  /api/donations/{id}/claim    → Claim donation (NGO)
```

### Requests
```
GET  /api/requests/user/{id}      → Get user's requests
POST /api/requests                → Create food request
GET  /api/requests/{id}           → Get request details
PUT  /api/requests/{id}/approve   → Approve request (NGO)
PUT  /api/requests/{id}/reject    → Reject request (NGO)
GET  /api/requests/status/{status}→ Get requests by status
```

---

## 💡 Key Features Implemented

✅ **Auto-Login After Registration**
- Register → Automatically logged in → Straight to dashboard
- No extra login step needed!
- Modern UX like Instagram, Twitter, etc.

✅ **Three User Types with Different Dashboards**
- Donor Dashboard (green) - Create donations
- NGO Dashboard (purple) - View & claim donations
- End User Dashboard (orange) - Request food

✅ **Complete API Integration**
- All HTTP calls work (GET, POST, PUT)
- JSON parsing with Gson
- Error handling

✅ **Database with Hibernate**
- Automatic table creation
- Relationships between entities
- Timestamps for auditing

---

## 🐛 Troubleshooting

### Backend won't start
- Check MySQL is running: `mysql -u root -p`
- Check port 8080 isn't in use: `netstat -ano | findstr :8080`
- Check Java version: `java -version` (needs 17+)

### Frontend won't run
- Check backend is running first
- Check JavaFX dependencies installed: `mvn clean install`
- Check internet (first run downloads libraries)

### Login fails
- Make sure backend is running (`http://localhost:8080` should load)
- Check MySQL has `wefeed` database
- Check credentials are correct

### API errors
- Check MySQL credentials in `backend/src/main/resources/application.properties`
- Check firewall isn't blocking port 8080

---

## 📚 Code Highlights

### Auto-Login Magic (RegisterScreen.java)
```java
// After successful registration, auto-login:
String loginResponse = ApiClient.post("/auth/login", loginData);
JsonObject loginJson = gson.fromJson(loginResponse, JsonObject.class);

if (loginJson.has("id")) {
    // Navigate to appropriate dashboard based on user type
    if ("DONOR".equals(newUserType)) {
        DonorDashboard dashboard = new DonorDashboard(userId, userName);
        dashboard.show(stage);  // ✨ Automatic!
    }
}
```

### API Client (ApiClient.java)
```java
// Simple HTTP client with GET/POST/PUT methods
public static String get(String endpoint) {
    HttpGet request = new HttpGet(BASE_URL + endpoint);
    // ... executes and returns response
}

public static String post(String endpoint, Object body) {
    HttpPost request = new HttpPost(BASE_URL + endpoint);
    request.setEntity(new StringEntity(gson.toJson(body)));
    // ... executes and returns response
}
```

---

## 🎓 Learning Points

1. **Spring Boot Backend**
   - @Entity, @Repository, @Controller annotations
   - REST API design
   - Database relationships (JPA)

2. **JavaFX Frontend**
   - Event handlers (setOnAction)
   - Layout management (VBox, HBox)
   - Scene switching

3. **HTTP Communication**
   - POST with JSON body
   - GET with query parameters
   - PUT for updates

4. **Database Design**
   - User authentication
   - One-to-Many relationships
   - Status tracking

---

## 📞 Next Steps

After testing:
1. Add a database admin panel
2. Add search functionality for donations
3. Add user ratings/reviews
4. Add email notifications
5. Deploy to Azure or AWS
6. Add mobile app (Flutter/React Native)

---

## ✨ Happy Testing! 🚀

Start with TEST FLOW 1 and work through all 4 flows. Each one demonstrates a different part of the system!

Good luck, and let me know if you hit any issues! 💪
