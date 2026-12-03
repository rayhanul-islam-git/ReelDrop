import React, { useEffect, useRef, useState } from 'react';
import {
  CheckCircle2,
  Download,
  Heart,
  Image as ImageIcon,
  MessageCircle,
  Play,
  Share2,
  Sparkles,
  Wifi,
} from 'lucide-react';
import { DynamicLogo } from './DynamicLogo';

type DemoStage = 'reel' | 'share' | 'downloading' | 'saved';

const QUALITIES = ['Best MP4', '1080p', '720p', 'MP3'] as const;

export const Phone3DMockup: React.FC = () => {
  const containerRef = useRef<HTMLDivElement>(null);
  const [tilt, setTilt] = useState({ rx: 6, ry: -12 });
  const [stage, setStage] = useState<DemoStage>('reel');
  const [progress, setProgress] = useState(0);
  const [selectedQuality, setSelectedQuality] = useState<(typeof QUALITIES)[number]>('Best MP4');
  const [autoPlay, setAutoPlay] = useState(true);

  // Automatic smooth showcase cycle
  useEffect(() => {
    if (!autoPlay) return;
    let timer: number;

    if (stage === 'reel') {
      timer = window.setTimeout(() => setStage('share'), 2200);
    } else if (stage === 'share') {
      timer = window.setTimeout(() => {
        setProgress(0);
        setStage('downloading');
      }, 2200);
    } else if (stage === 'downloading') {
      const interval = window.setInterval(() => {
        setProgress((prev) => {
          if (prev >= 100) {
            window.clearInterval(interval);
            setStage('saved');
            return 100;
          }
          return prev + 10;
        });
      }, 170);
      return () => window.clearInterval(interval);
    } else if (stage === 'saved') {
      timer = window.setTimeout(() => setStage('reel'), 3200);
    }

    return () => window.clearTimeout(timer);
  }, [stage, autoPlay]);

  const handleMouseMove = (e: React.MouseEvent<HTMLDivElement>) => {
    const rect = containerRef.current?.getBoundingClientRect();
    if (!rect) return;
    const x = (e.clientX - rect.left) / rect.width - 0.5;
    const y = (e.clientY - rect.top) / rect.height - 0.5;
    setTilt({
      rx: -y * 18,
      ry: x * 22,
    });
  };

  const handleMouseLeave = () => {
    setTilt({ rx: 6, ry: -12 });
  };

  const triggerManualShare = () => {
    setAutoPlay(true);
    setProgress(0);
    setStage('share');
  };

  return (
    <div
      ref={containerRef}
      onMouseMove={handleMouseMove}
      onMouseLeave={handleMouseLeave}
      className="stage-3d relative mx-auto flex flex-col items-center justify-center py-6 select-none"
    >
      {/* Ambient 3D Halo */}
      <div className="pointer-events-none absolute -inset-6 rounded-full bg-gradient-to-tr from-indigo-500/20 via-blue-500/15 to-sky-400/20 blur-3xl dark:from-indigo-500/25 dark:via-blue-600/20 dark:to-sky-500/15" />

      {/* 3D Tiltable Phone Body */}
      <div
        className="phone-3d relative w-[290px] sm:w-[312px]"
        style={{
          transform: `rotateX(${tilt.rx}deg) rotateY(${tilt.ry}deg)`,
        }}
      >
        {/* Floating 3D Badge Top-Left */}
        <div className="layer-z-50 hidden sm:flex absolute -left-14 top-14 z-30 items-center gap-2.5 rounded-2xl border border-slate-200/90 bg-white/95 px-3.5 py-2.5 shadow-[0_18px_40px_rgba(15,23,42,0.12)] backdrop-blur-md dark:border-slate-700/80 dark:bg-slate-900/95">
          <div className="flex h-8 w-8 items-center justify-center rounded-xl bg-indigo-50 text-indigo-600 dark:bg-indigo-500/20 dark:text-indigo-400">
            <Sparkles className="h-4 w-4" />
          </div>
          <div>
            <p className="text-[11px] font-bold text-slate-900 dark:text-white">Zero-Touch</p>
            <p className="text-[10px] text-slate-500 dark:text-slate-400">Never leave FB / IG</p>
          </div>
        </div>

        {/* Floating 3D Badge Bottom-Right */}
        <div
          className={`layer-z-50 hidden sm:flex absolute -right-14 bottom-20 z-30 items-center gap-2.5 rounded-2xl border px-3.5 py-2.5 shadow-[0_18px_40px_rgba(79,70,229,0.2)] backdrop-blur-md transition-all duration-500 ${
            stage === 'saved'
              ? 'scale-105 border-emerald-300/90 bg-white/95 dark:border-emerald-500/40 dark:bg-slate-900/95'
              : 'border-slate-200/90 bg-white/95 dark:border-slate-700/80 dark:bg-slate-900/95'
          }`}
        >
          <div
            className={`flex h-8 w-8 items-center justify-center rounded-xl ${
              stage === 'saved'
                ? 'bg-emerald-50 text-emerald-600 dark:bg-emerald-500/20 dark:text-emerald-400'
                : 'bg-blue-50 text-blue-600 dark:bg-blue-500/20 dark:text-blue-400'
            }`}
          >
            {stage === 'saved' ? (
              <CheckCircle2 className="h-4 w-4" />
            ) : (
              <ImageIcon className="h-4 w-4" />
            )}
          </div>
          <div>
            <p className="text-[11px] font-bold text-slate-900 dark:text-white">
              {stage === 'saved' ? 'Saved to Gallery!' : 'Movies / ReelDrop'}
            </p>
            <p className="text-[10px] text-slate-500 dark:text-slate-400">
              {selectedQuality} • Auto-Indexed
            </p>
          </div>
        </div>

        {/* Metallic Phone Chassis */}
        <div className="relative rounded-[44px] border-[7px] border-slate-900 bg-slate-950 p-1.5 shadow-[0_32px_70px_-15px_rgba(15,23,42,0.45),0_0_0_1px_rgba(255,255,255,0.15)_inset] dark:border-slate-700">
          {/* Side hardware buttons */}
          <div className="absolute -right-[10px] top-28 h-14 w-[3px] rounded-r bg-slate-700" />
          <div className="absolute -left-[10px] top-24 h-9 w-[3px] rounded-l bg-slate-700" />
          <div className="absolute -left-[10px] top-36 h-12 w-[3px] rounded-l bg-slate-700" />

          {/* Phone Screen */}
          <div className="relative h-[560px] w-full overflow-hidden rounded-[36px] bg-slate-900 text-white">
            {/* Status Bar */}
            <div className="relative z-20 flex items-center justify-between px-5 pt-3 pb-2 text-[11px] font-medium text-white/90">
              <span>10:24</span>
              <div className="h-4 w-16 rounded-full bg-black/80" />
              <div className="flex items-center gap-1.5">
                <Wifi className="h-3 w-3" />
                <span>5G</span>
              </div>
            </div>

            {/* Background Reel Video Canvas */}
            <div className="absolute inset-0 bg-gradient-to-br from-indigo-950 via-slate-900 to-blue-950">
              <div className="absolute inset-0 opacity-45 bg-[radial-gradient(circle_at_30%_30%,#4F46E5,transparent_55%),radial-gradient(circle_at_80%_75%,#0EA5E9,transparent_50%)]" />
              {/* Center Play Pulse */}
              <div className="flex h-full flex-col items-center justify-center pb-16">
                <div className="flex h-16 w-16 items-center justify-center rounded-full border border-white/25 bg-white/10 backdrop-blur-md">
                  <Play className="ml-1 h-7 w-7 fill-white text-white" />
                </div>
                <span className="mt-3 rounded-full bg-black/35 px-3 py-1 text-[11px] font-medium text-white/85 backdrop-blur-sm">
                  Facebook Reels • 1080p HD
                </span>
              </div>
            </div>

            {/* Live Notification Banner (Downloading / Saved) */}
            {(stage === 'downloading' || stage === 'saved') && (
              <div className="absolute left-3 right-3 top-11 z-30 rounded-2xl border border-white/15 bg-white/95 p-3 text-slate-900 shadow-2xl backdrop-blur-xl dark:bg-slate-900/95 dark:text-white animate-in">
                <div className="flex items-center gap-2.5">
                  <DynamicLogo size={28} active={stage === 'downloading'} />
                  <div className="min-w-0 flex-1">
                    <div className="flex items-center justify-between">
                      <p className="text-[11px] font-bold">
                        {stage === 'downloading'
                          ? 'ReelDrop • Downloading'
                          : 'Saved to Gallery!'}
                      </p>
                      <span className="text-[10px] font-semibold text-indigo-600 dark:text-indigo-400">
                        {stage === 'downloading' ? `${progress}%` : selectedQuality}
                      </span>
                    </div>
                    <p className="truncate text-[10px] text-slate-500 dark:text-slate-400">
                      {stage === 'downloading'
                        ? `Auto-saving to Movies/ReelDrop (${selectedQuality})`
                        : 'Movies/ReelDrop/Reel_1080p.mp4 • Tap to view'}
                    </p>
                  </div>
                </div>
                {stage === 'downloading' && (
                  <div className="mt-2 h-1.5 w-full overflow-hidden rounded-full bg-slate-200 dark:bg-slate-700">
                    <div
                      className="h-full rounded-full bg-gradient-to-r from-indigo-600 via-blue-600 to-sky-500 transition-all duration-150"
                      style={{ width: `${progress}%` }}
                    />
                  </div>
                )}
              </div>
            )}

            {/* Reel Action Rail (Right Side) */}
            <div className="absolute right-3 bottom-24 z-20 flex flex-col items-center gap-4">
              <div className="flex flex-col items-center">
                <div className="flex h-10 w-10 items-center justify-center rounded-full bg-black/35 backdrop-blur-md">
                  <Heart className="h-5 w-5 text-white" />
                </div>
                <span className="mt-1 text-[10px] font-medium">24.8K</span>
              </div>
              <div className="flex flex-col items-center">
                <div className="flex h-10 w-10 items-center justify-center rounded-full bg-black/35 backdrop-blur-md">
                  <MessageCircle className="h-5 w-5 text-white" />
                </div>
                <span className="mt-1 text-[10px] font-medium">412</span>
              </div>
              <button
                type="button"
                onClick={triggerManualShare}
                className="flex flex-col items-center group"
                title="Tap to simulate Share"
              >
                <div
                  className={`flex h-11 w-11 items-center justify-center rounded-full transition-all ${
                    stage === 'reel'
                      ? 'bg-indigo-600 ring-4 ring-indigo-400/40 scale-110'
                      : 'bg-black/40 backdrop-blur-md'
                  }`}
                >
                  <Share2 className="h-5 w-5 text-white" />
                </div>
                <span className="mt-1 text-[10px] font-bold text-indigo-300">Share</span>
              </button>
            </div>

            {/* Bottom Reel Caption */}
            <div className="absolute bottom-6 left-4 right-16 z-20">
              <p className="text-xs font-bold text-white">@creative.reels</p>
              <p className="mt-1 line-clamp-2 text-[11px] text-white/80">
                Tap Share → ReelDrop and keep scrolling. Auto-saved to Gallery!
              </p>
            </div>

            {/* Android Native Share Sheet Overlay */}
            <div
              className={`absolute inset-x-0 bottom-0 z-30 rounded-t-[28px] bg-white p-4 text-slate-900 shadow-[0_-10px_40px_rgba(0,0,0,0.4)] transition-transform duration-500 dark:bg-slate-900 dark:text-white ${
                stage === 'share' ? 'translate-y-0' : 'translate-y-full'
              }`}
            >
              <div className="mx-auto mb-3 h-1 w-10 rounded-full bg-slate-300 dark:bg-slate-700" />
              <p className="text-xs font-bold text-slate-500 dark:text-slate-400">
                Share Reel to...
              </p>
              <div className="mt-3 grid grid-cols-4 gap-2 text-center">
                <button
                  type="button"
                  onClick={() => {
                    setProgress(0);
                    setStage('downloading');
                  }}
                  className="flex flex-col items-center rounded-2xl bg-indigo-50 p-2 ring-2 ring-indigo-500 dark:bg-indigo-500/20"
                >
                  <DynamicLogo size={36} active />
                  <span className="mt-1.5 text-[10px] font-bold text-indigo-700 dark:text-indigo-300">
                    ReelDrop
                  </span>
                </button>
                {['WhatsApp', 'Messenger', 'Copy'].map((label) => (
                  <div
                    key={label}
                    className="flex flex-col items-center justify-center rounded-2xl p-2 opacity-55"
                  >
                    <div className="flex h-9 w-9 items-center justify-center rounded-full bg-slate-200 text-xs font-bold text-slate-600 dark:bg-slate-800 dark:text-slate-300">
                      {label[0]}
                    </div>
                    <span className="mt-1.5 text-[10px] font-medium text-slate-500 dark:text-slate-400">
                      {label}
                    </span>
                  </div>
                ))}
              </div>
            </div>

            {/* Subtle Toast Pill on Downloading */}
            {stage === 'downloading' && (
              <div className="absolute bottom-5 left-1/2 z-30 -translate-x-1/2 whitespace-nowrap rounded-full bg-slate-950/90 px-3.5 py-1.5 text-[10px] font-medium text-white shadow-lg border border-white/10">
                ReelDrop: Downloading ({selectedQuality})...
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Interactive Quality Preset Switcher under the 3D Phone */}
      <div className="mt-6 flex flex-wrap items-center justify-center gap-2">
        <span className="text-xs font-medium text-slate-500 dark:text-slate-400">
          Auto Preset:
        </span>
        {QUALITIES.map((q) => (
          <button
            key={q}
            type="button"
            onClick={() => setSelectedQuality(q)}
            className={`rounded-full px-3 py-1 text-xs font-semibold transition-all ${
              selectedQuality === q
                ? 'bg-indigo-600 text-white shadow-sm shadow-indigo-500/30'
                : 'bg-slate-100 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300 dark:hover:bg-slate-700'
            }`}
          >
            {q}
          </button>
        ))}
        <button
          type="button"
          onClick={triggerManualShare}
          className="inline-flex items-center gap-1 rounded-full border border-indigo-200 bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700 hover:bg-indigo-100 dark:border-indigo-500/30 dark:bg-indigo-500/15 dark:text-indigo-300"
        >
          <Download className="h-3 w-3" />
          Replay 3D Flow
        </button>
      </div>
    </div>
  );
};
