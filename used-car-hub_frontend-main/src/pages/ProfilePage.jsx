import { useState } from 'react';
import { updateProfile, changePassword, uploadDocument } from '../api';
import { useAuth } from '../auth/AuthContext';
import { IMAGE_BASE } from '../api/client';

export default function ProfilePage() {
  const { user, role, login } = useAuth();
  const [name, setName] = useState(user?.name || '');
  const [phone, setPhone] = useState(user?.phone || '');
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  const [oldPassword, setOldPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [pwdMsg, setPwdMsg] = useState('');
  const [pwdErr, setPwdErr] = useState('');

  const [docFile, setDocFile] = useState(null);
  const [docMsg, setDocMsg] = useState('');
  const [docErr, setDocErr] = useState('');

  const handleProfile = async (e) => {
    e.preventDefault();
    setMsg('');
    setErr('');
    try {
      const res = await updateProfile({ name, phone });
      login({ token: localStorage.getItem('usedcar-token'), user: res.data });
      setMsg('Profile updated successfully.');
    } catch {
      setErr('Failed to update profile.');
    }
  };

  const handlePassword = async (e) => {
    e.preventDefault();
    setPwdMsg('');
    setPwdErr('');
    try {
      await changePassword({ oldPassword, newPassword });
      setPwdMsg('Password changed successfully.');
      setOldPassword('');
      setNewPassword('');
    } catch (err2) {
      setPwdErr(err2.response?.data?.message || 'Failed to change password.');
    }
  };

  const handleDocument = async (e) => {
    e.preventDefault();
    setDocMsg('');
    setDocErr('');
    if (!docFile) {
      setDocErr('Please choose a document (ID proof / RC / license).');
      return;
    }
    const formData = new FormData();
    formData.append('document', docFile);
    try {
      const res = await uploadDocument(formData);
      setDocMsg(res.data.message);
      login({ token: localStorage.getItem('usedcar-token'), user: res.data.user });
      setDocFile(null);
    } catch (err2) {
      setDocErr(err2.response?.data?.message || 'Upload failed.');
    }
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">My Profile</h1>
      <p className="page-subtitle">Manage your account details</p>

      <div className="form-card" style={{ maxWidth: 520, margin: 0, marginBottom: 24 }}>
        {msg && <div className="alert alert-success">{msg}</div>}
        {err && <div className="alert alert-error">{err}</div>}
        <form onSubmit={handleProfile}>
          <div className="form-group">
            <label className="label">Name</label>
            <input className="input" value={name} onChange={(e) => setName(e.target.value)} required />
          </div>
          <div className="form-group">
            <label className="label">Email (cannot change)</label>
            <input className="input" value={user?.email || ''} disabled />
          </div>
          <div className="form-group">
            <label className="label">Mobile</label>
            <input className="input" value={phone} onChange={(e) => setPhone(e.target.value)} required />
          </div>
          <button className="btn btn-orange">Save Profile</button>
        </form>
      </div>

      {role === 'SELLER' && (
        <div className="form-card" style={{ maxWidth: 520, margin: 0, marginBottom: 24 }}>
          <h3 style={{ color: 'var(--navy)', marginBottom: 8 }}>Seller Verification</h3>
          <p style={{ color: 'var(--muted)', fontSize: 13, marginBottom: 12 }}>
            Upload an ID proof (PAN, Aadhaar, RC or Driving License) to get the Verified badge.
          </p>
          {user?.verified ? (
            <div className="alert alert-success">&#10003; You are a verified seller.</div>
          ) : (
            <>
              {user?.documentImage && (
                <div className="alert alert-info" style={{ marginBottom: 8 }}>
                  Document submitted ({user.documentImage.split('/').pop()}). Waiting for admin approval.
                  <div><a href={IMAGE_BASE + user.documentImage.replace('/uploads/', '')} target="_blank" rel="noreferrer">View document</a></div>
                </div>
              )}
              {docMsg && <div className="alert alert-success">{docMsg}</div>}
              {docErr && <div className="alert alert-error">{docErr}</div>}
              <form onSubmit={handleDocument}>
                <div className="form-group">
                  <label className="label">Document (jpg, png or pdf)</label>
                  <input className="input" type="file" accept=".jpg,.jpeg,.png,.pdf" onChange={(e) => setDocFile(e.target.files?.[0] || null)} />
                </div>
                <button className="btn btn-navy">Upload for Verification</button>
              </form>
            </>
          )}
        </div>
      )}

      <div className="form-card" style={{ maxWidth: 520, margin: 0 }}>
        {pwdMsg && <div className="alert alert-success">{pwdMsg}</div>}
        {pwdErr && <div className="alert alert-error">{pwdErr}</div>}
        <form onSubmit={handlePassword}>
          <div className="form-group">
            <label className="label">Current Password</label>
            <input className="input" type="password" value={oldPassword} onChange={(e) => setOldPassword(e.target.value)} required />
          </div>
          <div className="form-group">
            <label className="label">New Password</label>
            <input className="input" type="password" value={newPassword} onChange={(e) => setNewPassword(e.target.value)} required />
          </div>
          <button className="btn btn-navy">Change Password</button>
        </form>
      </div>
    </div>
  );
}