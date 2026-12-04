import Link from './Link';

const messages = {
  blog: { title: 'Health Blog', message: 'The health blog is planned for a future release.' },
  login: { title: 'Log in to MediSphere', message: 'Authentication is not connected yet.' },
  notFound: { title: 'Page not found', message: 'Check the address or return to the home page.' },
};

export default function RouteMessage({ page }: { page: keyof typeof messages }) {
  const { title, message } = messages[page];
  return <section className="container route-message" aria-labelledby="route-message-title">
    <h1 id="route-message-title">{title}</h1>
    <p>{message}</p>
    <Link className="button primary" to={{ page: 'home' }}>Back to Home</Link>
  </section>;
}
