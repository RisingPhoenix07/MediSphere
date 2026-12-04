import { createContext, useRef } from 'react';
import type { ReactNode } from 'react';
import type { SelectedFilters } from './directory.filters';
import type { DirectoryKind } from './directory.types';

type Preferences = {
  localSearch: string;
  filters: SelectedFilters;
  price: readonly [number, number];
  sort: string;
  listView: boolean;
};

export const DirectoryPreferences = createContext<Partial<Record<DirectoryKind, Preferences>> | null>(null);

export default function DirectoryPreferencesProvider({ children }: { children: ReactNode }) {
  const preferences = useRef<Partial<Record<DirectoryKind, Preferences>>>({});
  return <DirectoryPreferences.Provider value={preferences.current}>{children}</DirectoryPreferences.Provider>;
}
