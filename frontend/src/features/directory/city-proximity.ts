import { cities } from './public-locations';
import type { City } from './public-locations';

// Approximate city centers for local matching, not municipal boundaries.
const centers: Record<City, readonly [latitude: number, longitude: number]> = {
  Dhaka: [23.8103, 90.4125],
  Chattogram: [22.3569, 91.7832],
  Sylhet: [24.8949, 91.8687],
  Rajshahi: [24.3745, 88.6042],
  Khulna: [22.8456, 89.5403],
  Barishal: [22.701, 90.3535],
  Rangpur: [25.7439, 89.2752],
  Mymensingh: [24.7471, 90.4203],
};

const radians = (degrees: number) => degrees * Math.PI / 180;

export function nearbySupportedCity({ latitude, longitude, accuracy }: Pick<GeolocationCoordinates, 'latitude' | 'longitude' | 'accuracy'>) {
  if (!Number.isFinite(latitude) || Math.abs(latitude) > 90 ||
    !Number.isFinite(longitude) || Math.abs(longitude) > 180 ||
    !Number.isFinite(accuracy) || accuracy < 0 || accuracy > 15_000) return undefined;

  let nearest: City | undefined;
  let limit = 30_000 - accuracy;
  for (const city of cities) {
    const [lat, lon] = centers[city];
    const arc = Math.sin(radians(lat - latitude) / 2) ** 2 +
      Math.cos(radians(latitude)) * Math.cos(radians(lat)) * Math.sin(radians(lon - longitude) / 2) ** 2;
    const distance = 12_742_000 * Math.asin(Math.min(1, Math.sqrt(arc)));
    if (distance <= limit) {
      nearest = city;
      limit = distance;
    }
  }
  return nearest;
}
