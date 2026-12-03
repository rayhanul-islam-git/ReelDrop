import React from 'react';

interface DynamicLogoProps {
  size?: number;
  active?: boolean;
  showWordmark?: boolean;
  className?: string;
}

export const DynamicLogo: React.FC<DynamicLogoProps> = ({
  size = 40,
  active = false,
  showWordmark = false,
  className = '',
}) => {
  return (
    <div className={`inline-flex items-center gap-2.5 group select-none ${className}`}>
      <div
        className="relative flex items-center justify-center"
        style={{ width: size, height: size }}
      >
        {/* Dynamic animated outer pulse ring */}
        <span
          className={`absolute inset-0 rounded-full bg-gradient-to-tr from-indigo-600/35 via-blue-500/25 to-sky-400/35 blur-[4px] transition-transform duration-500 group-hover:scale-115 ${
            active ? 'animate-ping opacity-75' : 'animate-pulse-ring'
          }`}
        />

        <svg
          viewBox="0 0 120 120"
          width={size}
          height={size}
          fill="none"
          className="relative z-10 drop-shadow-[0_6px_14px_rgba(79,70,229,0.32)] transition-transform duration-300 group-hover:scale-105 group-hover:-rotate-3"
          aria-label="ReelDrop Logo"
        >
          <defs>
            <linearGradient id="reeldrop-main-grad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stopColor="#4F46E5" />
              <stop offset="55%" stopColor="#2563EB" />
              <stop offset="100%" stopColor="#0EA5E9" />
            </linearGradient>
            <linearGradient id="reeldrop-ring-grad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stopColor="#818CF8" stopOpacity="0.65" />
              <stop offset="100%" stopColor="#38BDF8" stopOpacity="0.2" />
            </linearGradient>
          </defs>

          <circle
            cx="60"
            cy="60"
            r="54"
            stroke="url(#reeldrop-ring-grad)"
            strokeWidth="4"
          />
          <circle cx="60" cy="60" r="46" fill="url(#reeldrop-main-grad)" />

          {/* Droplet silhouette */}
          <path
            d="M60 28 C60 28 38 52 38 66.5 C38 78.9 47.85 89 60 89 C72.15 89 82 78.9 82 66.5 C82 52 60 28 60 28 Z"
            fill="#FFFFFF"
          />
          {/* Inner play triangle */}
          <path
            d="M53.5 56 L71 66.2 L53.5 76.4 Z"
            fill="#4F46E5"
            className="transition-transform duration-300 origin-center group-hover:translate-x-[1.5px]"
          />
          {/* Specular drop highlight */}
          <circle cx="60" cy="39" r="2.8" fill="#93C5FD" />
        </svg>
      </div>

      {showWordmark && (
        <span className="font-display text-xl font-extrabold tracking-tight text-slate-900 dark:text-white">
          Reel
          <span className="bg-gradient-to-r from-indigo-600 via-blue-600 to-sky-500 bg-clip-text text-transparent">
            Drop
          </span>
        </span>
      )}
    </div>
  );
};
