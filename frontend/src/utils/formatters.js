export function formatRoomLabel(room, type) {
  if (!room) return '';
  if (/^(lab|room)/i.test(room)) return room;
  return type === 'LAB' ? room : `Room ${room}`;
}

export function formatTimeStamp(iso) {
  if (!iso) return '';
  try {
    const d = new Date(iso);
    return d.toLocaleString('en-IN', {
      day: '2-digit',
      month: 'short',
      hour: '2-digit',
      minute: '2-digit',
    });
  } catch {
    return iso;
  }
}

export function formatShortTime(hhmm) {
  if (!hhmm) return '—';
  const [hStr, mStr = '00'] = hhmm.split(':');
  const h = parseInt(hStr, 10);
  const m = parseInt(mStr, 10);
  const suffix = h >= 12 ? 'PM' : 'AM';
  const h12 = h > 12 ? h - 12 : h === 0 ? 12 : h;
  return m === 0 ? `${h12} ${suffix}` : `${h12}:${mStr} ${suffix}`;
}

export function getStatusMeta(status) {
  switch (status) {
    case 'RESOLVED':
      return { label: 'Resolved', bg: 'bg-emerald-50', text: 'text-emerald-700', border: 'border-emerald-200', dot: 'bg-emerald-500' };
    case 'PARTIALLY_RESOLVED':
      return { label: 'Partially Resolved', bg: 'bg-amber-50', text: 'text-amber-700', border: 'border-amber-200', dot: 'bg-amber-500' };
    case 'UNRESOLVED':
      return { label: 'Unresolved', bg: 'bg-red-50', text: 'text-red-700', border: 'border-red-200', dot: 'bg-red-500' };
    case 'NEEDS_CLARIFICATION':
      return { label: 'Clarification Needed', bg: 'bg-amber-50', text: 'text-amber-700', border: 'border-amber-200', dot: 'bg-amber-500' };
    case 'NO_IMPACT':
      return { label: 'No Impact', bg: 'bg-slate-100', text: 'text-slate-700', border: 'border-slate-200', dot: 'bg-slate-400' };
    case 'MODIFIED':
      return { label: 'Changed', bg: 'bg-blue-50', text: 'text-blue-700', border: 'border-blue-200', dot: 'bg-blue-500' };
    case 'AFFECTED':
      return { label: 'Affected', bg: 'bg-amber-50', text: 'text-amber-700', border: 'border-amber-200', dot: 'bg-amber-500' };
    default:
      return { label: 'Normal', bg: 'bg-slate-50', text: 'text-slate-600', border: 'border-slate-200', dot: 'bg-slate-400' };
  }
}

export function classNames(...classes) {
  return classes.filter(Boolean).join(' ');
}
