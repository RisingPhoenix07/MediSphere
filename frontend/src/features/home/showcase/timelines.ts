import { appear, draw } from './useShowcaseMotion';
import type { Timeline } from './useShowcaseMotion';

export const medicine: Timeline = {
  products: appear(0, .17, 'translateY(6%) scale(.92)'),
  carton: [.15, .41, { transform: 'translate(24%, 20%) rotate(-12deg) scale(.93)' }, { transform: 'rotate(-8deg)' }],
  blister: [.16, .43, { transform: 'translate(-47%, -8%) rotate(18deg) scale(.91)' }, { transform: 'rotate(15deg)' }],
  bottle: [.2, .45, { transform: 'translate(-23%, -49%) rotate(3deg) scale(.9)' }, { transform: 'rotate(9deg)' }],
  'marker-carton': appear(.41, .46, 'scale(.65)'),
  'line-carton': draw(.43, .53),
  'label-carton': appear(.49, .59),
  'marker-blister': appear(.5, .55, 'scale(.65)'),
  'line-blister': draw(.52, .62),
  'label-blister': appear(.58, .68),
  'marker-bottle': appear(.59, .64, 'scale(.65)'),
  'line-bottle': draw(.61, .71),
  'label-bottle': appear(.67, .76),
  'medicine-search': appear(.73, .84, 'translateY(20px)'),
  'medicine-tools': appear(.79, .9),
};

export const pharmacy: Timeline = {
  storefront: [.035, .29, { clipPath: 'inset(0 100% 0 0 round 18px)', transform: 'translateX(-4%)' }, { clipPath: 'inset(0 0% 0 0 round 18px)', transform: 'none' }],
  'pharmacy-map': appear(.19, .42, 'translate(6%, 9%) scale(.95)'),
  'current-location': appear(.33, .43, 'scale(.4)'),
  'pharmacy-pin-one': appear(.43, .53, 'scale(.55)'),
  'pharmacy-line-one': draw(.47, .57),
  'pharmacy-label-one': appear(.52, .61),
  'pharmacy-pin-two': appear(.55, .65, 'scale(.55)'),
  'pharmacy-line-two': draw(.58, .68),
  'pharmacy-label-two': appear(.62, .72),
  'pharmacy-route': draw(.66, .87),
  'pharmacy-focus': appear(.78, .92, 'translateX(-14px)'),
};

export const ambulance: Timeline = {
  index: appear(0, .08),
  description: [0, 1, { opacity: 1 }, { opacity: 1 }],
  vehicle: appear(.06, .46, 'translateX(19%) scale(.88)'),
  'ambulance-map': appear(.24, .47, 'translateY(-5%) scale(1.04)'),
  'pickup-pin': appear(.45, .53, 'scale(.55)'),
  'pickup-line': draw(.48, .58),
  'pickup-label': appear(.52, .63),
  'provider-pin': appear(.55, .65, 'scale(.58)'),
  'provider-line': draw(.59, .7),
  'provider-label': appear(.64, .75),
  'ambulance-route': draw(.7, .89),
  'ambulance-access': appear(.78, .94),
};

export const prescription: Timeline = {
  document: [.04, .38, { opacity: 0, transform: 'translate(-10%, 13%) rotate(-16deg)' }, { opacity: 1, transform: 'rotate(-7deg)' }],
  phone: appear(.19, .41, 'translate(12%, 10%) scale(.9)'),
  brackets: appear(.3, .43, 'scale(1.13)'),
  scan: [.4, .7,
    { opacity: 0, transform: 'translateY(-14%)' },
    { offset: .15, opacity: 1, transform: 'translateY(1%)' },
    { offset: .84, opacity: 1, transform: 'translateY(72%)' },
    { opacity: 0, transform: 'translateY(90%)' },
  ],
  'recognition-1': appear(.48, .55, 'scaleX(.88)'),
  'recognition-2': appear(.56, .64, 'scaleX(.88)'),
  'recognition-line-1': draw(.54, .64),
  'recognition-line-2': draw(.65, .75),
  'prescription-panel': appear(.57, .64, 'translateX(-14px)'),
  'recognized-text-1': appear(.62, .69),
  'recognized-text-2': appear(.73, .82),
  'prescription-workflow': appear(.76, .92),
};

export const bloodDonation: Timeline = {
  'blood-bag': appear(.15, .35, 'translateY(9%) rotate(-7deg) scale(.91)'),
  'cell-1': appear(.31, .42, 'translateY(12px) scale(.8)'),
  'cell-2': appear(.36, .47, 'translateX(9px) scale(.71)'),
  'cell-3': appear(.4, .49, 'translateY(7px) scale(.76)'),
  'drop-1': appear(.35, .45, 'translateY(-9px)'),
  'drop-2': appear(.41, .5, 'translateY(11px)'),
  'blood-group-title': appear(.48, .54),
  ...Object.fromEntries(Array.from({ length: 8 }, (_, index) => [
    `blood-group-${index}`, appear(.50 + index * .02, .55 + index * .02, 'scale(.88)'),
  ])),
  'blood-line-groups': draw(.53, .69),
  'blood-line-discovery': draw(.68, .8),
  'blood-photo': [.68, .84, { opacity: 0, clipPath: 'inset(0 100% 0 0)', transform: 'translateX(7px)' },
    { opacity: 1, clipPath: 'inset(0 0 0 0)', transform: 'none' }],
  'blood-discovery': appear(.72, .85),
  'blood-cta-1': appear(.85, .94, 'translateY(6px)'),
  'blood-cta-2': appear(.90, .98, 'translateY(6px)'),
};
