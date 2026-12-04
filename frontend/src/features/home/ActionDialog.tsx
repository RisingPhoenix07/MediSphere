import { useState } from 'react';
import type { ChangeEvent } from 'react';
import Modal from '../../components/Modal';
import Icon from '../../components/Icon';

export default function ActionDialog({ onClose }: { onClose: () => void }) {
  const [file, setFile] = useState('');
  const [error, setError] = useState('');

  function selectFile(event: ChangeEvent<HTMLInputElement>) {
    const chosen = event.target.files?.[0];
    setError('');
    setFile('');
    if (!chosen) return;
    if (!/\.(pdf|jpe?g|png|webp)$/i.test(chosen.name) || chosen.size > 10 * 1024 * 1024) {
      setError('Choose a PDF, JPG, PNG or WebP file smaller than 10 MB.');
      event.target.value = '';
      return;
    }
    setFile(chosen.name);
  }

  return <Modal title="Upload prescription" onClose={onClose}>
    <p>Choose a prescription image or PDF to preview the file selection process.</p>
    <label className="upload-area">
      <Icon name="upload" size={32}/><strong>Choose a file</strong>
      <span>PDF, JPG, PNG or WebP · Up to 10 MB</span>
      <input type="file" accept=".pdf,.jpg,.jpeg,.png,.webp" onChange={selectFile}/>
    </label>
    {error && <p className="error" role="alert">{error}</p>}
    {file && <p className="file-selected" role="status"><Icon name="check"/>{file}</p>}
    <p className="demo-note">Files remain on your device.</p>
    <div className="modal-footer"><button className="button secondary" onClick={onClose}>Close</button></div>
  </Modal>;
}
