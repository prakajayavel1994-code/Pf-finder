import { useParams, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { ArrowLeft, MapPin } from "lucide-react";

interface PGDetail {
  id: number;
  name: string;
  location: string;
  latitude: number;
  longitude: number;
  distance: number;
  type: string;
}

const PGDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const [pg, setPg] = useState<PGDetail | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!localStorage.getItem("token")) {
      navigate("/login");
      return;
    }

    try {
      const storedPGs = localStorage.getItem("fetchedPGs");
      if (!storedPGs) {
        console.error("[PGDetail] No PGs found in localStorage. Please search first.");
        setLoading(false);
        return;
      }

      const pgs = JSON.parse(storedPGs) as PGDetail[];
      const found = pgs.find((item) => item.id === Number(id));

      if (found) {
        setPg(found);
      } else {
        console.error("[PGDetail] PG with ID not found in stored data");
      }
    } catch (error) {
      console.error("[PGDetail] Error retrieving PG:", error);
    } finally {
      setLoading(false);
    }
  }, [id, navigate]);

  if (loading) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="text-center">
          <p className="text-xl text-muted-foreground">Loading...</p>
        </div>
      </div>
    );
  }

  if (!pg) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="text-center">
          <p className="text-xl text-muted-foreground mb-4">PG not found</p>
          <p className="text-sm text-muted-foreground mb-6">Please search again on the dashboard.</p>
          <Button onClick={() => navigate("/dashboard")}>Back to Dashboard</Button>
        </div>
      </div>
    );
  }

  const userLocation = JSON.parse(localStorage.getItem('userLocation') || '{"lat":11.0168,"lng":76.9558}');
  const directionsUrl = `https://www.google.com/maps/dir/?api=1&origin=${userLocation.lat},${userLocation.lng}&destination=${pg.latitude},${pg.longitude}`;

  return (
    <div className="min-h-screen bg-background">
      <header className="bg-card border-b border-border sticky top-0 z-50">
        <div className="container mx-auto flex items-center gap-3 py-4 px-4">
          <Button variant="ghost" size="sm" onClick={() => navigate("/dashboard") }>
            <ArrowLeft className="w-4 h-4 mr-1" /> Back
          </Button>
          <h1 className="text-lg font-bold text-foreground truncate">{pg.name}</h1>
        </div>
      </header>

      <main className="container mx-auto px-4 py-8 max-w-3xl space-y-6">
        <div className="pg-card p-6 space-y-4">
          <div className="flex items-start justify-between gap-4">
            <div>
              <h2 className="text-2xl font-bold text-foreground">{pg.name}</h2>
              <p className="text-sm text-muted-foreground">{pg.type}</p>
            </div>
            <Badge variant="outline" className="text-sm py-1 px-3">
              {pg.type}
            </Badge>
          </div>

          <div className="grid gap-3 sm:grid-cols-2">
            <div className="rounded-lg border border-border p-4 bg-card">
              <p className="text-sm text-muted-foreground">Coordinates</p>
              <p className="font-medium text-foreground">{pg.latitude.toFixed(4)}, {pg.longitude.toFixed(4)}</p>
            </div>
            <div className="rounded-lg border border-border p-4 bg-card">
              <p className="text-sm text-muted-foreground">Distance</p>
              <p className="font-medium text-foreground">{pg.distance.toFixed(2)} km away</p>
            </div>
          </div>
        </div>

        <div className="pg-card p-6">
          <h3 className="text-lg font-semibold text-foreground mb-3">Directions</h3>
          <p className="text-sm text-muted-foreground mb-4">
            Open Google Maps to navigate from your current location to this PG.
          </p>
          <Button onClick={() => window.open(directionsUrl, '_blank')} className="w-full">
            Open in Google Maps
          </Button>
        </div>

        <div className="flex gap-3">
          <Button variant="outline" size="lg" onClick={() => navigate("/dashboard") }>
            Back to Search
          </Button>
        </div>
      </main>
    </div>
  );
};

export default PGDetailPage;
