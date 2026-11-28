import { useEffect } from 'react';
import { MapContainer, Marker, TileLayer, useMap, useMapEvents } from 'react-leaflet';
import L from 'leaflet';
import icon from 'leaflet/dist/images/marker-icon.png';
import icon2x from 'leaflet/dist/images/marker-icon-2x.png';
import shadow from 'leaflet/dist/images/marker-shadow.png';

L.Marker.prototype.options.icon = L.icon({
  iconUrl: icon,
  iconRetinaUrl: icon2x,
  shadowUrl: shadow,
  iconSize: [25, 41],
  iconAnchor: [12, 41],
});

function Clicker({ onPick }) {
  useMapEvents({ click: (e) => onPick(e.latlng.lat, e.latlng.lng) });
  return null;
}

function Recenter({ lat, lng }) {
  const map = useMap();
  useEffect(() => {
    if (lat != null && lng != null) map.setView([lat, lng], Math.max(map.getZoom(), 9));
  }, [lat, lng, map]);
  return null;
}

/** Click on the map (or use GPS) to choose a location. readOnly = just show a pin. */
export default function LocationPicker({ lat, lng, onChange, readOnly = false, height = 260 }) {
  const has = lat != null && lng != null && lat !== '' && lng !== '';
  const center = has ? [Number(lat), Number(lng)] : [22.5, 79];

  const useGps = () => {
    if (!navigator.geolocation) return alert('Geolocation is not supported in this browser');
    navigator.geolocation.getCurrentPosition(
      (p) => onChange(+p.coords.latitude.toFixed(5), +p.coords.longitude.toFixed(5)),
      () => alert('Could not get your location. Click on the map instead.')
    );
  };

  return (
    <div>
      <MapContainer center={center} zoom={has ? 9 : 5} style={{ height, width: '100%' }} scrollWheelZoom={!readOnly}>
        <TileLayer
          attribution="&copy; OpenStreetMap contributors"
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        {!readOnly && <Clicker onPick={(a, b) => onChange(+a.toFixed(5), +b.toFixed(5))} />}
        {has && <Marker position={center} />}
        {has && <Recenter lat={Number(lat)} lng={Number(lng)} />}
      </MapContainer>
      {!readOnly && (
        <div className="actions">
          <button type="button" className="btn small secondary" onClick={useGps}>📍 Use my current location</button>
          <span className="muted">{has ? `Selected: ${lat}, ${lng}` : 'Click on the map to drop a pin'}</span>
        </div>
      )}
    </div>
  );
}
