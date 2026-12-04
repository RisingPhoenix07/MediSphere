export const cities = ['Dhaka', 'Chattogram', 'Sylhet', 'Rajshahi', 'Khulna', 'Barishal', 'Rangpur', 'Mymensingh'] as const;
export const searchRadii = [1, 3, 5] as const;
export type City = (typeof cities)[number];
const dhakaNeighborhoods = ['Dhanmondi', 'Banani', 'Gulshan', 'Gulshan 1', 'Gulshan 2', 'Mirpur', 'Bashundhara', 'Lalmatia', 'Mohammadpur', 'Panthapath', 'Tejgaon', 'Shahbagh', 'ঢাকা'];

export function publicLocation(value: string | null | undefined) {
  if (typeof value !== 'string') return undefined;
  const name = value.trim().toLowerCase();
  if (name === 'bashundhara r/a') return 'Bashundhara';
  return cities.find(city => city.toLowerCase() === name) ?? dhakaNeighborhoods.find(area => area.toLowerCase() === name);
}

export function locationCity(location: string | undefined, fallback: City): City {
  if (!location) return fallback;
  return cities.find(city => city === location) ?? 'Dhaka';
}
