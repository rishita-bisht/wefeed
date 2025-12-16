# ✅ WeFeed Testing Checklist

## Pre-Testing Setup

- [ ] Java 17+ installed
- [ ] Maven 3.8+ installed
- [ ] MySQL running with wefeed database
- [ ] Backend running on http://localhost:8080
- [ ] Frontend application opened

---

## TEST 1: Donor Flow ✅

### Registration
- [ ] Click "Create Account"
- [ ] Select "DONOR" user type
- [ ] Fill form:
  - [ ] Name: `John Donor`
  - [ ] Email: `donor1@test.com`
  - [ ] Password: `password123`
  - [ ] Phone: `9876543210`
- [ ] Click "Register & Login"

### Verify Auto-Login
- [ ] See success message: "Registration successful! Redirecting..."
- [ ] Automatically taken to **Donor Dashboard** (green header)
- [ ] No need to manually login again! ✨

### Create Donation
- [ ] Food Type: `Rice`
- [ ] Description: `20kg fresh basmati rice`
- [ ] Quantity: `20`
- [ ] Unit: `kg`
- [ ] Location: `123 Main Street`
- [ ] Click "Create Donation"
- [ ] See: ✓ Donation created successfully!

### View Donations
- [ ] Click "Refresh" in "My Donations" section
- [ ] See donation listed with all details
- [ ] Status should be: `AVAILABLE`

---

## TEST 2: NGO Flow ✅

### Registration
- [ ] Click "Create Account" 
- [ ] Select "NGO" user type
- [ ] Fill common fields:
  - [ ] Name: `Hope NGO`
  - [ ] Email: `ngo1@test.com`
  - [ ] Password: `password123`
  - [ ] Phone: `9876543211`
- [ ] Fill NGO-specific fields:
  - [ ] Organization Name: `Hope Food Foundation`
  - [ ] Registration Number: `NGO2024001`
- [ ] Click "Register & Login"

### Verify Auto-Login
- [ ] See success message
- [ ] Automatically taken to **NGO Dashboard** (purple header)
- [ ] Dashboard shows "NGO Dashboard - Hope NGO"

### View Available Donations
- [ ] Click "Refresh" in "Available Food Donations"
- [ ] See the rice donation created by donor (Status: AVAILABLE)
- [ ] Donation should show:
  - [ ] Food Type: Rice
  - [ ] Quantity: 20 kg
  - [ ] Location: 123 Main Street

### Claim Donation (Advanced)
- [ ] Open Command Prompt/PowerShell
- [ ] Run curl command:
  ```bash
  curl -X PUT http://localhost:8080/api/donations/1/claim ^
    -H "Content-Type: application/json" ^
    -d "{\"ngoName\":\"Hope Food Foundation\"}"
  ```
- [ ] Response should show: "Donation claimed successfully"
- [ ] In dashboard, refresh donations list to verify status changed

---

## TEST 3: End User Flow ✅

### Registration
- [ ] Click "Create Account"
- [ ] Select "END_USER" user type
- [ ] Fill form:
  - [ ] Name: `Priya Kumar`
  - [ ] Email: `user1@test.com`
  - [ ] Password: `password123`
  - [ ] Phone: `9876543212`
- [ ] Click "Register & Login"

### Verify Auto-Login
- [ ] See success message
- [ ] Automatically taken to **End User Dashboard** (orange header)
- [ ] Dashboard shows "End User Dashboard - Priya Kumar"

### Request Food
- [ ] Food Type: `Rice`
- [ ] Description: `Need rice for family of 4`
- [ ] Quantity: `5`
- [ ] Delivery Address: `456 Elm Street, Apartment 202`
- [ ] Click "Submit Request"
- [ ] See: ✓ Request submitted successfully!

### View Requests
- [ ] Click "Refresh" in "My Requests"
- [ ] See request listed with:
  - [ ] Status: `PENDING`
  - [ ] Food Type: Rice
  - [ ] Quantity: 5
  - [ ] Delivery Address: 456 Elm Street, Apartment 202

---

## TEST 4: NGO Approves Requests ✅

### Login as NGO
- [ ] Click "Logout" on End User dashboard
- [ ] Email: `ngo1@test.com`
- [ ] Password: `password123`
- [ ] Click "Login"
- [ ] Should see NGO Dashboard

### View Pending Requests
- [ ] Click "Refresh" in "Pending Food Requests"
- [ ] See the food request from Priya Kumar
- [ ] Request should show:
  - [ ] Food Type: Rice
  - [ ] Quantity: 5
  - [ ] Delivery Address: 456 Elm Street

### Approve Request
- [ ] Open Command Prompt/PowerShell
- [ ] Run curl command:
  ```bash
  curl -X PUT http://localhost:8080/api/requests/1/approve ^
    -H "Content-Type: application/json" ^
    -d "{\"ngoName\":\"Hope Food Foundation\"}"
  ```
- [ ] Response should show: "Request approved successfully"

### Verify as End User
- [ ] Click "Logout" on NGO dashboard
- [ ] Email: `user1@test.com`
- [ ] Password: `password123`
- [ ] Click "Login"
- [ ] Click "Refresh" in "My Requests"
- [ ] Request status should now be: `APPROVED` ✓

---

## 🎯 Final Verification

### Backend APIs (Optional Testing)
- [ ] Test registration: `POST http://localhost:8080/api/auth/register`
- [ ] Test login: `POST http://localhost:8080/api/auth/login`
- [ ] Get donations: `GET http://localhost:8080/api/donations/available`
- [ ] Get requests: `GET http://localhost:8080/api/requests/status/PENDING`

### Database Check (Optional)
```bash
mysql -u root -p root123
USE wefeed;
SHOW TABLES;
SELECT * FROM users;
SELECT * FROM food_donations;
SELECT * FROM food_requests;
```

---

## 📊 Test Results Summary

| Test | Status | Notes |
|------|--------|-------|
| Donor Registration | [ ] PASS / [ ] FAIL | |
| Auto-Login Feature | [ ] PASS / [ ] FAIL | |
| Create Donation | [ ] PASS / [ ] FAIL | |
| NGO Registration | [ ] PASS / [ ] FAIL | |
| View Donations | [ ] PASS / [ ] FAIL | |
| End User Registration | [ ] PASS / [ ] FAIL | |
| Request Food | [ ] PASS / [ ] FAIL | |
| NGO Approves Request | [ ] PASS / [ ] FAIL | |
| API Integration | [ ] PASS / [ ] FAIL | |
| Database Persistence | [ ] PASS / [ ] FAIL | |

---

## 🐛 Issues Found

Document any issues encountered during testing:

1. **Issue**: _________________
   - **Expected**: _________________
   - **Actual**: _________________
   - **Resolution**: _________________

2. **Issue**: _________________
   - **Expected**: _________________
   - **Actual**: _________________
   - **Resolution**: _________________

---

## ✅ All Tests Passed!

When all tests are passing, your WeFeed system is production-ready! 🎉
