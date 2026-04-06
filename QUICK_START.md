# Quick Start Guide - PG Finder

## System Status

✅ **Backend**: Running on `http://localhost:8081`
✅ **Frontend**: Running on `http://localhost:5501`
✅ **Database**: MySQL connected (pgfinder)
✅ **Sample Data**: 20 PGs auto-loaded

---

## 1. Access the Application

### Option A: Direct Access
- **Frontend URL**: http://localhost:5501
- **Backend API**: http://localhost:8081/api/pg/nearby?lat=12.97&lng=77.59&radius=5000

### Option B: Register & Login
1. Go to http://localhost:5501/register
2. Create account with:
   - Name, Email, Password
   - Select Role: STUDENT
3. Login at http://localhost:5501/login

---

## 2. Find Nearby PGs

### Frontend Flow
1. **Action**: Click "Find Nearby PGs" button
2. **Allow Location**: Grant browser location permission OR
3. **Use Default**: Coimbatore (11.0168, 76.9558) is default
4. **View Results**: Map shows all PGs with markers

### Expected Results
- **Map**: Centered on your location
- **Markers**: Shows all PGs within 5km radius
- **Popup**: Click any marker to see:
  - PG Name
  - Address  
  - Price (₹/month)
  - Phone number (clickable)
  - Email address (clickable)
  - Directions button (Google Maps)

---

## 3. Test the Backend API

### Using curl (Command Line)
```bash
curl "http://localhost:8081/api/pg/nearby?lat=12.97&lng=77.59&radius=5000"
```

### Response Format
```json
[
  {
    "id": 14,
    "name": "Gold Guest House",
    "address": "Vijayanagar, Bangalore (1.77 km away)",
    "latitude": 12.9761,
    "longitude": 77.5749,
    "phone": "9876543223",
    "email": "goldguest@example.com",
    "price": 8700.0
  }
]
```

### Different Locations
- **Bangalore**: lat=12.97, lng=77.59 (5 PGs within 5km)
- **Delhi**: lat=28.7041, lng=77.1025 (0 PGs - add data)
- **Hyderabad**: lat=17.3850, lng=78.4867 (0 PGs - add data)

---

## 4. API Parameters

### Endpoint
```
GET /api/pg/nearby?lat={latitude}&lng={longitude}&radius={radius}
```

### Parameters
- `lat` (required): User latitude
- `lng` (required): User longitude  
- `radius` (optional): Search radius in meters (default: 5000 = 5km)

### Examples
```
# 5km radius (default)
/api/pg/nearby?lat=12.97&lng=77.59&radius=5000

# 10km radius
/api/pg/nearby?lat=12.97&lng=77.59&radius=10000

# 2km radius
/api/pg/nearby?lat=12.97&lng=77.59&radius=2000
```

---

## 5. Sample PGs in Database

### Available PGs (Bangalore Area)
1. Nest Hostel - Koramangala
2. The Travelers Hostel
3. Home Sweet Home PG
4. Blue Paradise Guest House
5. Cozy Corner Hostel
6. Green Valley PG
7. Comfort Inn Hostel
8. Royal Heritage PG
9. Silver Spring Guest House
10. Sunshine Hostel
11. Peace Valley PG
12. Harmony Hostel
13. Campus Hub Hostel
14. Gold Guest House ⭐
15. Sweet Dreams PG
16. Urban Stay Hostel ⭐
17. Mountain View PG
18. Ocean Breeze Hostel
19. Star Comfort Guest House
20. Paradise Inn PG

**Price Range**: ₹7200 - ₹9500 per month

---

## 6. Contact Details Format

### Sample PG Data
```
Name: Gold Guest House
Address: Vijayanagar, Bangalore (1.77 km away)
Price: ₹8700/month
Phone: 9876543223 (Clickable: tel:9876543223)
Email: goldguest@example.com (Clickable: mailto:goldguest@example.com)
```

---

## 7. Troubleshooting

### Frontend not loading?
```bash
# Check if frontend is running
curl http://localhost:5501

# Restart frontend
cd "d:\PG Finder\pg-finder-plus-main\pg-finder-plus-main"
npm run dev
```

### Backend not responding?
```bash
# Check if backend is running
curl http://localhost:8081/api/pg/nearby?lat=12.97&lng=77.59&radius=5000

# Restart backend
cd "d:\PG Finder"
java -jar target/pgfinder-1.0.0.jar
```

### No PGs showing?
1. Check coordinates (map center)
2. Increase radius parameter (e.g., 10000)
3. Verify backend returned data: Use API test above
4. Check browser console for errors (F12)

### Database issues?
1. Verify MySQL is running
2. Check credentials in `application.properties`
3. Ensure `pgfinder` database exists
4. Spring Boot will auto-create tables on startup

---

## 8. Adding More PG Data

### Method 1: SQL Insert
```sql
INSERT INTO pg_property (name, address, latitude, longitude, phone, email, price, contact_number, owner_id)
VALUES ('New PG', 'Address', 28.7041, 77.1025, '9876543230', 'email@example.com', 8000, '9876543230', 8);
```

### Method 2: UI Registration (Future)
- Implement owner panel to add PG listings
- Would require ROLE_OWNER authentication

---

## 9. Map Features

### Marker Functionality
- **Click Marker**: Shows popup with PG details
- **Zoom**: Use mouse wheel or +/- buttons
- **Pan**: Click and drag map
- **Directions**: Click "Get Directions" in popup

### View Details
- Location name
- Distance from user
- Contact information
- Price per month
- Navigate to venue

---

## 10. Logs & Debugging

### Backend Console Messages
```
[DataLoader] Created sample owner user
[DataLoader] Loaded 20 sample PGs
[NearbyServiceImpl] Found 5 PGs within 5km
```

### Frontend Console (F12)
```
[API] Fetching nearby PGs from backend
[API] Transformed 5 PGs
[Dashboard] Stored 5 PGs in localStorage
```

---

## Architecture Summary

```
┌─────────────┐
│  Browser    │
│  localhost  │
│   :5501     │◄─────┐
└──────┬──────┘      │
       │             │ Static Files
   React/Vite        │
   & Leaflet         │
       │             │
       ▼             │
┌─────────────────────┴──┐
│  Frontend Server       │
│   (npm run dev)        │
└──────┬────────────────┘
       │ HTTP/REST
       ▼
┌──────────────────────────┐
│  Spring Boot Backend     │
│   localhost:8081         │
│                          │
│  ├─ Controllers          │
│  ├─ Services             │
│  └─ Repositories         │
└──────┬───────────────────┘
       │ JDBC
       ▼
┌──────────────────────────┐
│  MySQL Database          │
│     (pgfinder)           │
│                          │
│  ├─ users                │
│  ├─ pg_property          │
│  └─ tables               │
└──────────────────────────┘
```

---

**For Support**: Check `IMPLEMENTATION_SUMMARY.md` for detailed changes.
