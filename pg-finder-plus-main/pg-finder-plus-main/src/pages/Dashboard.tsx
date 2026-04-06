import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { fetchNearbyPGs } from "@/lib/api";
import PGCard from "@/components/PGCard";
import PGMap from "@/components/PGMap";
import { Button } from "@/components/ui/button";
import { Home, LogOut, MapPin, Search, Loader2, Info } from "lucide-react";

interface PG {
  id: number;
  name: string;
  location: string;
  latitude: number;
  longitude: number;
  distance: number;
  type: string;
  address?: string;
}

function haversineDistance(lat1: number, lng1: number, lat2: number, lng2: number) {
  const R = 6371;
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLng = ((lng2 - lng1) * Math.PI) / 180;
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos((lat1 * Math.PI) / 180) * Math.cos((lat2 * Math.PI) / 180) * Math.sin(dLng / 2) ** 2;
  return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

const DEFAULT_LAT = 12.9352;
const DEFAULT_LNG = 77.6245;

const Dashboard = () => {
  const [pgs, setPgs] = useState<PG[]>([]);
  const [userLat, setUserLat] = useState<number | null>(null);
  const [userLng, setUserLng] = useState<number | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [locationNote, setLocationNote] = useState("");
  const [searched, setSearched] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    if (!localStorage.getItem("token")) {
      navigate("/login");
    }
  }, [navigate]);

  const loadPGs = async (lat: number, lng: number) => {
    setUserLat(lat);
    setUserLng(lng);
    // Store user location for navigation
    localStorage.setItem('userLocation', JSON.stringify({ lat, lng }));
    try {
      const data = await fetchNearbyPGs(lat, lng);
      const withDistance = (Array.isArray(data) ? data : []).map((pg: any) => ({
        ...pg,
        distance: pg.distance ?? haversineDistance(lat, lng, pg.latitude, pg.longitude),
        location: pg.location || pg.address || `${pg.latitude.toFixed(4)}, ${pg.longitude.toFixed(4)}`,
        type: pg.type || "Accommodation",
      }));
      withDistance.sort((a: PG, b: PG) => a.distance - b.distance);
      setPgs(withDistance);

      // Store PGs in localStorage for access from detail page
      localStorage.setItem("fetchedPGs", JSON.stringify(withDistance));
      console.log("[Dashboard] Stored", withDistance.length, "PGs in localStorage");

      if (withDistance.length === 0) setError("No nearby PGs found within 5km. Try a different location or check your internet connection.");
    } catch (err: any) {
      console.error("[Dashboard] Error loading PGs:", err);
      setError(err.message || "Failed to fetch nearby PGs. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = () => {
    setError("");
    setLocationNote("");
    setLoading(true);
    setSearched(true);

    console.log("[Dashboard] Starting location search...");
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        console.log("[Dashboard] User location obtained:", { lat: pos.coords.latitude, lng: pos.coords.longitude });
        loadPGs(pos.coords.latitude, pos.coords.longitude);
      },
      (error) => {
        console.warn("[Dashboard] Geolocation error:", error.message);
        setLocationNote("Location access denied — showing PGs near Bangalore (default).");
        loadPGs(DEFAULT_LAT, DEFAULT_LNG);
      }
    );
  };

  const handleLogout = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };

  return (
    <div className="min-h-screen bg-background">
      <header className="bg-card border-b border-border sticky top-0 z-50">
        <div className="container mx-auto flex items-center justify-between py-4 px-4">
          <div className="flex items-center gap-2">
            <Home className="w-7 h-7 text-primary" />
            <h1 className="text-xl font-bold text-foreground">PG Finder</h1>
          </div>
          <Button variant="outline" size="sm" onClick={handleLogout}>
            <LogOut className="w-4 h-4 mr-1.5" />
            Logout
          </Button>
        </div>
      </header>

      <main className="container mx-auto px-4 py-8">
        <div className="text-center mb-8">
          <h2 className="text-3xl font-bold text-foreground mb-2">Find Nearby PGs</h2>
          <p className="text-muted-foreground mb-6">
            Discover paying guest accommodations near your current location
          </p>
          <Button size="lg" onClick={handleSearch} disabled={loading}>
            {loading ? (
              <>
                <Loader2 className="w-5 h-5 mr-2 animate-spin" />
                Searching...
              </>
            ) : (
              <>
                <Search className="w-5 h-5 mr-2" />
                Search Nearby PGs
              </>
            )}
          </Button>
        </div>

        {locationNote && (
          <div className="bg-accent/10 text-accent-foreground text-center p-3 rounded-xl mb-6 max-w-lg mx-auto flex items-center justify-center gap-2 text-sm">
            <Info className="w-4 h-4 text-accent shrink-0" />
            {locationNote}
          </div>
        )}

        {error && (
          <div className="bg-destructive/10 text-destructive text-center p-4 rounded-xl mb-6 max-w-lg mx-auto">
            {error}
          </div>
        )}

        {userLat !== null && userLng !== null && searched && (
          <div className="mb-8">
            <div className="flex items-center gap-2 mb-3">
              <MapPin className="w-5 h-5 text-primary" />
              <h3 className="text-lg font-semibold text-foreground">Map View</h3>
            </div>
            <PGMap pgs={pgs} userLat={userLat} userLng={userLng} />
          </div>
        )}

        {pgs.length > 0 && (
          <div>
            <h3 className="text-lg font-semibold text-foreground mb-4">
              {pgs.length} PG{pgs.length > 1 ? "s" : ""} found nearby
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
              {pgs.map((pg) => (
                <PGCard
                  key={pg.id}
                  id={pg.id}
                  name={pg.name}
                  location={pg.location}
                  latitude={pg.latitude}
                  longitude={pg.longitude}
                  distance={pg.distance}
                  type={pg.type}
                  userLat={userLat}
                  userLng={userLng}
                />
              ))}
            </div>
          </div>
        )}

        {searched && !loading && pgs.length === 0 && !error && (
          <p className="text-center text-muted-foreground mt-8">No PGs found. Try a different location.</p>
        )}
      </main>
    </div>
  );
};

export default Dashboard;
