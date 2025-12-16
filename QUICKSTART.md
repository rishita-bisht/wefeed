# ⚡ QUICK START GUIDE

## 🎯 30-Minute Quick Start

### Prerequisites Check (2 minutes)
```bash
java -version              # Should show version 17+
mvn -version              # Should show version 3.8+
mysql -u root -p          # Should connect with password: root123
```

### MySQL Setup (3 minutes)
```bash
mysql -u root -p
# Enter password: root123

CREATE DATABASE wefeed;
EXIT;
```

### Terminal 1: Start Backend (5 minutes)
```bash
cd wefeed-project/backend
mvn clean install
mvn spring-boot:run
```
Wait for: `Tomcat started on port(s): 8080`

### Terminal 2: Start Frontend (5 minutes)
```bash
cd wefeed-project/frontend
mvn javafx:run
```
Wait for JavaFX window to open.

---

## 🚀 Test in 2 Minutes

### 1. Register as Donor (1 minute)
- Click "Create Account"
- Select: DONOR
- Name: `John` | Email: `j@test.com` | Password: `pass`
- Click "Register & Login"
- ✨ **Auto-login works!** Straight to Donor Dashboard!

### 2. Create Donation (1 minute)
- Food Type: `Rice`
- Quantity: `20` kg
- Location: `Main St`
- Click "Create Donation"
- ✓ Success!

### 3. Register as NGO (2 minutes)
- Click "Create Account"
- Select: NGO
- Name: `Hope NGO` | Email: `ngo@test.com` | Password: `pass`
- Organization: `Hope Foundation` | Reg#: `NGO001`
- Click "Register & Login"
- ✨ **Auto-login works!** Straight to NGO Dashboard!

### 4. View Donations (1 minute)
- Click "Refresh" in "Available Food Donations"
- See your rice donation there!

---

## 📱 Three User Dashboards

| User Type | Login Email | Dashboard Color | Features |
|-----------|-------------|-----------------|----------|
| DONOR | donor@test.com | Green | Create donations, view history |
| NGO | ngo@test.com | Purple | See donations, claim food |
| END_USER | user@test.com | Orange | Request food, track status |

---

## ⚠️ Common Issues

| Issue | Solution |
|-------|----------|
| Backend won't start | Check MySQL is running: `mysql -u root -p` |
| Frontend shows error | Make sure backend is on port 8080 first |
| Can't login | Backend might not be running |
| Database not created | Run: `CREATE DATABASE wefeed;` in MySQL |

---

## 🎉 That's it!

You now have a complete working food donation system with:
- ✅ Spring Boot REST API
- ✅ MySQL Database
- ✅ JavaFX Desktop App
- ✅ Auto-login after registration
- ✅ Three user types with different dashboards

Happy testing! 🚀
