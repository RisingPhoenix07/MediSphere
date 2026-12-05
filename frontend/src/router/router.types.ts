import type { Page, routes } from './routes';
import type { searchRadii } from '../features/directory/public-locations';

export type Radius = (typeof searchRadii)[number];

type LocationPayload = { location?: string };
export type RoutePayloads = {
  home: never;
  medicines: LocationPayload & { query?: string; inStock?: boolean };
  pharmacies: LocationPayload & { radius?: Radius; openNow?: boolean };
  ambulance: LocationPayload & { availableNow?: boolean };
  blood: { view?: import('../features/blood/options').BloodView };
  blog: never;
  login: never;
};

// Forbid parameters belonging to a different page even on predeclared objects.
type AllKeys<T> = T extends unknown ? keyof T : never;
type PayloadFor<P extends Page> = [RoutePayloads[P]] extends [never] ? never :
  RoutePayloads[P] & { [K in Exclude<AllKeys<RoutePayloads[Page]>, keyof RoutePayloads[P]>]?: never };

type ParamNames<Path extends string> =
  Path extends `${string}/:${infer Name}/${infer Tail}` ? Name | ParamNames<`/${Tail}`> :
  Path extends `${string}/:${infer Name}` ? Name : never;
type PathInput<P extends Page> = [ParamNames<(typeof routes)[P]['path']>] extends [never] ?
  { params?: never } : { params: Record<ParamNames<(typeof routes)[P]['path']>, string> };

export type PayloadInput = { [P in Page]: { page: P; payload?: PayloadFor<P> } }[Page];
export type NavigationTarget = { [P in Page]: Extract<PayloadInput, { page: P }> & PathInput<P> }[Page];

type RouteMeta = { pathname: string; params: Readonly<Record<string, string>> };
export type CurrentRoute = {
  [P in Page]: RouteMeta & { page: P; payload: Readonly<RoutePayloads[P]> | undefined };
}[Page] | (RouteMeta & { page: 'notFound'; payload: undefined });

export type NavigateOptions = { scroll?: boolean };
