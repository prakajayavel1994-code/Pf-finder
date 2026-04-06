# 🚀 Quick Start Testing Guide

## ⚡ Start the Services

### 1️⃣ Terminal 1: Start Backend (Spring Boot)
```bash
cd d:\PG Finder
mvn spring-boot:run
```
Expected output:
```
Started [App] in X.XXX seconds
Server is running on port 8081
```

### 2️⃣ Terminal 2: Start Frontend (React + Vite)
```bash
cd d:\PG Finder\pg-finder-plus-main\pg-finder-plus-main
npm install  # if not done yet
npm run dev
```
Expected output:
```
VITE v4.x.x  ready in XXX ms

➜  Local:   http://localhost:8080/
➜  press h to show help
```

### 3️⃣ Open Browser
- Open `http://localhost:8080` in Chrome/Firefox/Edge
- Open DevTools: **F12** → **Console** tab

---

## 📋 Test Scenarios

### ✅ Test 1: User Registration

**Steps:**
```
1. You see the login page → Click "Register" link
2. Fill the form:
   - Full Name: John Doe
   - Email: john@example.com
   - Password: Test@123
3. Click "Register" button
```

**Expected Results:**
- ✅ Console shows: `[API] Attempting registration for email: john@example.com`
- ✅ Console shows: `[API] Register response status: 200`
- ✅ Console shows: `[API] Registration successful`
- ✅ You're redirected to login page
- ✅ No error message shown

**If it fails:**
- ❌ Error message appears: Check console for `[API]` error logs
- ❌ "Registration failed" message: Backend rejected the request
  - Check backend logs for validation errors

---

### ✅ Test 2: User Login

**Steps:**
```
1. You're on the login page
2. Fill the form with the account you just created:
   - Email: john@example.com
   - Password: Test@123
3. Click "Sign In" button
```

**Expected Results:**
- ✅ Console shows: `[API] Attempting login with email: john@example.com`
- ✅ Console shows: `[API] Login response status: 200`
- ✅ Console shows: `[API] Login successful, token received`
- ✅ Console shows: `[AUTH] Login successful, token stored, redirecting to dashboard`
- ✅ Redirected to dashboard page
- ✅ Token appears in localStorage:
  - Open DevTools → **Application** → **Local Storage** → http://localhost:8080
  - You should see `token` key with a long JWT string value

**If it fails:**
- ❌ "Invalid email or password" message: 
  - Verify email/password are correct
  - Check backend logs for authentication errors
- ❌ "No token received from server":
  - Backend response doesn't include `{"token": "..."}` field
  - Check backend API response format

---

### ✅ Test 3: Search Nearby PGs

**Steps:**
```
1. You're now on the Dashboard
2. Click orange "Search Nearby PGs" button
3. Allow browser location access when prompted
   (or click "Block" to test default location fallback)
```

**Expected Results:**
- ✅ Console shows: `[Dashboard] Starting location search...`
- ✅ Button shows "Searching..." with spinner
- ✅ Console shows: `[Dashboard] User location obtained: {lat: X.XXXX, lng: X.XXXX}`
- ✅ Console shows: `[API] Fetching nearby PGs for coordinates: {lat: X.XXXX, lng: X.XXXX}`
- ✅ Console shows: `[API] Request URL: http://localhost:8081/api/pg/nearby?lat=...&lng=...`
- ✅ Console shows: `[API] Nearby PGs response status: 200`
- ✅ Console shows: `[Dashboard] Stored X PGs in localStorage`
- ✅ PGs appear in a grid below
- ✅ Map appears with markers for each PG

**Test Geolocation Fallback:**
```
1. Repeat Test 3 but in step 3, click "Block" for location
2. Should show message: "Location access denied — showing PGs near Coimbatore (default)"
3. Still displays PGs and map for Coimbatore
```

**If it fails:**
- ❌ "Loading..." shows forever:
  - Check backend is running on port 8081
  - Check console for network errors
- ❌ "Failed to fetch nearby PGs":
  - Check console for exact error message
  - If 401 error: Token is not being sent with the request
  - If 404 error: Backend endpoint `/api/pg/nearby` doesn't exist
- ❌ Map doesn't appear:
  - Check OpenStreetMap CDN is accessible
  - Browser network errors in console
- ❌ No PGs displayed but no error:
  - Backend returned empty array `[]`
  - Check backend logic for returning PGs

---

### ✅ Test 4: View PG Details

**Steps:**
```
1. After Search (Test 3), you should see PG cards
2. Click on any PG card
```

**Expected Results:**
- ✅ Console shows: `[PGDetail] Found PG: [PG Name]`
- ✅ Navigated to detail page: `/pg/{id}`
- ✅ All PG information is displayed:
  - Name, Location, Price, Status (Available/Full)
  - Price card with monthly rent
  - Rooms available and total
  - Description
  - Amenities list with icons
  - Contact info (Owner, Phone, Email)
- ✅ Contact links work:
  - Click phone number: opens phone dialer
  - Click email: opens email client
- ✅ "Back to Search" button returns to dashboard

**If it fails:**
- ❌ "PG not found" message:
  - Go back to dashboard
  - Perform search again (Test 3)
  - Check console for `[PGDetail]` logs
- ❌ localStorage shows empty "fetchedPGs":
  - Search wasn't performed properly
  - Go back and click "Search Nearby PGs" first

---

### ✅ Test 5: Logout

**Steps:**
```
1. You're on the Dashboard
2. Click "Logout" button (top right)
```

**Expected Results:**
- ✅ Token removed from localStorage
  - Check: DevTools → **Application** → **Local Storage** → no `token` key
- ✅ Redirected to login page
- ✅ All previous searches cleared

---

## 🔍 How to Read Console Logs

### Login Logs
```javascript
[API] Attempting login with email: john@example.com
[API] Login response status: 200
[API] Login successful, token received
[AUTH] Login successful, token stored, redirecting to dashboard
```

### Search Logs
```javascript
[Dashboard] Starting location search...
[Dashboard] User location obtained: {lat: 11.0168, lng: 76.9558}
[API] Fetching nearby PGs for coordinates: {lat: 11.0168, lng: 76.9558}
[API] Request URL: http://localhost:8081/api/pg/nearby?lat=11.0168&lng=76.9558
[API] Nearby PGs response status: 200
[API] Fetched 6 PGs
[Dashboard] Stored 6 PGs in localStorage
```

### PG Detail Logs
```javascript
[PGDetail] Found PG: Sunrise PG for Men
```

---

## 🐛 Troubleshooting

| Problem | Solution |
|---------|----------|
| Backend not starting | Check if port 8081 is available. Try: `lsof -i :8081` |
| "Failed to fetch nearby PGs" | Check backend is running on http://localhost:8081 |
| 401 Unauthorized error | Token not being sent. Check localStorage has token. |
| CORS error | Backend needs to allow http://localhost:8080. Check backend CORS config. |
| Map not showing | Check internet connection for OpenStreetMap CDN. Check browser console. |
| "PG not found" on detail page | Search first (Test 3), then click on card (Test 4) |
| Frontend can't connect to backend | Both need to be running: Backend on 8081, Frontend on 8080 |

---

## 📡 Network Requests (F12 → Network tab)

### After Login, you should see:
```
POST /api/auth/login → Status 200
Response: {
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### After Search, you should see:
```
GET /api/pg/nearby?lat=11.0168&lng=76.9558 → Status 200
Headers: 
  Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...

Response: [
  {
    "id": 1,
    "name": "Sunrise PG for Men",
    "location": "Gandhipuram, Coimbatore",
    "latitude": 11.0185,
    "longitude": 76.9725,
    "price": 6500,
    ...
  },
  ...
]
```

---

## ✅ Success Checklist

After all tests:
- [x] Can register new account
- [x] Can login with registered account
- [x] Token appears in localStorage after login
- [x] Can search nearby PGs
- [x] PGs display in grid format
- [x] Map appears with markers
- [x] Can click on PG to see details
- [x] PG details page shows all information
- [x] Contact info (phone/email) is clickable
- [x] Geolocation fallback works (Coimbatore default)
- [x] Can logout and token is removed
- [x] All console logs are displayed correctly
- [x] No CORS errors in console
- [x] No network errors in Network tab

---

## 💡 Helpful DevTools Tips

### View localStorage
```
F12 → Application → Local Storage → http://localhost:8080
Look for: token, fetchedPGs
```

### View Network Requests
```
F12 → Network → [Perform actions like login, search]
Set filter to: Fetch/XHR
Click on request to see headers and response
```

### View Console Logs
```
F12 → Console
Filter by: [API], [AUTH], [Dashboard], [PGDetail]
```

### Check Token Format
```javascript
// In console, paste this:
const token = localStorage.getItem('token');
console.log('Token:', token);
// Should print a JWT: eyJhbGciOiJIUzI1NiIs...
```

---

**Happy Testing! 🎉**

If you encounter any issues, check:
1. Backend logs: `mvn spring-boot:run` terminal
2. Frontend logs: Browser DevTools Console
3. Network tab: Check request/response headers and body
4. All 3 services running: Backend (8081), Frontend (8080), Database (if needed)
