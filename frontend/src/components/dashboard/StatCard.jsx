import { motion } from 'framer-motion';

export function StatCard({ label, value, helper, icon: Icon, accent = 'indigo', delay = 0 }) {
  const accentMap = {
    indigo: 'bg-indigo-50 text-indigo-600 border-indigo-100',
    blue: 'bg-blue-50 text-blue-600 border-blue-100',
    emerald: 'bg-emerald-50 text-emerald-600 border-emerald-100',
    amber: 'bg-amber-50 text-amber-600 border-amber-100',
    navy: 'bg-slate-100 text-[#101828] border-slate-200',
    red: 'bg-red-50 text-red-600 border-red-100',
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.25, delay }}
      className="card-hover p-5 flex items-start justify-between gap-3"
    >
      <div className="min-w-0">
        <p className="text-xs font-medium text-slate-500 uppercase tracking-wider">{label}</p>
        <p className="text-2xl sm:text-3xl font-bold text-[#101828] mt-1.5 tracking-tight">
          {value}
        </p>
        {helper && <p className="text-xs text-slate-500 mt-1.5 truncate">{helper}</p>}
      </div>
      {Icon && (
        <div className={`w-10 h-10 rounded-xl border flex items-center justify-center shrink-0 ${accentMap[accent] || accentMap.indigo}`}>
          <Icon className="w-5 h-5" />
        </div>
      )}
    </motion.div>
  );
}
