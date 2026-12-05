import { renderToStaticMarkup } from 'react-dom/server';
import SiteFooter, { type siteFooterArtwork } from '../src/components/SiteFooter';
import Hero from '../src/features/home/Hero';

export function staticHome(basePath: string, logo: string, artwork?: typeof siteFooterArtwork) {
  const noop = () => {};
  return renderToStaticMarkup(<>
    <header className="site-header hero-static-header">
      <div className="container header-inner">
        <a className="brand" href={basePath + '/'}><img src={logo} width={56} height={56} alt=""/>MediSphere</a>
      </div>
    </header>
    <main id="main"><Hero staticBasePath={basePath} query="" onQueryChange={noop} onSearch={noop} onPrescription={noop}/></main>
    <SiteFooter artwork={artwork}/>
  </>);
}
