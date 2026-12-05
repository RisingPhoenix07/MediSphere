import * as m from 'motion/react-m';
import { useContext, useState } from 'react';
import medisphereLogo from '../assets/medisphere-logo.svg';
import { MotionSettings } from '../motion/MotionProvider';
import { tween } from '../motion/tokens';
import { useCurrentPage } from '../router/RouterProvider';
import Icon from './Icon';
import Link from '../router/Link';
import LocationSelector from './LocationSelector';
import type { City } from '../features/directory/public-locations';
import type { NavigationTarget } from '../router/router.types';

const links: { to: NavigationTarget; label: string }[] = [
  { to: { page: 'home' }, label: 'Home' },
  { to: { page: 'medicines' }, label: 'Find Medicine' },
  { to: { page: 'pharmacies' }, label: 'Pharmacies' },
  { to: { page: 'ambulance' }, label: 'Ambulance' },
  { to: { page: 'blood' }, label: 'Blood Donation' },
  { to: { page: 'blog' }, label: 'Health Blog' },
];

export default function Header({ city, onCityChange }: { city: City; onCityChange: (city: City) => void }) {
  const page = useCurrentPage();
  const { reduced } = useContext(MotionSettings);
  const [open, setOpen] = useState(false);
  const closeMenu = () => setOpen(false);

  return <header className={page === 'home' ? 'site-header home-header' : 'site-header'}>
    <div className="container header-inner">
      <Link to={{ page: 'home' }} className="brand" aria-label="MediSphere home" onNavigate={closeMenu}>
        <img src={medisphereLogo} width="56" height="56" alt="" />
        <span>MediSphere</span>
      </Link>
      <button className="icon-button menu-toggle" type="button" aria-expanded={open} aria-controls="main-nav" aria-label={open ? 'Close menu' : 'Open menu'} onClick={() => setOpen(!open)}><Icon name={open ? 'close' : 'menu'}/></button>
      <nav id="main-nav" className={open ? 'main-nav is-open' : 'main-nav'} aria-label="Main navigation">
        {links.map(link => <Link key={link.to.page} className="nav-link" activeClassName="active" to={link.to} onNavigate={closeMenu}>{link.label}
          {page === link.to.page && <m.span aria-hidden="true" className="nav-indicator"
            layoutId="primary-navigation" transition={reduced ? { duration: 0 } : tween('layout')}/>}
        </Link>)}
      </nav>
      <div className="header-actions">
        <LocationSelector key={page} city={city} onCityChange={onCityChange}/>
        <a className="button install-app" href="https://github.com/RisingPhoenix07/MediSphere/releases">
          <Icon name="download" size={16}/> Install App
        </a>
      </div>
    </div>
  </header>;
}
