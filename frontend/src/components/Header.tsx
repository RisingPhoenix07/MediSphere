import * as m from 'motion/react-m';
import { useContext, useState } from 'react';
import { MotionSettings } from '../motion/MotionProvider';
import { tween } from '../motion/tokens';
import { useCurrentPage } from '../router/RouterProvider';
import Icon from './Icon';
import Link from '../router/Link';
import { cities } from '../features/directory/public-locations';
import type { City } from '../features/directory/public-locations';
import type { NavigationTarget } from '../router/router.types';

const links: { to: NavigationTarget; label: string }[] = [
  { to: { page: 'home' }, label: 'Home' },
  { to: { page: 'medicines' }, label: 'Find Medicine' },
  { to: { page: 'pharmacies' }, label: 'Pharmacies' },
  { to: { page: 'ambulance' }, label: 'Ambulance' },
  { to: { page: 'blog' }, label: 'Health Blog' },
];

export default function Header({ city, onCityChange }: { city: City; onCityChange: (city: City) => void }) {
  const page = useCurrentPage();
  const { reduced } = useContext(MotionSettings);
  const [open, setOpen] = useState(false);
  const closeMenu = () => setOpen(false);

  return <header className="site-header">
    <div className="container header-inner">
      <Link to={{ page: 'home' }} className="brand" aria-label="MediSphere home" onNavigate={closeMenu}>
        <svg width="43" height="43" viewBox="0 0 48 48" aria-hidden="true"><rect x="4" y="16" width="40" height="16" rx="7" fill="#0862c6"/><rect x="16" y="4" width="16" height="40" rx="7" fill="#0862c6"/><path d="M24 8v13h13a4 4 0 0 1 0 8H24a4 4 0 0 1-4-4V8z" fill="#48c3b8"/><path d="M24 15v18M15 24h18" stroke="white" strokeWidth="5" strokeLinecap="round"/></svg>
        <span>MediSphere</span>
      </Link>
      <button className="icon-button menu-toggle" type="button" aria-expanded={open} aria-controls="main-nav" aria-label={open ? 'Close menu' : 'Open menu'} onClick={() => setOpen(!open)}><Icon name={open ? 'close' : 'menu'}/></button>
      <nav id="main-nav" className={open ? 'main-nav is-open' : 'main-nav'} aria-label="Main navigation">
        {links.map(link => <Link key={link.to.page} className="nav-link" activeClassName="active" to={link.to} onNavigate={closeMenu}>{link.label}
          {page === link.to.page && <m.span aria-hidden="true" className="nav-indicator"
            layoutId={reduced ? undefined : 'primary-navigation'} transition={tween('layout')}/>}
        </Link>)}
      </nav>
      <div className="header-actions">
        <label className="location">
          <Icon name="pin" size={20}/><span className="sr-only">Select city</span>
          <select value={city} onChange={event => {
            const next = cities.find(option => option === event.target.value);
            if (next) onCityChange(next);
          }}>{cities.map(option => <option key={option}>{option}</option>)}</select><Icon name="chevron" size={15}/>
        </label>
        <Link className="button primary login" to={{ page: 'login' }} markActive onNavigate={closeMenu}>Log In</Link>
      </div>
    </div>
  </header>;
}
