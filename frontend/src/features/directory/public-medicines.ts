// Only public catalog names, strengths and forms may enter a shareable URL.
export const medicineTerms = [
  ['Panadol', 'Paracetamol', '500 mg', 'Tablet'],
  ['Napa', 'Paracetamol', '500 mg', 'Tablet'],
  ['Renova', 'Atorvastatin', '20 mg', 'Tablet'],
  ['Ciprofloxacin', 'Ciprofloxacin', '500 mg', 'Tablet'],
  ['Omeprazole', 'Omeprazole', '20 mg', 'Capsule'],
  ['Metformin', 'Metformin', '500 mg', 'Tablet'],
  ['Amlodipine', 'Amlodipine', '5 mg', 'Tablet'],
  ['Cetirizine', 'Cetirizine', '10 mg', 'Tablet'],
  ['Domperidone', 'Domperidone', '10 mg', 'Tablet'],
  ['Oral Rehydration Salts', 'Oral Rehydration Salts', '1 sachet', ''],
  ['Amoxicillin', 'Amoxicillin', '500 mg', 'Capsule'],
  ['Paracetamol', 'Paracetamol', '120 mg/5 mL', 'Suspension'],
] as const;

export const normalizeMedicineText = (value: string) =>
  value.toLowerCase().trim().replace(/\s+/g, ' ').replace(/(\d) (mg|ml)\b/g, '$1$2');

export function publicMedicineQuery(value: string | null | undefined) {
  if (typeof value !== 'string' || !value || value.length > 100) return undefined;
  const normalized = normalizeMedicineText(value);
  for (const [brand, generic, strength, form] of medicineTerms) {
    for (const name of [brand, generic]) {
      if ([name, `${name} ${strength}`, `${name} ${strength} ${form}`].some(term => normalizeMedicineText(term) === normalized)) {
        return value.trim().replace(/\s+/g, ' ');
      }
    }
  }
  return undefined;
}
