import { useState } from 'react';
import { Modal } from '../common/Modal';
import { Loader2 } from 'lucide-react';

export function AddSessionModal({ open, onClose, resources, onSubmit }) {
  const [form, setForm] = useState({
    classGroup: 'SY-A',
    subject: '',
    requiredRoomType: 'CLASSROOM',
    faculty: resources?.teachers?.[0]?.name || 'Deshmukh',
    room: resources?.rooms?.[0]?.name || '303',
    startTime: '10:00',
    endTime: '11:00',
  });
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!form.subject.trim()) {
      setError('Subject name is required.');
      return;
    }
    setSaving(true);
    try {
      await onSubmit(form);
      setForm((prev) => ({ ...prev, subject: '' }));
      onClose();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const roomOptions =
    form.requiredRoomType === 'LAB' ? resources?.labs || [] : resources?.rooms || [];

  return (
    <Modal
      open={open}
      onClose={onClose}
      title="Add Timetable Session"
      subtitle="Validated automatically against Teacher, Class, Room & Lab clash rules"
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {error && (
          <div className="rounded-xl bg-red-50 border border-red-200 px-3.5 py-2.5 text-xs font-medium text-red-700">
            {error}
          </div>
        )}

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">Class</label>
            <input
              className="input-field"
              value={form.classGroup}
              onChange={(e) => setForm({ ...form, classGroup: e.target.value })}
              placeholder="e.g. SY-A"
              required
            />
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">Subject</label>
            <input
              className="input-field"
              value={form.subject}
              onChange={(e) => setForm({ ...form, subject: e.target.value })}
              placeholder="e.g. OS"
              required
            />
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">Session Type</label>
            <select
              className="input-field"
              value={form.requiredRoomType}
              onChange={(e) => {
                const nextType = e.target.value;
                const firstRoom =
                  nextType === 'LAB'
                    ? resources?.labs?.[0]?.name || 'Lab 1'
                    : resources?.rooms?.[0]?.name || '303';
                setForm({ ...form, requiredRoomType: nextType, room: firstRoom });
              }}
            >
              <option value="CLASSROOM">Lecture (Classroom)</option>
              <option value="LAB">Practical (Laboratory)</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">Faculty</label>
            <select
              className="input-field"
              value={form.faculty}
              onChange={(e) => setForm({ ...form, faculty: e.target.value })}
            >
              {(resources?.teachers || []).map((t) => (
                <option key={t.id} value={t.name}>{t.displayName}</option>
              ))}
            </select>
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">Venue</label>
            <select
              className="input-field"
              value={form.room}
              onChange={(e) => setForm({ ...form, room: e.target.value })}
            >
              {roomOptions.map((r) => (
                <option key={r.id} value={r.name}>{r.displayName}</option>
              ))}
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">Start</label>
            <select
              className="input-field"
              value={form.startTime}
              onChange={(e) => setForm({ ...form, startTime: e.target.value })}
            >
              <option value="10:00">10:00 AM</option>
              <option value="11:00">11:00 AM</option>
              <option value="12:00">12:00 PM</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-semibold text-slate-600 mb-1">End</label>
            <select
              className="input-field"
              value={form.endTime}
              onChange={(e) => setForm({ ...form, endTime: e.target.value })}
            >
              <option value="11:00">11:00 AM</option>
              <option value="12:00">12:00 PM</option>
              <option value="13:00">1:00 PM</option>
            </select>
          </div>
        </div>

        <div className="flex justify-end gap-2 pt-2">
          <button type="button" onClick={onClose} className="btn-secondary">Cancel</button>
          <button type="submit" disabled={saving} className="btn-primary">
            {saving && <Loader2 className="w-4 h-4 animate-spin" />}
            Validate & Add Session
          </button>
        </div>
      </form>
    </Modal>
  );
}
