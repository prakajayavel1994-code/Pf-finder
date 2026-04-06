import { useNavigate } from "react-router-dom";
import { Navigation, MapPin } from "lucide-react";
import { Badge } from "@/components/ui/badge";

interface PGCardProps {
  id: number;
  name: string;
  location: string;
  latitude: number;
  longitude: number;
  distance: number;
  type: string;
  userLat?: number;
  userLng?: number;
}

const PGCard = ({ id, name, location, latitude, longitude, distance, type, userLat, userLng }: PGCardProps) => {
  const navigate = useNavigate();

  const handleNavigate = (e: React.MouseEvent<HTMLButtonElement>) => {
    e.stopPropagation();
    if (userLat !== undefined && userLng !== undefined) {
      const url = `https://www.google.com/maps/dir/?api=1&origin=${userLat},${userLng}&destination=${latitude},${longitude}`;
      window.open(url, "_blank");
    }
  };

  return (
    <div className="pg-card cursor-pointer" onClick={() => navigate(`/pg/${id}`)}>
      <div className="flex items-start justify-between mb-2">
        <h3 className="text-lg font-semibold text-foreground">{name}</h3>
        <Badge variant="outline" className="text-xs shrink-0">
          {type}
        </Badge>
      </div>

      <div className="flex items-center gap-1.5 text-muted-foreground text-sm mb-1.5">
        <MapPin className="w-4 h-4 text-primary shrink-0" />
        <span>{location}</span>
      </div>

      <div className="flex items-center justify-between">
        <div className="flex items-center gap-1.5 text-sm">
          <Navigation className="w-4 h-4 text-primary" />
          <span className="text-primary font-medium">{distance.toFixed(2)} km away</span>
        </div>

        <button
          type="button"
          onClick={handleNavigate}
          className="text-xs text-blue-600 hover:text-blue-800 underline"
        >
          Navigate
        </button>
      </div>

      <div className="mt-3 pt-3 border-t border-border">
        <span className="text-xs text-primary font-medium hover:underline">View Details →</span>
      </div>
    </div>
  );
};

export default PGCard;
