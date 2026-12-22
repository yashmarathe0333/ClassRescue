import { Loader2 } from 'lucide-react';

export function LoadingSpinner({ label = 'Loading...' }) {
  return (
    <div className="flex flex-col items-center justify-center py-12 gap-3 text-slate-500">
      <Loader2 className="w-6 h-6 animate-spin text-indigo-600" />
      <p className="text-sm font-medium">{label}</p>
    </div>
  );
}

export function SkeletonCard() {
  return (
    <div className="card p-5 animate-pulse space-y-3">
      <div className="h-3.5 w-24 bg-slate-200 rounded" />
      <div className="h-7 w-16 bg-slate-200 rounded" />
      <div className="h-3 w-32 bg-slate-100 rounded" />
    </div>
  );
}
