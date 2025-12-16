# 🔧 WeFeed Debugging & Troubleshooting Guide

## Common Issues & Solutions

---

## Issue 1: Backend Won't Start

### Error: "Port 8080 already in use"

**Solution 1: Kill the process on port 8080**
```bash
# Windows - Find and kill process
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Or use a different port
# Edit: backend/src/main/resources/application.properties
# Change: server.port=8080 to server.port=8081
```

**Solution 2: Wait and try again**
```bash
# Sometimes Windows needs time to release the port
# Wait 30 seconds and try: mvn spring-boot:run
```

---

## Issue 2: MySQL Connection Failed

### Error: "Communications link failure" or "Access denied"

**Check MySQL is running:**
```bash
# Test MySQL connection
mysql -u root -p root123 -e "SELECT 1;"

# Should see:
# +---+
# | 1 |
# +---+
# | 1 |
# +---+
```

**If MySQL not running:**

Windows:
```bash
# Start MySQL service
net start MySQL80    # or MySQL57, MySQL56 depending on version

# Or start from Program Files
C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqld
```

**If credentials wrong:**
```bash
# Reset MySQL root password
# Windows - Use MySQL Installer and reset password

# Or verify credentials in backend
# File: backend/src/main/resources/application.properties
# Check: spring.datasource.username=root
#        spring.datasource.password=root123
```

**Create database manually:**
```bash
mysql -u root -p root123
CREATE DATABASE IF NOT EXISTS wefeed;
SHOW DATABASES;
EXIT;
```

---

## Issue 3: Frontend Won't Connect to Backend

### Error: "Connection refused" or API calls fail

**Check backend is running:**
```bash
# In browser, try:
http://localhost:8080

# Should see: Whitelabel Error Page (that's OK - means server running)
```

**Check API endpoint:**
```bash
# Test in browser or curl:
curl http://localhost:8080/api/auth/login

# Should get JSON error (not connection refused)
```

**If not connecting:**
1. Ensure backend terminal says "Tomcat started on port(s): 8080"
2. Check Windows firewall (allow Java.exe)
3. Check no proxy/VPN blocking localhost
4. Try: `ping localhost` in terminal

---

## Issue 4: Login Fails with "User not found"

### Error: Login attempts fail

**Check database has user:**
```bash
mysql -u root -p root123
USE wefeed;
SELECT * FROM users;

# Should show your registered users
```

**Check user was actually created:**
1. Look at registration response in UI
2. Check backend logs for errors
3. Verify email address spelling

**Test with curl:**
```bash
# Register user
curl -X POST http://localhost:8080/api/auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"test@test.com\",\"password\":\"pass\",\"name\":\"Test\",\"userType\":\"DONOR\"}"

# Login
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"test@test.com\",\"password\":\"pass\"}"
```

---

## Issue 5: Auto-Login Not Working

### After registration, still need to login manually

**Check response status:**
1. Look at console output in UI
2. Check if it says "Login failed"
3. Look for error message below status label

**Verify API is working:**
```bash
# Test the full flow with curl
# 1. Register
curl -X POST http://localhost:8080/api/auth/register ...

# 2. Login (use same email/password)
curl -X POST http://localhost:8080/api/auth/login ...

# Both should succeed
```

**Check RegisterScreen.java:**
- Verify auto-login code is not commented out
- Check Thread.sleep() delay is reasonable
- Verify correct endpoint called

---

## Issue 6: Database Tables Not Created

### Error: "Table 'wefeed.users' doesn't exist"

**Fix: Hibernate auto-creation**
1. Check `application.properties` has:
   ```properties
   spring.jpa.hibernate.ddl-auto=update
   ```

2. Restart backend - tables will auto-create:
   ```bash
   mvn spring-boot:run
   ```

3. Or manually create tables:
```bash
mysql -u root -p root123
USE wefeed;

CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255),
  name VARCHAR(255),
  user_type VARCHAR(50),
  phone VARCHAR(20),
  address VARCHAR(255),
  organization_name VARCHAR(255),
  registration_number VARCHAR(100)
);

CREATE TABLE food_donations (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  donor_id BIGINT,
  food_type VARCHAR(100),
  description TEXT,
  quantity INT,
  unit VARCHAR(50),
  location VARCHAR(255),
  status VARCHAR(50),
  claimed_by VARCHAR(255),
  created_at DATETIME,
  claimed_at DATETIME,
  FOREIGN KEY (donor_id) REFERENCES users(id)
);

CREATE TABLE food_requests (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  food_type VARCHAR(100),
  description TEXT,
  quantity INT,
  delivery_address VARCHAR(255),
  status VARCHAR(50),
  created_at DATETIME,
  approved_at DATETIME,
  approved_by VARCHAR(255),
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## Issue 7: JavaFX Won't Launch

### Error: "Could not initialize graphics" or window won't open

**Check Java version:**
```bash
java -version
# Need Java 17+
```

**Check Maven plugins:**
```bash
# In terminal, check if javafx-maven-plugin is listed
mvn -version

# Reinstall dependencies
cd frontend
mvn clean install
```

**Try alternative start method:**
```bash
# Instead of: mvn javafx:run

# Try: mvn compile exec:java@run
# Or: mvn clean compile assembly:single (build JAR then run)
```

**Check dependencies:**
- Open `frontend/pom.xml`
- Verify javafx-controls, javafx-fxml present
- Check version is 21.0.1

---

## Issue 8: HTTP 404 Not Found

### Error: "404 Not Found" on API calls

**Check endpoint URL:**
```bash
# Wrong: /api/donations  
# Right: /api/donations/available

# Common mistakes:
/api/donation    ← Missing 's'
/api/Donations   ← Wrong capitalization
/api/donate      ← Wrong method name
```

**Check HTTP method:**
```bash
# Wrong: GET /api/donations (should be POST)
# Right: POST /api/donations

# Common mistakes:
GET instead of POST
PUT instead of POST
Missing endpoint parameter like {id}
```

**Test with correct curl:**
```bash
# Create donation (POST)
curl -X POST http://localhost:8080/api/donations ...

# Get specific donation (GET with ID)
curl -X GET http://localhost:8080/api/donations/1

# Claim donation (PUT with ID)
curl -X PUT http://localhost:8080/api/donations/1/claim ...
```

---

## Issue 9: JSON Parse Error

### Error: "com.google.gson.JsonSyntaxException"

**Check response format:**
- Backend should return valid JSON
- Frontend should parse correctly

**Test API response:**
```bash
curl http://localhost:8080/api/donations/available | format
```

**Check Gson usage:**
```java
// Wrong:
String json = "{invalid json}";
JsonObject obj = gson.fromJson(json, JsonObject.class);

// Right:
String json = "{\"key\": \"value\"}";
JsonObject obj = gson.fromJson(json, JsonObject.class);
```

**Check error response:**
- If error: `{"error": "message"}`
- Check for `error` field before accessing `id` field
- Use: `if (response.has("id"))` before accessing

---

## Issue 10: Donation Not Appearing

### Created donation but can't see it

**Check donation was saved:**
```bash
mysql -u root -p root123
USE wefeed;
SELECT * FROM food_donations;

# Should show your donation with status=AVAILABLE
```

**Check Refresh button:**
- Click "Refresh" in "My Donations" section
- Should call ApiClient.get("/donations/donor/" + userId)

**Check user ID:**
```bash
# Make sure you're logged in as the donor
# Check dashboard shows correct username
# Test with curl:
curl "http://localhost:8080/api/donations/donor/1"
```

**Check API response:**
```bash
# Test the endpoint:
curl "http://localhost:8080/api/donations/available"

# Should return JSON array with your donations
```

---

## Issue 11: NGO Can't Claim Donation

### Claim operation fails or donation not updated

**Check donation ID:**
- Get ID from available donations list
- Use correct ID in claim endpoint

**Test claim with curl:**
```bash
curl -X PUT "http://localhost:8080/api/donations/1/claim" ^
  -H "Content-Type: application/json" ^
  -d "{\"ngoName\":\"My NGO\"}"

# Response should show: "Donation claimed successfully"
```

**Check in database:**
```bash
mysql -u root -p root123
USE wefeed;
SELECT * FROM food_donations WHERE id=1;

# Check: status should be 'CLAIMED', claimed_by should have NGO name
```

**Check endpoint exists:**
- Verify `FoodDonationController.java` has `@PutMapping("/{id}/claim")`
- Check method name: `claimDonation()`

---

## Issue 12: Debugging Mode

### Enable detailed logging

**Backend:**
```properties
# In application.properties add:
logging.level.com.wefeed=DEBUG
logging.level.org.springframework.web=DEBUG
logging.level.org.hibernate.SQL=DEBUG
spring.jpa.properties.hibernate.format_sql=true
```

**Frontend:**
Add debug prints:
```java
// In ApiClient.java after getting response:
System.out.println("Response: " + response);

// In controllers/screens:
System.out.println("Event triggered");
System.out.println("Data sent: " + data);
```

---

## Debugging Checklist

When something doesn't work:

- [ ] Check backend is running: `http://localhost:8080`
- [ ] Check MySQL is running: `mysql -u root -p root123`
- [ ] Check database exists: `SHOW DATABASES;`
- [ ] Check tables exist: `USE wefeed; SHOW TABLES;`
- [ ] Check data in tables: `SELECT * FROM users;`
- [ ] Test API with curl
- [ ] Check logs in backend terminal
- [ ] Check error messages in UI
- [ ] Verify correct endpoints called
- [ ] Check HTTP method (GET/POST/PUT)
- [ ] Verify JSON format

---

## Backend Logs To Watch

When backend is running, look for:

✅ Good signs:
```
Started WeFeedApplication in X seconds
Tomcat started on port(s): 8080
Hibernate: create table if not exists ...
```

⚠️ Warning signs:
```
ERROR: Access denied for user 'root'
ERROR: Unknown database 'wefeed'
ERROR: Port 8080 is already in use
ERROR: Class not found
```

---

## Terminal Commands for Debugging

```bash
# Check if port is in use
netstat -ano | findstr :8080

# Check MySQL is running
netstat -ano | findstr :3306

# Test connectivity
ping localhost
curl http://localhost:8080

# View all processes
tasklist

# Kill a process
taskkill /PID 1234 /F

# Check Java version
java -version
javac -version

# Check Maven
mvn -version

# View running services
services.msc
```

---

## Still Stuck?

1. **Check all files exist:**
   ```bash
   ls -la wefeed-project/backend/src/main/java/com/wefeed/
   ls -la wefeed-project/frontend/src/main/java/com/wefeed/ui/
   ```

2. **Check Maven dependency:**
   ```bash
   mvn dependency:tree
   ```

3. **Full clean rebuild:**
   ```bash
   # Backend
   cd backend
   mvn clean
   mvn clean install
   mvn spring-boot:run
   
   # Frontend
   cd frontend
   mvn clean
   mvn clean install
   mvn javafx:run
   ```

4. **Check Java compiler:**
   ```bash
   javac -version
   java -version
   ```

5. **Reset database:**
   ```bash
   mysql -u root -p root123
   DROP DATABASE wefeed;
   CREATE DATABASE wefeed;
   EXIT;
   ```

---

## Getting Help

When reporting an issue:
1. **Include error message** (copy exact text)
2. **Include terminal output** (last 20 lines)
3. **Describe what you were doing** (step-by-step)
4. **List your versions** (Java, Maven, MySQL, OS)
5. **Include screenshots** (of error if possible)

---

## Success Signs

✅ Backend running:
```
Tomcat started on port(s): 8080
```

✅ Database connected:
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed
```

✅ Frontend launching:
```
JavaFX window appears
Login screen shows
```

✅ Auto-login working:
```
See success message
Dashboard appears automatically
```

---

Good luck! You've got this! 💪
