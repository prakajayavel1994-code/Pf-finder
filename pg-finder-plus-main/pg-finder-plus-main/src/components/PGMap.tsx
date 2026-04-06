import { MapContainer, TileLayer, Marker, Popup } from "react-leaflet";
import L from "leaflet";

// Fix default marker icons
import markerIcon2x from "leaflet/dist/images/marker-icon-2x.png";
import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";

delete (L.Icon.Default.prototype as any)._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});

interface PG {
  id: number;
  name: string;
  location: string;
  latitude: number;
  longitude: number;
  distance: number;
  type: string;
  phone?: string;
  email?: string;
  price?: number;
  contactNumber?: string;
  address?: string;
}

interface PGMapProps {
  pgs: PG[];
  userLat: number;
  userLng: number;
}

const PGMap = ({ pgs, userLat, userLng }: PGMapProps) => {
  const navigateToPG = (lat: number, lng: number) => {
    const url = `https://www.google.com/maps/dir/?api=1&origin=${userLat},${userLng}&destination=${lat},${lng}`;
    window.open(url, '_blank');
  };

  return (
    <div className="map-container" style={{ height: 420, width: "100%" }}>
      <MapContainer
        center={[userLat, userLng]}
        zoom={14}
        style={{ height: "100%", width: "100%" }}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        <Marker position={[userLat, userLng]}>
          <Popup>📍 Your Location</Popup>
        </Marker>
        {pgs && pgs.map((pg) => (
          <Marker key={pg.id} position={[pg.latitude, pg.longitude]}>
            <Popup>
              <div style={{ minWidth: "280px", padding: "8px" }}>
                <div style={{ marginBottom: "8px" }}>
                  <strong style={{ fontSize: "14px", display: "block" }}>
                    {pg.name || "PG"}
                  </strong>
                  <span style={{ color: "#666", fontSize: "11px", display: "block" }}>
                    {pg.address || pg.location || "Location"}
                  </span>
                </div>
                <hr style={{ margin: "6px 0", border: "none", borderTop: "1px solid #eee" }} />
                
                {pg.price && (
                  <div style={{ fontSize: "12px", marginBottom: "6px" }}>
                    <strong>💰 Price:</strong> ₹{typeof pg.price === 'number' ? pg.price.toFixed(0) : pg.price}/mo
                  </div>
                )}
                
                <div style={{ fontSize: "12px", marginBottom: "6px" }}>
                  <strong>📍 Distance:</strong> {pg.distance ? pg.distance.toFixed(2) : "?"}km away
                </div>

                {(pg.phone || pg.contactNumber) && (
                  <div style={{ fontSize: "12px", marginBottom: "6px" }}>
                    <strong>📞 Phone:</strong><br/>
                    <a 
                      href={`tel:${pg.phone || pg.contactNumber}`}
                      style={{ color: "#2563eb", textDecoration: "none", fontSize: "11px" }}
                    >
                      {pg.phone || pg.contactNumber}
                    </a>
                  </div>
                )}

                {pg.email && (
                  <div style={{ fontSize: "12px", marginBottom: "8px" }}>
                    <strong>✉️ Email:</strong><br/>
                    <a
                      href={`mailto:${pg.email}`}
                      style={{ color: "#2563eb", textDecoration: "none", fontSize: "11px" }}
                    >
                      {pg.email}
                    </a>
                  </div>
                )}

                <button
                  onClick={() => navigateToPG(pg.latitude, pg.longitude)}
                  style={{
                    background: "#2563eb",
                    color: "white",
                    border: "none",
                    padding: "6px 12px",
                    borderRadius: "4px",
                    fontSize: "12px",
                    cursor: "pointer",
                    width: "100%",
                    fontWeight: "500"
                  }}
                >
                  📍 Get Directions
                </button>
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
};

export default PGMap;
