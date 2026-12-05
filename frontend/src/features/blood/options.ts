export const bloodGroups = ['A+', 'A−', 'B+', 'B−', 'AB+', 'AB−', 'O+', 'O−'] as const;
export const bloodViews = ['find', 'donor', 'request', 'centers'] as const;
export type BloodView = typeof bloodViews[number];
