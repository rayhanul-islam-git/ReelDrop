import React, { useEffect, useState } from 'react';
import {
  ArrowDownToLine,
  CheckCircle2,
  Cpu,
  Download,
  FolderCheck,
  Github,
  Menu,
  Moon,
  RefreshCw,
  Share2,
  ShieldCheck,
  Sliders,
  Sparkles,
  Sun,
  Wifi,
  X,
  Zap,
} from 'lucide-react';
import { DynamicLogo } from './components/DynamicLogo';
import { Phone3DMockup } from './components/Phone3DMockup';

const GITHUB_REPO = 'https://github.com/rayhanul-islam-git/ReelDrop';
const GITHUB_RELEASES = `${GITHUB_REPO}/releases`;
const APK_LITE_URL = `${GITHUB_REPO}/releases/latest/download/ReelDrop-Lite-v1.0.0.apk`;
const APK_FULL_URL = `${GITHUB_REPO}/releases/latest/download/ReelDrop-v1.0.0.apk`;

const PLATFORMS = [
  { name: 'Facebook Reels', tag: 'Reels & Watch' },
  { name: 'Instagram', tag: 'Reels & Posts' },
  { name: 'TikTok', tag: 'No-Watermark' },
  { name: 'YouTube', tag: 'Shorts & Videos' },
  { name: 'X / Twitter', tag: 'HD Clips' },
  { name: 'Reddit', tag: 'Video + Audio' },
];

const FEATURES = [
  {
    icon: Share2,
    title: 'Zero-Touch Share Sheet',
    desc: 'Tap Share → ReelDrop from Facebook or Instagram. A transparent background receiver starts your download immediately without pulling you out of your feed.',
    accent: 'from-indigo-500 to-blue-600',
  },
  {
    icon: Sliders,
    title: 'Auto Format & Best Quality',
    desc: 'Set your preferred quality once — Best Available MP4, 1080p, 720p, 480p, or Audio MP3. Every shared link obeys your default automatically.',
    accent: 'from-blue-500 to-sky-500',
  },
  {
    icon: FolderCheck,
    title: 'Instant Android Gallery Save',
    desc: 'Uses native Android MediaStore so finished videos appear right inside your Gallery under Movies/ReelDrop with zero manual file moving.',
    accent: 'from-indigo-600 to-violet-600',
  },
  {
    icon: Cpu,
    title: 'Powered by yt-dlp + FFmpeg',
    desc: 'Runs native yt-dlp and FFmpeg directly on your phone. Merges high-bitrate video and audio streams seamlessly into clean MP4 files.',
    accent: 'from-sky-500 to-blue-600',
  },
  {
    icon: RefreshCw,
    title: 'One-Tap Engine Updater',
    desc: 'Social platforms change fast. Update the embedded yt-dlp engine right inside ReelDrop Settings with a single tap — no APK reinstall needed.',
    accent: 'from-blue-600 to-indigo-600',
  },
  {
    icon: Wifi,
    title: 'Wi-Fi Only & Queue Support',
    desc: 'Share five Reels in a row and ReelDrop queues them smoothly in the background with live progress notifications and optional Wi-Fi-only protection.',
    accent: 'from-violet-600 to-indigo-600',
  },
];

export function App() {
  const [dark, setDark] = useState<boolean>(() => {
    if (typeof window === 'undefined') return false;
    const saved = localStorage.getItem('reeldrop-theme');
    if (saved) return saved === 'dark';
    return false; // Pure White Light Mode by default as requested
  });
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  useEffect(() => {
    const root = document.documentElement;
    if (dark) {
      root.classList.add('dark');
      localStorage.setItem('reeldrop-theme', 'dark');
    } else {
      root.classList.remove('dark');
      localStorage.setItem('reeldrop-theme', 'light');
    }
  }, [dark]);

  return (
    <div className="min-h-screen bg-white text-slate-900 dark:bg-[#070B14] dark:text-slate-100 transition-colors duration-300">
      {/* Sticky Glassmorphic Navbar */}
      <header className="sticky top-0 z-50 border-b border-slate-200/80 bg-white/85 backdrop-blur-xl dark:border-slate-800/80 dark:bg-[#070B14]/85">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3.5 sm:px-6">
          <a href="#" className="focus:outline-none">
            <DynamicLogo size={38} showWordmark />
          </a>

          <nav className="hidden md:flex items-center gap-7 text-sm font-medium text-slate-600 dark:text-slate-300">
            <a href="#how-it-works" className="hover:text-indigo-600 dark:hover:text-indigo-400 transition-colors">
              How It Works
            </a>
            <a href="#features" className="hover:text-indigo-600 dark:hover:text-indigo-400 transition-colors">
              Features
            </a>
            <a href="#platforms" className="hover:text-indigo-600 dark:hover:text-indigo-400 transition-colors">
              Platforms
            </a>
            <a href="#download" className="hover:text-indigo-600 dark:hover:text-indigo-400 transition-colors">
              Download APK
            </a>
          </nav>

          <div className="flex items-center gap-2.5">
            {/* Night Mode Toggle */}
            <button
              type="button"
              onClick={() => setDark((d) => !d)}
              aria-label="Toggle Night Mode"
              className="flex h-10 w-10 items-center justify-center rounded-xl border border-slate-200 bg-slate-50 text-slate-700 hover:border-indigo-300 hover:text-indigo-600 dark:border-slate-800 dark:bg-slate-900 dark:text-slate-300 dark:hover:border-indigo-500/50 dark:hover:text-indigo-400 transition-all"
            >
              {dark ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </button>

            <a
              href={GITHUB_REPO}
              target="_blank"
              rel="noreferrer"
              className="hidden sm:inline-flex h-10 items-center gap-2 rounded-xl border border-slate-200 bg-white px-3.5 text-sm font-semibold text-slate-700 hover:border-slate-300 hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:text-slate-200 dark:hover:bg-slate-800 transition-all"
            >
              <Github className="h-4 w-4" />
              <span>GitHub</span>
            </a>

            <a
              href="#download"
              className="hidden sm:inline-flex h-10 items-center gap-2 rounded-xl bg-gradient-to-r from-indigo-600 via-blue-600 to-sky-500 px-4 text-sm font-semibold text-white shadow-md shadow-indigo-500/25 hover:brightness-110 transition-all"
            >
              <Download className="h-4 w-4" />
              <span>Get APK</span>
            </a>

            <button
              type="button"
              onClick={() => setMobileMenuOpen((v) => !v)}
              aria-label="Toggle Menu"
              className="flex md:hidden h-10 w-10 items-center justify-center rounded-xl border border-slate-200 dark:border-slate-800"
            >
              {mobileMenuOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
            </button>
          </div>
        </div>

        {/* Mobile Drawer */}
        {mobileMenuOpen && (
          <div className="md:hidden border-t border-slate-200 bg-white px-4 py-4 dark:border-slate-800 dark:bg-[#070B14]">
            <div className="flex flex-col gap-3 text-sm font-medium">
              <a href="#how-it-works" onClick={() => setMobileMenuOpen(false)} className="py-1.5">
                How It Works
              </a>
              <a href="#features" onClick={() => setMobileMenuOpen(false)} className="py-1.5">
                Features
              </a>
              <a href="#platforms" onClick={() => setMobileMenuOpen(false)} className="py-1.5">
                Platforms
              </a>
              <a href="#download" onClick={() => setMobileMenuOpen(false)} className="py-1.5">
                Download APK
              </a>
              <div className="mt-2 flex gap-2">
                <a
                  href="#download"
                  onClick={() => setMobileMenuOpen(false)}
                  className="flex-1 inline-flex items-center justify-center gap-2 rounded-xl bg-indigo-600 py-2.5 text-sm font-semibold text-white"
                >
                  <Download className="h-4 w-4" />
                  Download APK
                </a>
                <a
                  href={GITHUB_REPO}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center justify-center gap-2 rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold dark:border-slate-800"
                >
                  <Github className="h-4 w-4" />
                </a>
              </div>
            </div>
          </div>
        )}
      </header>

      {/* Hero Section — Crisp Pure White + Interactive 3D Phone Mockup */}
      <section className="relative overflow-hidden bg-grid-light">
        <div className="pointer-events-none absolute top-0 left-1/2 -translate-x-1/2 h-[420px] w-[780px] rounded-full bg-gradient-to-b from-indigo-500/12 via-blue-500/8 to-transparent blur-3xl dark:from-indigo-500/20 dark:via-blue-600/10" />

        <div className="relative mx-auto grid max-w-6xl grid-cols-1 items-center gap-12 px-4 pt-12 pb-20 sm:px-6 lg:grid-cols-12 lg:pt-16 lg:pb-24">
          {/* Left Copy */}
          <div className="lg:col-span-6 text-center lg:text-left">
            <div className="inline-flex items-center gap-2 rounded-full border border-indigo-200/80 bg-indigo-50/90 px-3.5 py-1.5 text-xs font-semibold text-indigo-700 dark:border-indigo-500/30 dark:bg-indigo-500/10 dark:text-indigo-300">
              <Sparkles className="h-3.5 w-3.5" />
              <span>v1.0.0 Native Android • Built by Rayhan</span>
            </div>

            <h1 className="mt-6 font-display text-4xl font-extrabold tracking-tight text-slate-900 sm:text-5xl lg:text-[54px] lg:leading-[1.08] dark:text-white">
              Just Share a Reel.{' '}
              <span className="bg-gradient-to-r from-indigo-600 via-blue-600 to-sky-500 bg-clip-text text-transparent">
                It Lands Straight in Your Gallery.
              </span>
            </h1>

            <p className="mt-5 text-base leading-relaxed text-slate-600 sm:text-lg dark:text-slate-300">
              No copying links. No switching apps. Share any Reel or video from{' '}
              <strong className="font-semibold text-slate-900 dark:text-white">
                Facebook, Instagram, TikTok, or YouTube
              </strong>{' '}
              to ReelDrop — it auto-downloads in your chosen quality in the background and saves
              directly to your Android Gallery.
            </p>

            {/* Primary CTAs */}
            <div className="mt-8 flex flex-col sm:flex-row items-center justify-center lg:justify-start gap-3.5">
              <a
                href={APK_LITE_URL}
                className="w-full sm:w-auto inline-flex items-center justify-center gap-2.5 rounded-2xl bg-gradient-to-r from-indigo-600 via-blue-600 to-sky-500 px-6 py-4 text-base font-bold text-white shadow-[0_14px_30px_-8px_rgba(79,70,229,0.55)] hover:brightness-110 hover:-translate-y-0.5 transition-all"
              >
                <ArrowDownToLine className="h-5 w-5" />
                <span>Lite APK (1.14 MB)</span>
              </a>
              <a
                href={APK_FULL_URL}
                className="w-full sm:w-auto inline-flex items-center justify-center gap-2.5 rounded-2xl border border-slate-200 bg-white px-6 py-4 text-base font-semibold text-slate-800 shadow-sm hover:border-indigo-300 hover:bg-slate-50 dark:border-slate-800 dark:bg-slate-900 dark:text-slate-100 dark:hover:border-indigo-500/40 transition-all"
              >
                <Download className="h-5 w-5 text-indigo-600 dark:text-indigo-400" />
                <span>Full APK (104 MB)</span>
              </a>
            </div>

            {/* Trust Micro-pills */}
            <div className="mt-7 flex flex-wrap items-center justify-center lg:justify-start gap-x-5 gap-y-2 text-xs font-medium text-slate-500 dark:text-slate-400">
              <span className="inline-flex items-center gap-1.5">
                <ShieldCheck className="h-4 w-4 text-indigo-600 dark:text-indigo-400" />
                100% Open Source
              </span>
              <span className="inline-flex items-center gap-1.5">
                <Zap className="h-4 w-4 text-blue-600 dark:text-blue-400" />
                Zero Ads & Zero Trackers
              </span>
              <span className="inline-flex items-center gap-1.5">
                <CheckCircle2 className="h-4 w-4 text-sky-500" />
                Android 7.0 – 15 Ready
              </span>
            </div>
          </div>

          {/* Right Interactive 3D Phone Mockup */}
          <div className="lg:col-span-6">
            <Phone3DMockup />
          </div>
        </div>
      </section>

      {/* Supported Platforms Strip */}
      <section
        id="platforms"
        className="border-y border-slate-200/80 bg-slate-50/70 py-10 dark:border-slate-800/80 dark:bg-slate-900/40"
      >
        <div className="mx-auto max-w-6xl px-4 sm:px-6">
          <p className="text-center text-xs font-bold uppercase tracking-widest text-slate-400 dark:text-slate-500">
            Works Everywhere You Scroll
          </p>
          <div className="mt-6 grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
            {PLATFORMS.map((p) => (
              <div
                key={p.name}
                className="rounded-2xl border border-slate-200/80 bg-white px-4 py-3.5 text-center shadow-sm hover:border-indigo-300 dark:border-slate-800 dark:bg-slate-900/80 dark:hover:border-indigo-500/40 transition-colors"
              >
                <p className="text-sm font-bold text-slate-900 dark:text-white">{p.name}</p>
                <p className="mt-0.5 text-[11px] font-medium text-slate-500 dark:text-slate-400">
                  {p.tag}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* How It Works — 3-Step Visual Flow */}
      <section id="how-it-works" className="py-20 sm:py-24">
        <div className="mx-auto max-w-6xl px-4 sm:px-6">
          <div className="mx-auto max-w-2xl text-center">
            <span className="text-xs font-bold uppercase tracking-widest text-indigo-600 dark:text-indigo-400">
              Effortless Workflow
            </span>
            <h2 className="mt-2 font-display text-3xl font-extrabold tracking-tight text-slate-900 sm:text-4xl dark:text-white">
              Three Seconds From Feed to Gallery
            </h2>
            <p className="mt-3 text-slate-600 dark:text-slate-400">
              Built so you never have to open the downloader app again after initial setup.
            </p>
          </div>

          <div className="mt-14 grid grid-cols-1 gap-6 md:grid-cols-3">
            {[
              {
                step: '01',
                title: 'Tap Share on Any Reel',
                desc: 'While watching a Reel on Facebook, Instagram, TikTok, or YouTube, tap the native Share button and select ReelDrop.',
              },
              {
                step: '02',
                title: 'Silent Background Engine',
                desc: 'ReelDrop catches the link invisibly, picks your saved default format (or Best Quality MP4), and runs yt-dlp + FFmpeg in the background.',
              },
              {
                step: '03',
                title: 'Instant Gallery Arrival',
                desc: 'A notification confirms completion and the video is immediately visible inside your Gallery under Movies/ReelDrop.',
              },
            ].map((item) => (
              <div
                key={item.step}
                className="card-3d relative rounded-3xl border border-slate-200/90 bg-white p-7 shadow-[0_12px_35px_-15px_rgba(15,23,42,0.08)] dark:border-slate-800 dark:bg-slate-900/70"
              >
                <span className="inline-flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-indigo-600 to-blue-600 font-display text-sm font-extrabold text-white shadow-md shadow-indigo-500/25">
                  {item.step}
                </span>
                <h3 className="mt-5 font-display text-xl font-bold text-slate-900 dark:text-white">
                  {item.title}
                </h3>
                <p className="mt-2.5 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
                  {item.desc}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Features Bento Grid */}
      <section
        id="features"
        className="border-t border-slate-200/80 bg-slate-50/60 py-20 sm:py-24 dark:border-slate-800/80 dark:bg-slate-900/30"
      >
        <div className="mx-auto max-w-6xl px-4 sm:px-6">
          <div className="mx-auto max-w-2xl text-center">
            <span className="text-xs font-bold uppercase tracking-widest text-indigo-600 dark:text-indigo-400">
              Engineered for Speed
            </span>
            <h2 className="mt-2 font-display text-3xl font-extrabold tracking-tight text-slate-900 sm:text-4xl dark:text-white">
              Everything You Need, Nothing in Your Way
            </h2>
          </div>

          <div className="mt-14 grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {FEATURES.map((feat) => {
              const Icon = feat.icon;
              return (
                <div
                  key={feat.title}
                  className="card-3d group rounded-3xl border border-slate-200/90 bg-white p-6 shadow-sm hover:border-indigo-300/80 hover:shadow-[0_20px_40px_-20px_rgba(79,70,229,0.25)] dark:border-slate-800 dark:bg-slate-900/80 dark:hover:border-indigo-500/40"
                >
                  <div
                    className={`inline-flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-br ${feat.accent} text-white shadow-md shadow-indigo-500/20`}
                  >
                    <Icon className="h-5 w-5" />
                  </div>
                  <h3 className="mt-5 font-display text-lg font-bold text-slate-900 dark:text-white">
                    {feat.title}
                  </h3>
                  <p className="mt-2 text-sm leading-relaxed text-slate-600 dark:text-slate-400">
                    {feat.desc}
                  </p>
                </div>
              );
            })}
          </div>
        </div>
      </section>

      {/* Download & GitHub Release Card */}
      <section id="download" className="py-20 sm:py-24">
        <div className="mx-auto max-w-5xl px-4 sm:px-6">
          <div className="relative overflow-hidden rounded-[36px] border border-slate-200/90 bg-gradient-to-br from-white via-indigo-50/40 to-blue-50/60 p-8 sm:p-12 shadow-[0_25px_70px_-25px_rgba(79,70,229,0.22)] dark:border-slate-800 dark:from-slate-900 dark:via-indigo-950/30 dark:to-slate-900">
            <div className="grid grid-cols-1 items-center gap-8 lg:grid-cols-12">
              <div className="lg:col-span-7">
                <div className="flex items-center gap-3">
                  <DynamicLogo size={46} active />
                  <div>
                    <span className="inline-block rounded-full bg-indigo-100 px-2.5 py-0.5 text-[11px] font-bold text-indigo-700 dark:bg-indigo-500/20 dark:text-indigo-300">
                      Latest GitHub Release • v1.0.0 by Rayhan
                    </span>
                    <h2 className="mt-1 font-display text-2xl sm:text-3xl font-extrabold text-slate-900 dark:text-white">
                      Download ReelDrop for Android
                    </h2>
                  </div>
                </div>

                <p className="mt-4 text-sm sm:text-base text-slate-600 dark:text-slate-300">
                  Choose the edition that fits your phone — both support instant Share-to-Gallery
                  auto-downloads and are signed & hosted on GitHub Releases.
                </p>

                <div className="mt-6 grid grid-cols-1 sm:grid-cols-2 gap-3.5">
                  {/* Lite On-Demand Edition Card */}
                  <div className="rounded-2xl border-2 border-indigo-500/80 bg-white/95 p-4 shadow-md dark:bg-slate-950/85">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-bold uppercase tracking-wider text-indigo-600 dark:text-indigo-400">
                        Lite • On-Demand
                      </span>
                      <span className="rounded-full bg-indigo-100 px-2 py-0.5 text-[11px] font-bold text-indigo-700 dark:bg-indigo-500/20 dark:text-indigo-300">
                        1.14 MB
                      </span>
                    </div>
                    <p className="mt-2 text-xs text-slate-600 dark:text-slate-400">
                      Ultra-small APK. Sets up extractor rules automatically on first launch. Best
                      for saving phone storage.
                    </p>
                    <a
                      href={APK_LITE_URL}
                      className="mt-4 w-full inline-flex items-center justify-center gap-2 rounded-xl bg-gradient-to-r from-indigo-600 via-blue-600 to-sky-500 px-4 py-2.5 text-xs font-bold text-white shadow-md shadow-indigo-500/25 hover:brightness-110 transition-all"
                    >
                      <Download className="h-3.5 w-3.5" />
                      <span>Download Lite APK</span>
                    </a>
                  </div>

                  {/* Full Offline Edition Card */}
                  <div className="rounded-2xl border border-slate-200 bg-white/90 p-4 dark:border-slate-700 dark:bg-slate-950/70">
                    <div className="flex items-center justify-between">
                      <span className="text-xs font-bold uppercase tracking-wider text-slate-700 dark:text-slate-300">
                        Full • Offline Engine
                      </span>
                      <span className="rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-bold text-slate-700 dark:bg-slate-800 dark:text-slate-300">
                        104.5 MB
                      </span>
                    </div>
                    <p className="mt-2 text-xs text-slate-600 dark:text-slate-400">
                      Full bundled yt-dlp + FFmpeg for ARM64 & ARMv7. Supports 1080p+ YouTube
                      merging & MP3 conversion.
                    </p>
                    <a
                      href={APK_FULL_URL}
                      className="mt-4 w-full inline-flex items-center justify-center gap-2 rounded-xl border border-slate-300 bg-white px-4 py-2.5 text-xs font-bold text-slate-800 hover:bg-slate-50 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-100 transition-all"
                    >
                      <Download className="h-3.5 w-3.5" />
                      <span>Download Full APK</span>
                    </a>
                  </div>
                </div>

                <div className="mt-4">
                  <a
                    href={GITHUB_RELEASES}
                    target="_blank"
                    rel="noreferrer"
                    className="inline-flex items-center gap-1.5 text-xs font-semibold text-indigo-600 hover:underline dark:text-indigo-400"
                  >
                    <Github className="h-3.5 w-3.5" />
                    <span>View all releases & source code on GitHub</span>
                  </a>
                </div>
              </div>

              <div className="lg:col-span-5 rounded-2xl border border-slate-200/80 bg-white/90 p-5 dark:border-slate-800 dark:bg-slate-950/70">
                <p className="text-xs font-bold uppercase tracking-wider text-slate-500 dark:text-slate-400">
                  Quick Install Guide
                </p>
                <ol className="mt-3 space-y-2.5 text-sm text-slate-700 dark:text-slate-300">
                  <li className="flex items-start gap-2.5">
                    <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-indigo-600 text-[11px] font-bold text-white">
                      1
                    </span>
                    <span>Tap Download APK and open the downloaded file.</span>
                  </li>
                  <li className="flex items-start gap-2.5">
                    <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-indigo-600 text-[11px] font-bold text-white">
                      2
                    </span>
                    <span>Open ReelDrop once to allow notifications and pick your default quality.</span>
                  </li>
                  <li className="flex items-start gap-2.5">
                    <span className="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-indigo-600 text-[11px] font-bold text-white">
                      3
                    </span>
                    <span>Share any Facebook, Instagram, TikTok, or YouTube Reel to ReelDrop!</span>
                  </li>
                </ol>
              </div>
            </div>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="border-t border-slate-200/80 bg-white py-10 dark:border-slate-800/80 dark:bg-[#070B14]">
        <div className="mx-auto flex max-w-6xl flex-col sm:flex-row items-center justify-between gap-4 px-4 sm:px-6">
          <DynamicLogo size={32} showWordmark />
          <p className="text-xs text-slate-500 dark:text-slate-400 text-center">
            Crafted with precision by{' '}
            <a
              href={GITHUB_REPO}
              target="_blank"
              rel="noreferrer"
              className="font-bold text-indigo-600 hover:underline dark:text-indigo-400"
            >
              Rayhan
            </a>{' '}
            • Open-source under MIT License • Powered by yt-dlp & FFmpeg
          </p>
          <div className="flex items-center gap-4 text-xs font-semibold text-slate-600 dark:text-slate-300">
            <a href={GITHUB_REPO} target="_blank" rel="noreferrer" className="hover:text-indigo-600 dark:hover:text-indigo-400">
              GitHub Repo
            </a>
            <a href={GITHUB_RELEASES} target="_blank" rel="noreferrer" className="hover:text-indigo-600 dark:hover:text-indigo-400">
              Releases
            </a>
          </div>
        </div>
      </footer>
    </div>
  );
}

export default App;
