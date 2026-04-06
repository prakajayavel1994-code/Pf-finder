const BASE_URL = "http://localhost:8081";

export interface LoginResponse {
  token: string;
  tokenType?: string;
  message?: string;
}

export interface RegisterResponse {
  token: string;
  tokenType?: string;
  message?: string;
}

export interface PGDetail {
  id: number;
  name: string;
  location: string;
  latitude: number;
  longitude: number;
  price: number;
  distance?: number;
  available?: boolean;
  availableRooms?: number;
  totalRooms?: number;
  type?: string;
  amenities?: string[];
  contact?: {
    name: string;
    phone: string;
    email: string;
  };
  description?: string;
  rating?: number;
  address?: string;
}

function getHeaders() {
  const token = localStorage.getItem("token");
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (token) headers["Authorization"] = "Bearer " + token;
  return headers;
}

/**
 * Login user with email and password
 * Calls backend: POST /api/auth/login
 */
export async function loginUser(email: string, password: string): Promise<LoginResponse> {
  console.log("[API] Attempting login with email:", email);
  
  try {
    const res = await fetch(`${BASE_URL}/api/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ email, password }),
    });

    console.log("[API] Login response status:", res.status);

    if (!res.ok) {
      const errorData = await res.json().catch(() => ({}));
      console.error("[API] Login error:", errorData);
      throw new Error(errorData.message || "Login failed");
    }

    const data: LoginResponse = await res.json();
    console.log("[API] Login successful, token received");
    return data;
  } catch (error) {
    console.error("[API] Login error:", error);
    throw error;
  }
}

/**
 * Register new user
 * Calls backend: POST /api/auth/register
 */
export async function registerUser(name: string, email: string, password: string, role: string = "STUDENT"): Promise<RegisterResponse> {
  console.log("[API] Attempting registration for email:", email);

  try {
    const res = await fetch(`${BASE_URL}/api/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ name, email, password, role }),
    });

    console.log("[API] Register response status:", res.status);

    if (!res.ok) {
      const errorData = await res.json().catch(() => ({}));
      console.error("[API] Registration error:", errorData);
      throw new Error(errorData.message || "Registration failed");
    }

    const data: RegisterResponse = await res.json();
    console.log("[API] Registration successful");
    return data;
  } catch (error) {
    console.error("[API] Registration error:", error);
    throw error;
  }
}

/**
 * Fetch nearby PGs from Spring Boot backend
 * Calls backend: GET /api/pg/nearby?lat={lat}&lng={lng}&radius=5000
 * Returns all PGs within the specified radius
 */
export async function fetchNearbyPGs(lat: number, lng: number, radius: number = 5000): Promise<PGDetail[]> {
  console.log("[API] Fetching nearby PGs from backend for coordinates:", { lat, lng, radius });

  try {
    const url = `${BASE_URL}/api/pg/nearby?lat=${lat}&lng=${lng}&radius=${radius}`;
    console.log("[API] Request URL:", url);

    const res = await fetch(url, {
      method: "GET",
      headers: getHeaders(),
    });

    console.log("[API] Nearby PGs response status:", res.status);

    if (!res.ok) {
      const errorData = await res.json().catch(() => ({}));
      console.error("[API] Nearby PGs error:", errorData);
      throw new Error(errorData.message || "Failed to fetch nearby PGs");
    }

    const rawData: any[] = await res.json();
    console.log("[API] Raw backend response:", rawData);

    // Transform backend response to match frontend interface
    const data: PGDetail[] = rawData.map((item: any) => {
      // Parse address to extract location and distance
      const address = item.address || "";
      const distanceMatch = address.match(/\((\d+\.\d+) km away\)/);
      const distance = distanceMatch ? parseFloat(distanceMatch[1]) : 0;
      const location = address.replace(/\s*\(\d+\.\d+ km away\)/, "").trim();

      return {
        id: item.id || 0,
        name: item.name || "Unknown PG",
        location: location || "Unknown location",
        latitude: item.latitude || 0,
        longitude: item.longitude || 0,
        price: item.price || 5000,
        distance: distance,
        available: true,
        availableRooms: 5,
        totalRooms: 10,
        type: "PG Accommodation",
        amenities: ["WiFi", "AC"],
        contact: {
          name: "Owner",
          phone: item.phone || item.contactNumber || "N/A",
          email: item.email || "owner@example.com"
        },
        description: `PG located at ${location}`,
        rating: 4.0,
        address
      };
    });

    console.log("[API] Transformed", data.length, "PGs");
    return data;
  } catch (error) {
    console.error("[API] Nearby PGs error:", error);
    throw error;
  }
}

/**
 * Fetch single PG details from backend
 * Note: This function currently uses mock data. Update to call backend endpoint if needed.
 */
export async function getPGById(id: number): Promise<PGDetail | null> {
  console.log("[API] Fetching PG details for ID:", id);

  try {
    // TODO: Replace with actual backend endpoint like:
    // const res = await fetch(`${BASE_URL}/api/pg/${id}`, { headers: getHeaders() });
    
    // For now, this will need to be called after fetchNearbyPGs
    // The PG data comes from the nearby results
    return null;
  } catch (error) {
    console.error("[API] Error fetching PG details:", error);
    throw error;
  }
}
