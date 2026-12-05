import { useContext, useId, useState } from 'react';
import { AnimatePresence, LayoutGroup } from 'motion/react';
import * as m from 'motion/react-m';
import Modal from '../../components/Modal';
import { MotionSettings } from '../../motion/MotionProvider';
import ServiceWorkflow from '../../motion/ServiceWorkflow';
import { buttonPress, serviceEntrance, servicePanel, tween } from '../../motion/tokens';
import type { FormEvent } from 'react';
import Icon from '../../components/Icon';
import Link from '../../router/Link';
import { cities } from '../directory/public-locations';
import type { City } from '../directory/public-locations';
import { bloodGroups } from './options';
import type { BloodView } from './options';
import './blood.css';

const sections = [['find', 'Find Blood Donors'], ['donor', 'Become a Donor'], ['request', 'Request Blood'], ['centers', 'Donation Centers']] as const;
type Profile = { name: string; group: string; city: string; area: string; method: string; last: string; available: boolean; consent: boolean };
type RequestDraft = { id: string; group: string; city: string; facility: string; needed: string; urgent: boolean; units: string; note: string; contact: string; status: 'active' | 'fulfilled' | 'cancelled' };
type Search = Pick<Profile, 'group' | 'city' | 'area' | 'available'>;
const today = () => new Date().toISOString().slice(0, 10);
const emptyProfile = (city: City): Profile => ({ name: '', group: '', city, area: '', method: 'Email', last: '', available: false, consent: false });

function readForm(event: FormEvent<HTMLFormElement>) {
  event.preventDefault();
  return new FormData(event.currentTarget);
}
const value = (data: FormData, key: string) => String(data.get(key) ?? '').trim();

function Group({ initial = '' }: { initial?: string }) {
  const uid = useId();
  const { reduced } = useContext(MotionSettings);
  const [group, setGroup] = useState(initial);
  return <LayoutGroup id={uid}>
    <fieldset className="blood-group-field blood-wide">
      <legend>Blood group</legend>
      <div>{bloodGroups.map(type => <m.label key={type} className="blood-group-choice" whileTap={reduced ? undefined : buttonPress}>
        <input type="radio" name="group" value={type} required checked={type === group} onChange={() => setGroup(type)}/>
        {type === group && <m.i className="blood-choice-indicator" layoutId="group" transition={reduced ? { duration: 0 } : tween('layout')} aria-hidden="true"/>}
        <b>{type}</b>
      </m.label>)}</div>
    </fieldset>
  </LayoutGroup>;
}

function CitySelect({ initial }: { initial: string }) {
  return <label>City<select name="city" defaultValue={initial}>{cities.map(city => <option key={city}>{city}</option>)}</select></label>;
}

export default function BloodDonationPage({ city, view }: { city: City; view: BloodView }) {
  const { reduced } = useContext(MotionSettings);
  const [requestRevision, setRequestRevision] = useState(0);
  const [profileOpen, setProfileOpen] = useState(false);
  const [profile, setProfile] = useState<Profile>();
  const [history, setHistory] = useState<string[]>([]);
  const [search, setSearch] = useState<Search>();
  const [requests, setRequests] = useState<RequestDraft[]>([]);
  const [notice, setNotice] = useState('');
  const [reported, setReported] = useState<string[]>([]);
  const matches = Boolean(search && profile?.consent && search.group === profile.group && search.city === profile.city &&
    (!search.area || search.area.toLowerCase() === profile.area.toLowerCase()) && (!search.available || profile.available));
  const saved = profile ?? emptyProfile(city);

  function saveProfile(event: FormEvent<HTMLFormElement>) {
    const data = readForm(event);
    const last = value(data, 'last');
    setProfile({ name: value(data, 'name'), group: value(data, 'group'), city: value(data, 'city'),
      area: value(data, 'area'), method: value(data, 'method'), last,
      available: data.has('available'), consent: data.has('consent') });
    if (last) setHistory(dates => [...new Set([...dates, last])].sort().reverse());
    setNotice('Preview profile updated.');
  }

  function addRequest(event: FormEvent<HTMLFormElement>) {
    const form = event.currentTarget;
    const data = readForm(event);
    setRequests(previous => [...previous, { id: crypto.randomUUID(), group: value(data, 'group'), city: value(data, 'city'),
      facility: value(data, 'facility'), needed: value(data, 'needed'), urgent: data.has('urgent'), units: value(data, 'units'),
      note: value(data, 'note'), contact: value(data, 'contact'), status: 'active' }]);
    form.reset();
    setRequestRevision(revision => revision + 1);
    setNotice('Example request added to this preview.');
  }

  return <div className="blood-page">
    <header className="blood-page-intro"><div className="container">
      <span className="blood-page-label"><Icon name="drop" size={20}/> Donation network</span>
      <m.h1 {...(!reduced ? serviceEntrance : {})}>Blood Donation</m.h1>
      <m.p {...(!reduced ? serviceEntrance : {})} transition={{ ...tween('standard'), delay: reduced ? 0 : .065 }}>Explore how donor discovery and hospital-coordinated blood requests can work.</m.p>
    </div></header>
    <div className="container blood-body">
      <aside className="blood-safety" aria-label="Important information">
        <strong>For urgent blood needs, contact the treating hospital or emergency services now.</strong>
        <p>Only healthcare professionals and blood banks can confirm eligibility, compatibility, and transfusion safety.</p>
        <Link to={{ page: 'ambulance' }}>View ambulance services</Link>
      </aside>
      <LayoutGroup id="blood-tools"><nav className="blood-tabs" aria-label="Blood donation tools">
        {sections.map(([id, label]) => <Link key={id} to={{ page: 'blood', payload: { view: id } }} scroll={false}
          className={view === id ? 'blood-active' : undefined} aria-current={view === id ? 'page' : undefined} onNavigate={() => { setNotice(''); setProfileOpen(false); }}>
          {view === id && <m.i className="blood-tab-indicator" layoutId="tab" transition={reduced ? { duration: 0 } : tween('layout')} aria-hidden="true"/>}<span>{label}</span></Link>)}
      </nav></LayoutGroup>
      <p className="blood-preview-note"><strong>Frontend preview.</strong> Use fictional details only. Entries stay in this page’s memory and clear when you leave. No account, live donors, or submissions are connected.</p>
      {sections.map(([id, title]) => <m.section className="blood-panel" aria-labelledby={`blood-panel-${id}`} key={id}
        hidden={id !== view} initial={false} animate={reduced || id === view ? servicePanel.animate : servicePanel.initial}
        transition={tween('micro')} style={reduced ? { opacity: 1, transform: 'none' } : undefined}>
        <h2 id={`blood-panel-${id}`}>{title}</h2>
        {id === 'find' && <>
          <form className="blood-form" key={city} onSubmit={event => {
            const data = readForm(event);
            setSearch({ group: value(data, 'group'), city: value(data, 'city'), area: value(data, 'area'), available: data.has('available') });
          }}>
            <Group initial={search?.group}/><CitySelect initial={search?.city ?? city}/>
            <label>District or local area <span>(optional)</span><input name="area" maxLength={60} defaultValue={search?.area}/></label>
            <label className="blood-check"><input name="available" type="checkbox" defaultChecked={search?.available ?? true}/> Available in the preview</label>
            <button className="button blood-primary" type="submit">Search preview</button>
          </form>
          <div role="status" aria-live="polite">{search && (matches ? '1 matching preview profile.' : 'No matching preview profile. Live donor discovery is not connected.')}</div>
          <AnimatePresence initial={false}>
            {matches && profile && <m.article key="consenting-profile" className="blood-result" layout
              {...(!reduced ? servicePanel : {})}>
              <h3>{profile.name}</h3><p>{profile.group} · {profile.city}{profile.area && `, ${profile.area}`}</p>
              <button className="button secondary" type="button" onClick={() => setProfileOpen(true)}>View preview profile</button>
            </m.article>}
          </AnimatePresence>
          {view === 'find' && profileOpen && matches && profile && <Modal title={profile.name} onClose={() => setProfileOpen(false)}>
            <p>{profile.group} · {profile.city}{profile.area && `, ${profile.area}`}</p>
            <p>This fictional profile contains only the details shared in preview search. Contact is unavailable here.</p>
          </Modal>}
        </>}
        {id === 'donor' && <>
          <form className="blood-form" key={JSON.stringify(saved)} onSubmit={saveProfile}>
            <label>Fictional display name<input name="name" required maxLength={60} defaultValue={saved.name}/></label>
            <Group initial={saved.group}/><CitySelect initial={saved.city}/>
            <label>District or local area <span>(optional)</span><input name="area" maxLength={60} defaultValue={saved.area}/></label>
            <label>Preferred contact method<select name="method" defaultValue={saved.method}><option>Email</option><option>Phone</option></select></label>
            <label>Last donation date <span>(optional)</span><input name="last" type="date" max={today()} defaultValue={saved.last}/></label>
            <label className="blood-check"><input name="available" type="checkbox" defaultChecked={saved.available}/> Mark available in the preview</label>
            <label className="blood-check"><input name="consent" type="checkbox" defaultChecked={saved.consent}/> Include the example name, group and area in preview search</label>
            <button className="button blood-primary" type="submit">Save preview profile</button>
          </form>
          {profile && <div className="blood-dashboard">
            <h3>Preview donor dashboard</h3>
            <p>{profile.consent ? (profile.available ? 'Listed as available in this preview.' : 'Listed as unavailable in this preview.') : 'Hidden from preview search.'}</p>
            <div className="blood-actions">
              {profile.consent && <button className="button secondary" type="button" onClick={() => {
                setProfile({ ...profile, consent: false, available: false }); setNotice('Removed from preview search.');
              }}>Withdraw consent</button>}
              <button className="button secondary" type="button" onClick={() => {
                setProfile(undefined); setHistory([]); setNotice('Preview profile and donation history removed.');
              }}>Remove preview profile</button>
            </div>
            <h4>Recorded example dates</h4>
            {history.length ? <ul>{history.map(date => <li key={date}>{date}</li>)}</ul> : <p>No example donations recorded.</p>}
            <h4>Relevant example requests</h4>
            {requests.filter(r => r.group === profile.group && r.city === profile.city && r.status === 'active' && r.needed >= today()).map(r => <p key={r.id}>{r.facility} · {r.needed}</p>)}
            {!requests.some(r => r.group === profile.group && r.city === profile.city && r.status === 'active' && r.needed >= today()) && <p>No matching example requests.</p>}
          </div>}
        </>}
        {id === 'request' && <>
          <form className="blood-form" onSubmit={addRequest}>
            <Group key={requestRevision}/><CitySelect initial={city}/>
            <label>Example hospital or facility<input name="facility" required maxLength={120}/></label>
            <label>Required date<input name="needed" type="date" required min={today()}/></label>
            <label>Requested units <span>(optional)</span><input name="units" type="number" min="1" max="50"/></label>
            <label>Fictional contact details<input name="contact" maxLength={120}/></label>
            <label className="blood-wide">Example notes <span>(optional)</span><textarea name="note" maxLength={400} rows={3}/></label>
            <label className="blood-check"><input name="urgent" type="checkbox"/> Mark urgent in the preview</label>
            <button className="button blood-primary" type="submit">Add example request</button>
          </form>
          {requests.length > 0 && <div className="blood-dashboard">
            <h3>Example requests</h3>
            {requests.map(r => {
              const status = r.status === 'active' && r.needed < today() ? 'expired' : r.status;
              return <m.article className="blood-entry" key={r.id} layout {...(!reduced ? serviceEntrance : {})}>
                <h4>{r.facility}</h4>
                <p>{r.group} · {r.city} · {r.needed}{r.units && ` · ${r.units} units`}{r.urgent && ' · Urgent example'}</p>
                <p>Unverified example · <strong>{status}</strong></p>
                {r.note && <p>{r.note}</p>}
                {r.contact && <p>Example contact: {r.contact}</p>}
                <div className="blood-actions">
                  {status === 'active' && (['fulfilled', 'cancelled'] as const).map(status => <button key={status} className="button secondary" type="button"
                    onClick={() => setRequests(list => list.map(item => item.id === r.id ? { ...item, status } : item))}>{status === 'fulfilled' ? 'Mark fulfilled' : 'Cancel example'}</button>)}
                  <button className="button secondary" type="button" disabled={reported.includes(r.id)} onClick={() => {
                    setReported(ids => [...ids, r.id]); setNotice('Report marked in this preview. No report was sent.');
                  }}>{reported.includes(r.id) ? 'Marked in preview' : 'Report example'}</button>
                </div>
              </m.article>;
            })}
          </div>}
        </>}
        {id === 'centers' && <p>No verified donation center directory is connected for {city}. Contact a hospital or licensed blood bank directly for current details.</p>}
        {id === view && <p className="blood-status" role="status">
          <AnimatePresence initial={false}>{notice && <m.span key={notice} {...(!reduced ? servicePanel : {})}>{notice}</m.span>}</AnimatePresence>
        </p>}
      </m.section>)}
      <ServiceWorkflow blood/>
    </div>
  </div>;
}
