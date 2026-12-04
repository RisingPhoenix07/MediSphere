import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import { createRouter } from './router/history';

declare const MEDISPHERE_BASE_PATH: string;

const root = document.getElementById('root');
if (!root) throw new Error('Missing root element');
const router = createRouter(window, typeof MEDISPHERE_BASE_PATH === 'undefined' ? '' : MEDISPHERE_BASE_PATH);
createRoot(root).render(<StrictMode><App router={router}/></StrictMode>);
