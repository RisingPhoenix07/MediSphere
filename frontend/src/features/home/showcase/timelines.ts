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
  vehicle: [.04, .59,
    { opacity: 0, transform: 'translateX(14%) scale(.91)' },
    { offset: .32, opacity: 1, transform: 'translateX(7%) scale(.965)' },
    { opacity: 1, transform: 'none' },
  ],
  'ambulance-map': appear(.12, .34, 'translateY(-3%) scale(1.02)'),
  'provider-pin': appear(.27, .34, 'scale(.72)'),
  'provider-line': draw(.34, .41),
  'provider-label': appear(.41, .46),
  'ambulance-route': draw(.35, .61),
  'ambulance-flow': appear(.61, .68, 'none'),
  'pickup-pin': appear(.61, .65, 'scale(.7)'),
  'pickup-line': draw(.65, .69),
  'pickup-label': appear(.69, .73),
  'hospital-pin': appear(.63, .67, 'scale(.7)'),
  'hospital-line': draw(.67, .71),
  'hospital-label': appear(.71, .75),
  'distance-pin': appear(.72, .75, 'scale(.68)'),
  'distance-line': draw(.75, .79),
  'distance-label': appear(.79, .83),
  'category-pin': appear(.77, .80, 'scale(.68)'),
  'category-line': draw(.80, .84),
  'category-label': appear(.84, .88),
  'ambulance-ecg': appear(.73, .86, 'none'),
  'ambulance-access': appear(.86, .97),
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
  'blood-bag': appear(.07, .31, 'translateY(9%) rotate(-7deg) scale(.91)'),
  'cell-1': appear(.31, .42, 'translateY(12px) scale(.8)'),
  'cell-2': appear(.36, .47, 'translateX(9px) scale(.71)'),
  'cell-3': appear(.4, .49, 'translateY(7px) scale(.76)'),
  'drop-1': appear(.35, .45, 'translateY(-9px)'),
  'drop-2': appear(.41, .5, 'translateY(11px)'),
  'blood-source': appear(.24, .31, 'none'),
  'blood-line-groups': draw(.27, .48),
  'blood-line-discovery': draw(.37, .64),
  'blood-line-network': draw(.45, .62),
  'blood-flow-groups': appear(.48, .54, 'none'),
  'blood-flow-discovery': appear(.64, .7, 'none'),
  'blood-flow-network': appear(.62, .67, 'none'),
  'blood-group-node': appear(.48, .54, 'none'),
  'blood-discovery-node': appear(.64, .7, 'none'),
  'blood-group-title': appear(.48, .54),
  ...Object.fromEntries(Array.from({ length: 8 }, (_, index): [string, Timeline[string]][] => {
    const at = .51 + index * .025;
    return [
      [`blood-group-${index}`, appear(at, at + .05, 'scale(.88)')],
      [`blood-chip-${index}`, draw(at, at + .05)],
      [`blood-type-${index}`, appear(at + .04, at + .075, 'none')],
    ];
  }).flat()),
  ...Object.fromEntries(Array.from({ length: 5 }, (_, index): [string, Timeline[string]][] => {
    const at = .62 + (4 - index) * .052;
    return [
      [`blood-net-line-${index}`, draw(at, at + .046)],
      [`blood-net-node-${index}`, appear(at + .046, at + .078, 'none')],
    ];
  }).flat()),
  'blood-photo': [.68, .84, { opacity: 0, clipPath: 'inset(0 100% 0 0)', transform: 'translateX(7px)' },
    { opacity: 1, clipPath: 'inset(0 0 0 0)', transform: 'none' }],
  'blood-discovery': appear(.72, .85),
  'blood-cta-1': appear(.85, .94, 'translateY(6px)'),
  'blood-cta-2': appear(.90, .98, 'translateY(6px)'),
};
