/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        navy: {
          DEFAULT: '#101828',
          800: '#1D2939',
          900: '#101828',
          950: '#0B1120',
        },
        brand: {
          indigo: '#4F46E5',
          blue: '#3B82F6',
          emerald: '#10B981',
          amber: '#F59E0B',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'sans-serif'],
        mono: ['JetBrains Mono', 'ui-monospace', 'monospace'],
      },
      boxShadow: {
        card: '0 1px 3px rgba(16, 24, 40, 0.05), 0 1px 2px rgba(16, 24, 40, 0.03)',
        soft: '0 8px 30px -6px rgba(16, 24, 40, 0.08)',
        elevated: '0 20px 45px -12px rgba(16, 24, 40, 0.14)',
      },
    },
  },
  plugins: [],
};
