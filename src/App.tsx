import { useEffect, useMemo, useRef, useState } from 'react';
import {
  Bell,
  BellOff,
  BellRing,
  BookOpen,
  CheckCircle2,
  Compass,
  Download,
  Hand,
  Home,
  MapPin,
  Play,
  RefreshCw,
  Search,
  Settings,
  Square,
  Upload,
  Volume2,
  WifiOff,
  X,
} from 'lucide-react';
import {
  ADHAN_SOUNDS,
  calculateQiblaBearing,
  DAILY_DUAS,
  GREGORIAN_MONTHS_TR,
  HIJRI_HOLIDAYS,
  HIJRI_MONTHS_TR,
  normalizeTrForApi,
  PRAYER_META,
  PrayerKey,
  PrayerTimesRecord,
  ProvinceItem,
  TURKEY_PROVINCES,
  ZIKIR_LIST,
} from './data/islamicData';
import { usePWAInstall } from './hooks/usePWAInstall';
import { useOnlineStatus } from './hooks/useOnlineStatus';
import {
  clearCustomAudioFile,
  loadCustomAudioFile,
  saveCustomAudioFile,
} from './utils/audioStorage';
import {
  closeAdhanNotifications,
  getNotificationStatus,
  PhoneNotificationStatus,
  requestNotificationPermission,
  sendPhoneNotification,
} from './utils/notifications';

const STORAGE_KEYS = {
  LOCATION: 'ezan_vakti_location_v1',
  CACHE: 'ezan_vakti_times_cache_v1',
  ALARMS: 'ezan_vakti_alarms_v1',
  SOUND: 'ezan_vakti_sound_v2',
  TASBIH: 'ezan_vakti_tasbih_v1',
  LAST_PLAYED: 'ezan_vakti_last_played_v1',
};

type AppTab = 'home' | 'qibla' | 'tasbih' | 'duas' | 'settings';

export default function App() {
  const [activeTab, setActiveTab] = useState<AppTab>('home');
  const [now, setNow] = useState<Date>(() => new Date());
  const isOnline = useOnlineStatus();
  const { isInstallable, isInstalled, isIOS, install } = usePWAInstall();
  const [showIOSInstallModal, setShowIOSInstallModal] = useState(false);

  // Notification permission state
  const [notifStatus, setNotifStatus] = useState<PhoneNotificationStatus>(() =>
    getNotificationStatus()
  );

  // Selected province & district (persisted)
  const [selectedProvince, setSelectedProvince] = useState<ProvinceItem>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.LOCATION);
      if (saved) {
        const parsed = JSON.parse(saved);
        const found = TURKEY_PROVINCES.find((p) => p.name === parsed.province);
        if (found) return found;
      }
    } catch {
      // ignore
    }
    return TURKEY_PROVINCES.find((p) => p.name === 'İstanbul') || TURKEY_PROVINCES[0];
  });

  const [selectedDistrict, setSelectedDistrict] = useState<string>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.LOCATION);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (parsed.district) return parsed.district;
      }
    } catch {
      // ignore
    }
    return 'Fatih';
  });

  // City picker modal
  const [cityPickerOpen, setCityPickerOpen] = useState(false);
  const [pickerProvince, setPickerProvince] = useState<ProvinceItem | null>(null);
  const [citySearch, setCitySearch] = useState('');

  // Prayer times & cache
  const [prayerTimes, setPrayerTimes] = useState<PrayerTimesRecord | null>(() => {
    try {
      const cached = localStorage.getItem(STORAGE_KEYS.CACHE);
      return cached ? (JSON.parse(cached) as PrayerTimesRecord) : null;
    } catch {
      return null;
    }
  });
  const [loadingTimes, setLoadingTimes] = useState(false);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  // Per-prayer toggles
  const [alarms, setAlarms] = useState<Record<PrayerKey, boolean>>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.ALARMS);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return {
      sabah: true,
      gunes: false,
      ogle: true,
      ikindi: true,
      aksam: true,
      yatsi: true,
    };
  });

  // Sound settings & active playback
  const [soundId, setSoundId] = useState<string>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.SOUND);
      if (saved) return JSON.parse(saved).soundId || 'gercek_ezan';
    } catch {
      // ignore
    }
    return 'gercek_ezan';
  });
  const [volume, setVolume] = useState<number>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.SOUND);
      if (saved) return JSON.parse(saved).volume ?? 0.85;
    } catch {
      // ignore
    }
    return 0.85;
  });
  const [customAudioUrl, setCustomAudioUrl] = useState<string | null>(null);
  const [customAudioName, setCustomAudioName] = useState<string>('');
  const [playingTitle, setPlayingTitle] = useState<string | null>(null);
  const audioRef = useRef<HTMLAudioElement | null>(null);

  // Tasbih state
  const [tasbih, setTasbih] = useState<{ count: number; target: number; zikirIndex: number }>(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.TASBIH);
      if (saved) return JSON.parse(saved);
    } catch {
      // ignore
    }
    return { count: 0, target: 33, zikirIndex: 0 };
  });

  // Duas / Hijri tab
  const [duasSubTab, setDuasSubTab] = useState<'duas' | 'hijri'>('duas');

  // Hardware compass heading for Qibla
  const [deviceHeading, setDeviceHeading] = useState<number | null>(null);
  const [needsCompassPermission, setNeedsCompassPermission] = useState(false);

  // 1-second clock ticker
  useEffect(() => {
    const timer = window.setInterval(() => setNow(new Date()), 1000);
    return () => window.clearInterval(timer);
  }, []);

  // Persist user choices
  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEYS.LOCATION,
        JSON.stringify({ province: selectedProvince.name, district: selectedDistrict })
      );
    } catch {
      // ignore
    }
  }, [selectedProvince, selectedDistrict]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.ALARMS, JSON.stringify(alarms));
    } catch {
      // ignore
    }
  }, [alarms]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.SOUND, JSON.stringify({ soundId, volume }));
    } catch {
      // ignore
    }
    if (audioRef.current) {
      audioRef.current.volume = volume;
    }
  }, [soundId, volume]);

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEYS.TASBIH, JSON.stringify(tasbih));
    } catch {
      // ignore
    }
  }, [tasbih]);

  const stopAdhanAudio = () => {
    if (audioRef.current) {
      audioRef.current.pause();
      audioRef.current.currentTime = 0;
    }
    setPlayingTitle(null);
    void closeAdhanNotifications();
  };

  const playAdhanAudio = (label: string) => {
    if (audioRef.current) {
      audioRef.current.pause();
      audioRef.current.currentTime = 0;
    }
    const chosenSrc =
      soundId === 'custom' && customAudioUrl
        ? customAudioUrl
        : (ADHAN_SOUNDS.find((s) => s.id === soundId) || ADHAN_SOUNDS[0]).src;

    const audio = new Audio(chosenSrc);
    audio.volume = volume;
    audio.onended = () => {
      setPlayingTitle(null);
      void closeAdhanNotifications();
    };
    audio.onerror = () => {
      setPlayingTitle(null);
      setStatusMessage('Seçilen ses dosyası bu tarayıcıda açılamadı. Lütfen MP3 veya M4A dosyası seçin.');
      void closeAdhanNotifications();
    };
    audioRef.current = audio;

    audio
      .play()
      .then(() => {
        setPlayingTitle(label);
        if ('mediaSession' in navigator) {
          try {
            navigator.mediaSession.metadata = new MediaMetadata({
              title: label,
              artist: 'EZAN VAKTİ',
              album: `${selectedProvince.name} · ${selectedDistrict}`,
            });
            navigator.mediaSession.setActionHandler('pause', stopAdhanAudio);
            navigator.mediaSession.setActionHandler('stop', stopAdhanAudio);
          } catch {
            // ignore unsupported mediaSession actions
          }
        }
      })
      .catch(() => {
        setPlayingTitle(null);
      });
  };

  // Load permanently saved custom MP3 from IndexedDB on startup
  useEffect(() => {
    let activeUrl: string | null = null;
    void loadCustomAudioFile().then((stored) => {
      if (stored) {
        activeUrl = URL.createObjectURL(stored.blob);
        setCustomAudioUrl(activeUrl);
        setCustomAudioName(stored.name);
      }
    });
    return () => {
      if (activeUrl) URL.revokeObjectURL(activeUrl);
      if (audioRef.current) audioRef.current.pause();
    };
  }, []);

  // Listen for "Ezanı Kapat" clicks from phone notification shade (SW postMessage + BroadcastChannel)
  useEffect(() => {
    const onSwMessage = (event: MessageEvent) => {
      if (event.data && event.data.type === 'STOP_ADHAN') {
        stopAdhanAudio();
      }
    };

    const onWindowStop = () => stopAdhanAudio();

    if ('serviceWorker' in navigator) {
      navigator.serviceWorker.addEventListener('message', onSwMessage);
    }
    window.addEventListener('ezan-stop-requested', onWindowStop);

    let channel: BroadcastChannel | null = null;
    if (typeof BroadcastChannel !== 'undefined') {
      channel = new BroadcastChannel('ezan-vakti-control');
      channel.onmessage = (event) => {
        if (event.data && event.data.type === 'STOP_ADHAN') {
          stopAdhanAudio();
        }
      };
    }

    return () => {
      if ('serviceWorker' in navigator) {
        navigator.serviceWorker.removeEventListener('message', onSwMessage);
      }
      window.removeEventListener('ezan-stop-requested', onWindowStop);
      if (channel) channel.close();
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  // Fetch AlAdhan prayer times (method=13 Diyanet)
  const fetchAlAdhanTimes = async (prov: ProvinceItem, dist: string, force = false) => {
    const todayKey = new Date().toISOString().slice(0, 10);
    if (
      !force &&
      prayerTimes &&
      prayerTimes.dateKey === todayKey &&
      prayerTimes.province === prov.name &&
      prayerTimes.district === dist
    ) {
      return;
    }

    setLoadingTimes(true);
    setStatusMessage(null);

    const queries = Array.from(
      new Set([
        ...(dist !== 'Merkez' ? [`${dist}, ${prov.name}`] : []),
        prov.name,
        normalizeTrForApi(prov.name),
      ])
    );

    for (const q of queries) {
      try {
        const url = `https://api.aladhan.com/v1/timingsByCity?city=${encodeURIComponent(
          q
        )}&country=Turkey&method=13`;
        const res = await fetch(url);
        if (!res.ok) continue;
        const json = await res.json();
        const data = json?.data;
        if (json?.code === 200 && data?.timings) {
          const gMonth =
            GREGORIAN_MONTHS_TR[data.date.gregorian.month.number] || data.date.gregorian.month.en;
          const hMonth = HIJRI_MONTHS_TR[data.date.hijri.month.number] || data.date.hijri.month.en;

          const record: PrayerTimesRecord = {
            dateKey: todayKey,
            gregorianReadable: `${data.date.gregorian.day} ${gMonth} ${data.date.gregorian.year}`,
            hijriReadable: `${data.date.hijri.day} ${hMonth} ${data.date.hijri.year}`,
            province: prov.name,
            district: dist,
            sabah: String(data.timings.Fajr).slice(0, 5),
            gunes: String(data.timings.Sunrise).slice(0, 5),
            ogle: String(data.timings.Dhuhr).slice(0, 5),
            ikindi: String(data.timings.Asr).slice(0, 5),
            aksam: String(data.timings.Maghrib).slice(0, 5),
            yatsi: String(data.timings.Isha).slice(0, 5),
          };
          setPrayerTimes(record);
          try {
            localStorage.setItem(STORAGE_KEYS.CACHE, JSON.stringify(record));
          } catch {
            // ignore
          }
          setLoadingTimes(false);
          return;
        }
      } catch {
        // continue to fallback
      }
    }

    setLoadingTimes(false);
    setStatusMessage(
      prayerTimes
        ? 'İnternet bağlantısı yok. Kayıtlı vakitler gösteriliyor.'
        : 'Vakitler alınamadı. İnternetinizi kontrol edip tekrar deneyin.'
    );
  };

  useEffect(() => {
    fetchAlAdhanTimes(selectedProvince, selectedDistrict, false);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [selectedProvince, selectedDistrict]);

  // Automatic ezan & phone notification check every second
  useEffect(() => {
    if (!prayerTimes) return;
    const todayKey = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(
      now.getDate()
    ).padStart(2, '0')}`;
    const currentHHmm = `${String(now.getHours()).padStart(2, '0')}:${String(
      now.getMinutes()
    ).padStart(2, '0')}`;

    for (const item of PRAYER_META) {
      if (!item.hasAlarm || !alarms[item.key]) continue;
      if (prayerTimes[item.key] === currentHHmm) {
        const uniqueKey = `${todayKey}_${item.key}`;
        let alreadyPlayed = false;
        try {
          alreadyPlayed = localStorage.getItem(STORAGE_KEYS.LAST_PLAYED) === uniqueKey;
        } catch {
          alreadyPlayed = false;
        }
        if (!alreadyPlayed) {
          try {
            localStorage.setItem(STORAGE_KEYS.LAST_PLAYED, uniqueKey);
          } catch {
            // ignore
          }
          void sendPhoneNotification(
            `${item.label} Ezanı Vakti · ${currentHHmm}`,
            `${selectedProvince.name} (${selectedDistrict}) için ${item.label.toLowerCase()} namazı vakti girdi.`,
            `ezan-${uniqueKey}`
          );
          playAdhanAudio(`${item.label} Ezanı (${currentHHmm})`);
        }
        break;
      }
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [now, prayerTimes, alarms, selectedProvince, selectedDistrict]);

  // Device orientation listener for Qibla screen
  useEffect(() => {
    if (activeTab !== 'qibla' || typeof window === 'undefined') return;

    const handleOrientation = (event: DeviceOrientationEvent) => {
      const iosHeading = (event as DeviceOrientationEvent & { webkitCompassHeading?: number })
        .webkitCompassHeading;
      if (typeof iosHeading === 'number' && !Number.isNaN(iosHeading)) {
        setDeviceHeading(iosHeading);
      } else if (typeof event.alpha === 'number') {
        setDeviceHeading((360 - event.alpha) % 360);
      }
    };

    const DeviceOrientationCtor = window.DeviceOrientationEvent as unknown as {
      requestPermission?: () => Promise<'granted' | 'denied'>;
    };

    if (DeviceOrientationCtor && typeof DeviceOrientationCtor.requestPermission === 'function') {
      setNeedsCompassPermission(true);
    } else {
      window.addEventListener('deviceorientationabsolute', handleOrientation as EventListener);
      window.addEventListener('deviceorientation', handleOrientation);
    }

    return () => {
      window.removeEventListener('deviceorientationabsolute', handleOrientation as EventListener);
      window.removeEventListener('deviceorientation', handleOrientation);
    };
  }, [activeTab]);

  const enableIOSCompass = async () => {
    const DeviceOrientationCtor = window.DeviceOrientationEvent as unknown as {
      requestPermission?: () => Promise<'granted' | 'denied'>;
    };
    if (DeviceOrientationCtor?.requestPermission) {
      try {
        const res = await DeviceOrientationCtor.requestPermission();
        if (res === 'granted') {
          setNeedsCompassPermission(false);
          window.addEventListener('deviceorientation', (event) => {
            const iosHeading = (event as DeviceOrientationEvent & { webkitCompassHeading?: number })
              .webkitCompassHeading;
            if (typeof iosHeading === 'number') setDeviceHeading(iosHeading);
          });
        }
      } catch {
        // ignore
      }
    }
  };

  // Compute active prayer + countdown
  const prayerStatus = useMemo(() => {
    if (!prayerTimes) {
      return {
        activeKey: null as PrayerKey | null,
        nextLabel: 'Sabah',
        nextTime: '--:--',
        countdown: '--:--:--',
      };
    }

    const baseDate = new Date(now);
    const entries = PRAYER_META.map((item) => {
      const [hh, mm] = prayerTimes[item.key].split(':').map(Number);
      const d = new Date(baseDate);
      d.setHours(hh || 0, mm || 0, 0, 0);
      return { ...item, date: d, timeStr: prayerTimes[item.key] };
    });

    let activeKey: PrayerKey | null = null;
    let nextEntry = entries[0];
    let foundNext = false;

    for (const item of entries) {
      if (item.date.getTime() <= now.getTime()) {
        activeKey = item.key;
      } else {
        nextEntry = item;
        foundNext = true;
        break;
      }
    }

    if (!foundNext) {
      activeKey = 'yatsi';
      const tomorrowSabah = new Date(entries[0].date);
      tomorrowSabah.setDate(tomorrowSabah.getDate() + 1);
      nextEntry = { ...entries[0], date: tomorrowSabah };
    }

    const diffSec = Math.max(0, Math.floor((nextEntry.date.getTime() - now.getTime()) / 1000));
    const h = String(Math.floor(diffSec / 3600)).padStart(2, '0');
    const m = String(Math.floor((diffSec % 3600) / 60)).padStart(2, '0');
    const s = String(diffSec % 60).padStart(2, '0');

    return {
      activeKey,
      nextLabel: nextEntry.label,
      nextTime: nextEntry.timeStr,
      countdown: `${h}:${m}:${s}`,
    };
  }, [prayerTimes, now]);

  const clockText = now.toLocaleTimeString('tr-TR', {
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  });

  const qiblaBearing = useMemo(
    () => Math.round(calculateQiblaBearing(selectedProvince.lat, selectedProvince.lng)),
    [selectedProvince]
  );

  const relativeQiblaRotation = useMemo(() => {
    if (deviceHeading === null) return qiblaBearing;
    return (qiblaBearing - deviceHeading + 360) % 360;
  }, [qiblaBearing, deviceHeading]);

  const isQiblaAligned = useMemo(() => {
    if (deviceHeading === null) return false;
    const diff = ((qiblaBearing - deviceHeading + 540) % 360) - 180;
    return Math.abs(diff) <= 6;
  }, [qiblaBearing, deviceHeading]);

  const filteredProvinces = useMemo(() => {
    const q = citySearch.trim().toLocaleLowerCase('tr-TR');
    if (!q) return TURKEY_PROVINCES;
    return TURKEY_PROVINCES.filter((p) => p.name.toLocaleLowerCase('tr-TR').includes(q));
  }, [citySearch]);

  const filteredDistricts = useMemo(() => {
    if (!pickerProvince) return [];
    const q = citySearch.trim().toLocaleLowerCase('tr-TR');
    if (!q) return pickerProvince.districts;
    return pickerProvince.districts.filter((d) => d.toLocaleLowerCase('tr-TR').includes(q));
  }, [pickerProvince, citySearch]);

  const handleEnableNotifications = async () => {
    const res = await requestNotificationPermission();
    setNotifStatus(res);
  };

  const handleTestNotificationAndAdhan = async () => {
    if (playingTitle) {
      stopAdhanAudio();
      return;
    }

    let currentPerm = notifStatus;
    if (currentPerm !== 'granted') {
      currentPerm = await requestNotificationPermission();
      setNotifStatus(currentPerm);
    }

    playAdhanAudio('Ezan Sesi Testi');

    if (currentPerm === 'granted') {
      await sendPhoneNotification(
        `Ezan Okunuyor · ${clockText.slice(0, 5)}`,
        `${selectedProvince.name} (${selectedDistrict}) — Kapatmak için bildirimdeki Ezanı Kapat'a basın.`,
        `ezan-test-${Date.now()}`,
        true
      );
    }
  };

  const handleTasbihTap = () => {
    if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
      navigator.vibrate(25);
    }
    setTasbih((t) => ({
      ...t,
      count: t.target > 0 && t.count >= t.target ? 1 : t.count + 1,
    }));
  };

  const handleCustomAudioUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    if (customAudioUrl) {
      URL.revokeObjectURL(customAudioUrl);
    }
    try {
      await saveCustomAudioFile(file);
    } catch {
      // Fallback to in-memory URL if IndexedDB unavailable
    }
    const url = URL.createObjectURL(file);
    setCustomAudioUrl(url);
    setCustomAudioName(file.name);
    setSoundId('custom');
    setStatusMessage(null);
  };

  const handleRemoveCustomAudio = async () => {
    if (customAudioUrl) {
      URL.revokeObjectURL(customAudioUrl);
    }
    setCustomAudioUrl(null);
    setCustomAudioName('');
    if (soundId === 'custom') {
      setSoundId('gercek_ezan');
    }
    await clearCustomAudioFile();
  };

  return (
    <div className="min-h-screen bg-[#06231B] text-[#FAF8F3] pb-24">
      {/* Compact Sticky App Header (keeps <=15% mobile height combined with bottom bar) */}
      <header className="sticky top-0 z-30 border-b border-[#216651] bg-[#06231B]/95 backdrop-blur-md">
        <div className="mx-auto flex max-w-5xl items-center justify-between gap-4 px-4 py-3">
          <div className="flex items-center gap-3">
            <img
              src="/src/assets/images/ezan_app_emblem_1797106439927.jpg"
              alt="EZAN VAKTİ"
              referrerPolicy="no-referrer"
              className="h-9 w-9 rounded-xl border border-[#D4AF37]/40 object-cover"
            />
            <span className="font-display text-2xl font-bold tracking-wide text-[#F3E5AB] whitespace-nowrap">
              EZAN VAKTİ
            </span>
          </div>

          <div className="flex items-center gap-2">
            {!isInstalled && isInstallable && (
              <button
                type="button"
                onClick={install}
                className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl bg-[#D4AF37] px-3.5 py-1.5 text-xs font-bold text-[#06231B] transition hover:bg-[#E5C454] whitespace-nowrap"
              >
                <Download className="h-4 w-4" />
                Telefona Ekle
              </button>
            )}
            {!isInstalled && !isInstallable && isIOS && (
              <button
                type="button"
                onClick={() => setShowIOSInstallModal(true)}
                className="inline-flex min-h-[40px] items-center gap-1.5 rounded-xl border border-[#D4AF37] bg-[#0C3529] px-3 py-1.5 text-xs font-bold text-[#F3E5AB] whitespace-nowrap"
              >
                <Download className="h-4 w-4" />
                Ana Ekrana Ekle
              </button>
            )}
            <button
              type="button"
              onClick={() => fetchAlAdhanTimes(selectedProvince, selectedDistrict, true)}
              aria-label="Vakitleri Yenile"
              className="flex min-h-[40px] min-w-[40px] items-center justify-center rounded-xl border border-[#216651] bg-[#0C3529] text-[#D4AF37] transition hover:border-[#D4AF37]"
            >
              <RefreshCw className={`h-4 w-4 ${loadingTimes ? 'animate-spin' : ''}`} />
            </button>
          </div>
        </div>
      </header>

      {/* Main Content Container */}
      <main className="mx-auto max-w-5xl px-4 py-4 sm:px-6 sm:py-6">
        {/* Offline Notice */}
        {!isOnline && (
          <div className="mb-4 flex items-center gap-2.5 rounded-2xl border border-[#D4AF37]/50 bg-[#2C2109] px-4 py-3 text-sm text-[#F3E5AB]">
            <WifiOff className="h-5 w-5 shrink-0 text-[#D4AF37]" />
            <span>İnternet bağlantısı yok · Kayıtlı namaz vakitleri kullanılıyor.</span>
          </div>
        )}

        {/* Active Ezan Stop Banner */}
        {playingTitle && (
          <div className="mb-4 flex items-center justify-between gap-4 rounded-2xl border border-[#FCA5A5]/40 bg-[#991B1B] px-5 py-4">
            <div>
              <div className="text-lg font-bold text-[#FAF8F3]">Ezan Okunuyor</div>
              <div className="text-sm text-[#FAF8F3]/90">{playingTitle}</div>
            </div>
            <button
              type="button"
              onClick={stopAdhanAudio}
              className="inline-flex min-h-[48px] shrink-0 items-center gap-2 rounded-xl bg-[#FAF8F3] px-5 py-2.5 text-base font-bold text-[#991B1B] transition active:scale-95"
            >
              <Square className="h-4 w-4 fill-current" />
              Ezanı Kapat
            </button>
          </div>
        )}

        {/* TAB 1: ANA EKRAN (VAKİTLER) */}
        {activeTab === 'home' && (
          <div className="grid grid-cols-1 gap-5 lg:grid-cols-12">
            {/* Left / Top Column: Mosque Card, Clock, City, Countdown */}
            <div className="space-y-4 lg:col-span-5">
              {/* Mosque Hero Card */}
              <div className="relative overflow-hidden rounded-3xl border border-[#216651] bg-[#0C3529]">
                <img
                  src="/src/assets/images/mosque_emerald_hero_1797106439923.jpg"
                  alt="Cami manzarası"
                  referrerPolicy="no-referrer"
                  className="h-56 w-full object-cover opacity-75"
                />
                <div className="absolute inset-0 bg-gradient-to-t from-[#06231B] via-[#06231B]/75 to-[#06231B]/30" />

                <div className="relative z-10 -mt-52 p-5">
                  <div className="text-xs font-semibold tracking-widest text-[#F3E5AB]">
                    DİYANET NAMAZ VAKİTLERİ
                  </div>

                  <div className="mt-2 font-mono-tabular text-5xl font-bold tracking-tight text-[#FAF8F3]">
                    {clockText}
                  </div>

                  <div className="mt-2 text-base font-semibold text-[#FAF8F3]">
                    {prayerTimes?.gregorianReadable ||
                      now.toLocaleDateString('tr-TR', {
                        day: 'numeric',
                        month: 'long',
                        year: 'numeric',
                      })}
                  </div>
                  {prayerTimes?.hijriReadable && (
                    <div className="text-sm text-[#F3E5AB]">Hicri: {prayerTimes.hijriReadable}</div>
                  )}

                  <button
                    type="button"
                    onClick={() => {
                      setPickerProvince(null);
                      setCitySearch('');
                      setCityPickerOpen(true);
                    }}
                    className="mt-4 flex min-h-[52px] w-full items-center justify-between rounded-2xl border border-[#D4AF37]/60 bg-[#124637]/95 px-4 py-3 text-left transition hover:border-[#D4AF37]"
                  >
                    <span className="flex items-center gap-2.5 text-base font-bold text-[#FAF8F3]">
                      <MapPin className="h-5 w-5 shrink-0 text-[#D4AF37]" />
                      <span className="truncate">
                        {selectedProvince.name} · {selectedDistrict}
                      </span>
                    </span>
                    <span className="text-sm font-bold text-[#D4AF37] whitespace-nowrap">
                      Değiştir
                    </span>
                  </button>
                </div>
              </div>

              {/* Next Prayer Countdown */}
              <div className="flex items-center justify-between rounded-2xl border-2 border-[#D4AF37] bg-[#124637] px-5 py-4">
                <div>
                  <div className="text-sm text-[#B7CFC6]">Sonraki Vakit</div>
                  <div className="text-2xl font-bold text-[#F3E5AB]">
                    {prayerStatus.nextLabel} · {prayerStatus.nextTime}
                  </div>
                </div>
                <div className="text-right">
                  <div className="text-sm text-[#B7CFC6]">Kalan Süre</div>
                  <div className="font-mono-tabular text-2xl font-bold text-[#FAF8F3]">
                    {prayerStatus.countdown}
                  </div>
                </div>
              </div>

              {/* Phone Notification Prompt Card (when not yet granted) */}
              {notifStatus === 'default' && (
                <div className="flex flex-col gap-3 rounded-2xl border border-[#D4AF37] bg-[#184B3C] p-4 sm:flex-row sm:items-center sm:justify-between">
                  <div className="flex items-start gap-3">
                    <BellRing className="mt-0.5 h-6 w-6 shrink-0 text-[#D4AF37]" />
                    <div>
                      <div className="text-base font-bold text-[#F3E5AB]">
                        Telefona Ezan Bildirimi Gönder
                      </div>
                      <div className="text-sm text-[#FAF8F3]/90">
                        Vakit girdiğinde telefonunuzda bildirim görmek için izin verin.
                      </div>
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={handleEnableNotifications}
                    className="min-h-[46px] shrink-0 rounded-xl bg-[#D4AF37] px-5 py-2.5 text-sm font-bold text-[#06231B] transition hover:bg-[#E5C454] whitespace-nowrap"
                  >
                    Bildirimleri Aç
                  </button>
                </div>
              )}

              {statusMessage && (
                <div className="rounded-xl border border-[#D4AF37]/40 bg-[#2C2109] px-4 py-3 text-sm text-[#F3E5AB]">
                  {statusMessage}
                </div>
              )}
            </div>

            {/* Right / Bottom Column: 6 Prayer Time Rows */}
            <div className="space-y-3 lg:col-span-7">
              {PRAYER_META.map((item) => {
                const isActive = prayerStatus.activeKey === item.key;
                const bellOn = alarms[item.key];
                const timeStr = prayerTimes ? prayerTimes[item.key] : '--:--';

                return (
                  <div
                    key={item.key}
                    className={`flex items-center justify-between rounded-2xl border px-5 py-4 transition ${
                      isActive
                        ? 'border-2 border-[#D4AF37] bg-[#175745]'
                        : 'border-[#216651] bg-[#0C3529]'
                    }`}
                  >
                    <div>
                      <div
                        className={`text-2xl font-bold ${
                          isActive ? 'text-[#F3E5AB]' : 'text-[#FAF8F3]'
                        }`}
                      >
                        {item.label}
                      </div>
                      {isActive ? (
                        <div className="text-sm font-semibold text-[#D4AF37]">Şu anki vakit</div>
                      ) : !item.hasAlarm ? (
                        <div className="text-sm text-[#B7CFC6]">Güneş doğuş vakti</div>
                      ) : null}
                    </div>

                    <div className="flex items-center gap-4">
                      <span
                        className={`font-mono-tabular text-3xl font-bold ${
                          isActive ? 'text-[#F3E5AB]' : 'text-[#FAF8F3]'
                        }`}
                      >
                        {timeStr}
                      </span>

                      {item.hasAlarm ? (
                        <button
                          type="button"
                          onClick={() =>
                            setAlarms((prev) => ({ ...prev, [item.key]: !prev[item.key] }))
                          }
                          aria-label={`${item.label} ezan alarmı`}
                          className={`flex h-12 w-12 items-center justify-center rounded-xl transition ${
                            bellOn
                              ? 'bg-[#D4AF37]/25 text-[#D4AF37]'
                              : 'bg-[#06231B]/80 text-[#B7CFC6]'
                          }`}
                        >
                          {bellOn ? <Bell className="h-6 w-6" /> : <BellOff className="h-6 w-6" />}
                        </button>
                      ) : (
                        <div className="w-12" />
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        )}

        {/* TAB 2: KIBLE PUSULASI */}
        {activeTab === 'qibla' && (
          <div className="mx-auto flex max-w-lg flex-col items-center space-y-6 py-4 text-center">
            <div>
              <h1 className="font-display text-3xl font-bold text-[#F3E5AB]">Kıble Pusulası</h1>
              <p className="mt-1 text-base text-[#B7CFC6]">
                {selectedProvince.name} · {selectedDistrict} için Kıble açısı:{' '}
                <strong className="text-[#FAF8F3]">{qiblaBearing}°</strong>
              </p>
            </div>

            {needsCompassPermission && (
              <button
                type="button"
                onClick={enableIOSCompass}
                className="min-h-[48px] rounded-xl bg-[#D4AF37] px-6 py-3 text-base font-bold text-[#06231B]"
              >
                Canlı Pusulayı Başlat
              </button>
            )}

            <div
              className={`relative flex h-72 w-72 items-center justify-center rounded-full border-4 bg-[#0C3529] transition-colors ${
                isQiblaAligned ? 'border-[#16A34A]' : 'border-[#D4AF37]'
              }`}
            >
              <div
                className="absolute inset-0 transition-transform duration-200"
                style={{ transform: `rotate(${-(deviceHeading ?? 0)}deg)` }}
              >
                <span className="absolute left-1/2 top-3 -translate-x-1/2 text-sm font-bold text-[#D4AF37]">
                  K
                </span>
                <span className="absolute right-4 top-1/2 -translate-y-1/2 text-sm font-bold text-[#B7CFC6]">
                  D
                </span>
                <span className="absolute bottom-3 left-1/2 -translate-x-1/2 text-sm font-bold text-[#B7CFC6]">
                  G
                </span>
                <span className="absolute left-4 top-1/2 -translate-y-1/2 text-sm font-bold text-[#B7CFC6]">
                  B
                </span>
              </div>

              <div
                className="flex h-52 w-10 flex-col items-center justify-start transition-transform duration-200"
                style={{ transform: `rotate(${relativeQiblaRotation}deg)` }}
              >
                <div
                  className={`h-0 w-0 border-x-[14px] border-b-[28px] border-x-transparent ${
                    isQiblaAligned ? 'border-b-[#16A34A]' : 'border-b-[#D4AF37]'
                  }`}
                />
                <div
                  className={`h-20 w-1.5 rounded-full ${
                    isQiblaAligned ? 'bg-[#16A34A]' : 'bg-[#D4AF37]'
                  }`}
                />
              </div>

              <div className="absolute h-5 w-5 rounded-full bg-[#FAF8F3]" />
            </div>

            <div
              className={`w-full rounded-2xl border p-5 ${
                isQiblaAligned
                  ? 'border-[#16A34A] bg-[#16A34A]/20'
                  : 'border-[#216651] bg-[#0C3529]'
              }`}
            >
              <div className="text-xl font-bold text-[#F3E5AB]">
                {isQiblaAligned
                  ? 'Kıble Yönündesiniz'
                  : deviceHeading !== null
                    ? 'Telefonu Yavaşça Çevirin'
                    : `Kıble Açısı: ${qiblaBearing}°`}
              </div>
              <p className="mt-1.5 text-sm leading-relaxed text-[#FAF8F3]/90">
                {deviceHeading !== null
                  ? `Mevcut yönünüz ${Math.round(deviceHeading)}° · Altın ok Kâbe yönünü gösterir.`
                  : `Kuzeyden saat yönünde ${qiblaBearing}° Kâbe yönünü gösterir.`}
              </p>
            </div>
          </div>
        )}

        {/* TAB 3: DİJİTAL TESPİH */}
        {activeTab === 'tasbih' && (
          <div className="mx-auto flex max-w-lg flex-col items-center space-y-6 py-2">
            <div className="w-full text-center">
              <h1 className="font-display text-3xl font-bold text-[#F3E5AB]">Dijital Tespih</h1>
              <div className="mt-4 flex gap-2 overflow-x-auto pb-1">
                {ZIKIR_LIST.map((z, idx) => (
                  <button
                    key={z.name}
                    type="button"
                    onClick={() => setTasbih((t) => ({ ...t, count: 0, zikirIndex: idx }))}
                    className={`min-h-[46px] shrink-0 rounded-xl border px-4 text-sm font-bold whitespace-nowrap transition ${
                      tasbih.zikirIndex === idx
                        ? 'border-[#D4AF37] bg-[#D4AF37] text-[#06231B]'
                        : 'border-[#216651] bg-[#0C3529] text-[#FAF8F3]'
                    }`}
                  >
                    {z.name}
                  </button>
                ))}
              </div>
              <p className="mt-3 text-base text-[#B7CFC6]">
                {ZIKIR_LIST[tasbih.zikirIndex]?.meaning}
              </p>
            </div>

            <button
              type="button"
              onClick={handleTasbihTap}
              className="flex h-60 w-60 flex-col items-center justify-center rounded-full border-4 border-[#D4AF37] bg-[#124637] transition active:scale-95"
            >
              <span className="font-mono-tabular text-6xl font-bold text-[#FAF8F3]">
                {tasbih.count}
              </span>
              {tasbih.target > 0 && (
                <span className="mt-1 text-xl font-semibold text-[#F3E5AB]">
                  / {tasbih.target}
                </span>
              )}
              <span className="mt-3 text-sm font-bold tracking-wider text-[#D4AF37]">
                ÇEKMEK İÇİN DOKUN
              </span>
            </button>

            <div className="w-full space-y-3">
              <div className="grid grid-cols-3 gap-2.5">
                {[
                  { v: 33, label: "33'lü" },
                  { v: 99, label: "99'lu" },
                  { v: 0, label: 'Sınırsız' },
                ].map((opt) => (
                  <button
                    key={opt.v}
                    type="button"
                    onClick={() => setTasbih((t) => ({ ...t, count: 0, target: opt.v }))}
                    className={`min-h-[50px] rounded-xl text-base font-bold transition ${
                      tasbih.target === opt.v
                        ? 'bg-[#D4AF37] text-[#06231B]'
                        : 'border border-[#216651] bg-[#0C3529] text-[#FAF8F3]'
                    }`}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>

              <button
                type="button"
                onClick={() => setTasbih((t) => ({ ...t, count: 0 }))}
                className="min-h-[52px] w-full rounded-xl border border-[#216651] bg-[#0C3529] text-base font-bold text-[#F3E5AB]"
              >
                Sayacı Sıfırla
              </button>
            </div>
          </div>
        )}

        {/* TAB 4: GÜNLÜK DUALAR & HİCRİ TAKVİM */}
        {activeTab === 'duas' && (
          <div className="mx-auto max-w-3xl space-y-4">
            <div className="flex flex-col justify-between gap-3 sm:flex-row sm:items-center">
              <div>
                <h1 className="font-display text-3xl font-bold text-[#F3E5AB]">
                  {duasSubTab === 'duas' ? 'Günlük Dualar' : 'Hicri Takvim ve Dini Günler'}
                </h1>
                {prayerTimes?.hijriReadable && (
                  <p className="text-sm text-[#B7CFC6]">Bugün Hicri: {prayerTimes.hijriReadable}</p>
                )}
              </div>

              <div className="grid grid-cols-2 gap-2 sm:w-72">
                <button
                  type="button"
                  onClick={() => setDuasSubTab('duas')}
                  className={`min-h-[46px] rounded-xl text-sm font-bold ${
                    duasSubTab === 'duas'
                      ? 'bg-[#D4AF37] text-[#06231B]'
                      : 'border border-[#216651] bg-[#0C3529] text-[#FAF8F3]'
                  }`}
                >
                  Günlük Dualar
                </button>
                <button
                  type="button"
                  onClick={() => setDuasSubTab('hijri')}
                  className={`min-h-[46px] rounded-xl text-sm font-bold ${
                    duasSubTab === 'hijri'
                      ? 'bg-[#D4AF37] text-[#06231B]'
                      : 'border border-[#216651] bg-[#0C3529] text-[#FAF8F3]'
                  }`}
                >
                  Hicri Takvim
                </button>
              </div>
            </div>

            {duasSubTab === 'duas' ? (
              <div className="space-y-4">
                {DAILY_DUAS.map((dua) => (
                  <div
                    key={dua.title}
                    className="space-y-3 rounded-2xl border border-[#216651] bg-[#0C3529] p-5"
                  >
                    <div>
                      <h2 className="text-xl font-bold text-[#F3E5AB]">{dua.title}</h2>
                      <p className="text-sm text-[#B7CFC6]">{dua.occasion}</p>
                    </div>
                    <div className="text-right text-2xl leading-loose text-[#FAF8F3]" dir="rtl">
                      {dua.arabic}
                    </div>
                    <p className="text-base leading-relaxed text-[#F3E5AB]/95">
                      Okunuşu: {dua.pronunciation}
                    </p>
                    <p className="text-base leading-relaxed text-[#FAF8F3]">
                      Anlamı: {dua.meaning}
                    </p>
                  </div>
                ))}
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                {HIJRI_HOLIDAYS.map((h) => (
                  <div
                    key={h.name}
                    className="rounded-2xl border border-[#216651] bg-[#0C3529] p-5"
                  >
                    <div className="text-lg font-bold text-[#F3E5AB]">{h.name}</div>
                    <div className="mt-1.5 text-base font-medium text-[#FAF8F3]">
                      {h.gregorian} · {h.hijri}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* TAB 5: AYARLAR */}
        {activeTab === 'settings' && (
          <div className="mx-auto max-w-2xl space-y-5">
            <h1 className="font-display text-3xl font-bold text-[#F3E5AB]">
              Bildirim ve Ezan Ayarları
            </h1>

            {/* Phone Notifications & Home Screen Install */}
            <div className="space-y-4 rounded-2xl border border-[#216651] bg-[#0C3529] p-5">
              <div className="flex items-center justify-between gap-3">
                <div>
                  <h2 className="text-xl font-bold text-[#FAF8F3]">Telefon Bildirimleri</h2>
                  <p className="text-sm text-[#B7CFC6]">
                    {notifStatus === 'granted'
                      ? 'Bildirim izni açık · Ezan çalarken bildirim üzerinden tek tuşla Ezanı Kapat yapabilirsiniz.'
                      : notifStatus === 'denied'
                        ? 'Bildirim izni tarayıcıdan engellenmiş. Tarayıcı ayarlarından açabilirsiniz.'
                        : 'Namaz vakti geldiğinde bildirim almak ve bildirimden ezanı kapatmak için izin verin.'}
                  </p>
                </div>
                {notifStatus === 'granted' && (
                  <CheckCircle2 className="h-7 w-7 shrink-0 text-[#16A34A]" />
                )}
              </div>

              <div className="flex flex-col gap-3 sm:flex-row">
                {notifStatus !== 'granted' && notifStatus !== 'unsupported' && (
                  <button
                    type="button"
                    onClick={handleEnableNotifications}
                    className="min-h-[50px] flex-1 rounded-xl bg-[#D4AF37] px-5 py-3 text-base font-bold text-[#06231B]"
                  >
                    Bildirimleri Aç
                  </button>
                )}
                <button
                  type="button"
                  onClick={handleTestNotificationAndAdhan}
                  className={`flex min-h-[50px] flex-1 items-center justify-center gap-2 rounded-xl px-5 py-3 text-base font-bold transition ${
                    playingTitle
                      ? 'bg-[#B91C1C] text-[#FAF8F3]'
                      : 'border border-[#D4AF37] bg-[#124637] text-[#F3E5AB]'
                  }`}
                >
                  {playingTitle ? (
                    <>
                      <Square className="h-5 w-5 fill-current" /> Ezanı Kapat
                    </>
                  ) : (
                    <>
                      <Play className="h-5 w-5" /> Ezan Çal ve Bildirimden Kapat
                    </>
                  )}
                </button>
              </div>

              {!isInstalled && (isInstallable || isIOS) && (
                <button
                  type="button"
                  onClick={() => (isInstallable ? void install() : setShowIOSInstallModal(true))}
                  className="flex min-h-[50px] w-full items-center justify-center gap-2 rounded-xl bg-[#D4AF37] px-5 py-3 text-base font-bold text-[#06231B]"
                >
                  <Download className="h-5 w-5" />
                  Uygulamayı Telefon Ana Ekranına Ekle
                </button>
              )}
            </div>

            {/* Sound Selection & Volume */}
            <div className="space-y-4 rounded-2xl border border-[#216651] bg-[#0C3529] p-5">
              <h2 className="text-xl font-bold text-[#FAF8F3]">Ezan Sesi Seçimi</h2>

              <div className="space-y-2.5">
                {ADHAN_SOUNDS.map((sound) => (
                  <button
                    key={sound.id}
                    type="button"
                    onClick={() => setSoundId(sound.id)}
                    className={`flex min-h-[52px] w-full items-center justify-between rounded-xl border px-4 py-3 text-left text-base transition ${
                      soundId === sound.id
                        ? 'border-[#D4AF37] bg-[#124637] font-bold text-[#F3E5AB]'
                        : 'border-[#216651] bg-[#06231B] text-[#FAF8F3]'
                    }`}
                  >
                    <span>{sound.title}</span>
                    <span className="text-sm font-bold text-[#D4AF37]">
                      {soundId === sound.id ? 'Seçili' : 'Seç'}
                    </span>
                  </button>
                ))}

                <div className="flex items-center gap-2">
                  <label
                    className={`flex min-h-[52px] flex-1 cursor-pointer items-center justify-between rounded-xl border px-4 py-3 text-base transition ${
                      soundId === 'custom'
                        ? 'border-[#D4AF37] bg-[#124637] font-bold text-[#F3E5AB]'
                        : 'border-[#216651] bg-[#06231B] text-[#FAF8F3]'
                    }`}
                  >
                    <span className="flex items-center gap-2.5 truncate">
                      <Upload className="h-5 w-5 shrink-0 text-[#D4AF37]" />
                      <span className="truncate">
                        {customAudioName
                          ? `Kayıtlı Ezan: ${customAudioName}`
                          : 'Telefondan Ezan Sesi Ekle (MP3)'}
                      </span>
                    </span>
                    <input
                      type="file"
                      accept="audio/*,.mp3,.m4a,.wav,.ogg,.aac,.opus"
                      onChange={handleCustomAudioUpload}
                      className="hidden"
                    />
                  </label>
                  {customAudioName && (
                    <button
                      type="button"
                      onClick={handleRemoveCustomAudio}
                      aria-label="Eklenen ezan sesini kaldır"
                      className="flex h-[52px] w-[52px] shrink-0 items-center justify-center rounded-xl border border-[#216651] bg-[#06231B] text-[#B7CFC6] hover:border-[#D4AF37] hover:text-[#FAF8F3]"
                    >
                      <X className="h-5 w-5" />
                    </button>
                  )}
                </div>
              </div>

              <div className="pt-2">
                <div className="mb-2 flex items-center justify-between text-base text-[#FAF8F3]">
                  <span className="flex items-center gap-2">
                    <Volume2 className="h-5 w-5 text-[#D4AF37]" />
                    Ses Seviyesi
                  </span>
                  <span className="font-mono-tabular font-bold text-[#F3E5AB]">
                    {Math.round(volume * 100)}%
                  </span>
                </div>
                <input
                  type="range"
                  min={0.1}
                  max={1}
                  step={0.05}
                  value={volume}
                  onChange={(e) => setVolume(Number(e.target.value))}
                  className="h-3 w-full accent-[#D4AF37]"
                />
              </div>
            </div>

            {/* Per-Prayer Toggles */}
            <div className="space-y-3 rounded-2xl border border-[#216651] bg-[#0C3529] p-5">
              <h2 className="text-xl font-bold text-[#FAF8F3]">Hangi Vakitlerde Ezan Çalsın?</h2>
              {PRAYER_META.filter((p) => p.hasAlarm).map((item) => {
                const checked = alarms[item.key];
                return (
                  <div
                    key={item.key}
                    className="flex min-h-[52px] items-center justify-between border-b border-[#184B3C] py-2 last:border-b-0"
                  >
                    <span className="text-lg font-semibold text-[#FAF8F3]">
                      {item.label} Ezanı
                    </span>
                    <button
                      type="button"
                      onClick={() => setAlarms((prev) => ({ ...prev, [item.key]: !prev[item.key] }))}
                      className={`min-h-[42px] min-w-[84px] rounded-xl px-4 text-sm font-bold transition ${
                        checked
                          ? 'bg-[#D4AF37] text-[#06231B]'
                          : 'border border-[#216651] bg-[#06231B] text-[#B7CFC6]'
                      }`}
                    >
                      {checked ? 'Açık' : 'Kapalı'}
                    </button>
                  </div>
                );
              })}
            </div>
          </div>
        )}
      </main>

      {/* Fixed Bottom Tab Navigation */}
      <nav className="fixed bottom-0 left-0 right-0 z-40 border-t border-[#216651] bg-[#0C3529]/95 backdrop-blur-md">
        <div className="mx-auto grid max-w-5xl grid-cols-5">
          {(
            [
              { id: 'home', label: 'Vakitler', icon: Home },
              { id: 'qibla', label: 'Kıble', icon: Compass },
              { id: 'tasbih', label: 'Tespih', icon: Hand },
              { id: 'duas', label: 'Dualar', icon: BookOpen },
              { id: 'settings', label: 'Ayarlar', icon: Settings },
            ] as const
          ).map((tab) => {
            const Icon = tab.icon;
            const active = activeTab === tab.id;
            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => setActiveTab(tab.id)}
                className={`flex min-h-[62px] flex-col items-center justify-center gap-1 py-2 text-xs font-bold transition ${
                  active ? 'text-[#D4AF37]' : 'text-[#B7CFC6] hover:text-[#FAF8F3]'
                }`}
              >
                <Icon className="h-6 w-6" />
                <span className="whitespace-nowrap">{tab.label}</span>
              </button>
            );
          })}
        </div>
      </nav>

      {/* City / District Full-Screen Selector */}
      {cityPickerOpen && (
        <div className="fixed inset-0 z-50 flex flex-col bg-[#06231B] p-4 sm:p-6">
          <div className="mx-auto flex w-full max-w-2xl flex-1 flex-col overflow-hidden">
            <div className="flex items-center justify-between border-b border-[#216651] pb-4">
              <div>
                <h2 className="text-2xl font-bold text-[#F3E5AB]">
                  {pickerProvince ? `${pickerProvince.name} İlçeleri` : 'İl Seçiniz (81 İl)'}
                </h2>
                <p className="text-sm text-[#B7CFC6]">
                  Seçili: {selectedProvince.name} · {selectedDistrict}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setCityPickerOpen(false)}
                className="flex h-12 w-12 items-center justify-center rounded-xl bg-[#0C3529] text-[#FAF8F3]"
              >
                <X className="h-6 w-6" />
              </button>
            </div>

            {pickerProvince && (
              <button
                type="button"
                onClick={() => {
                  setPickerProvince(null);
                  setCitySearch('');
                }}
                className="mt-3 self-start text-base font-bold text-[#D4AF37]"
              >
                ← Tüm İllere Geri Dön
              </button>
            )}

            <div className="relative mt-3">
              <Search className="absolute left-3.5 top-3.5 h-5 w-5 text-[#D4AF37]" />
              <input
                type="text"
                value={citySearch}
                onChange={(e) => setCitySearch(e.target.value)}
                placeholder={pickerProvince ? 'İlçe ara...' : 'İl ara (ör: Ankara, İzmir)...'}
                className="min-h-[48px] w-full rounded-xl border border-[#216651] bg-[#0C3529] pl-11 pr-4 text-base text-[#FAF8F3] placeholder:text-[#B7CFC6]/70 focus:border-[#D4AF37] focus:outline-none"
              />
            </div>

            <div className="mt-4 flex-1 space-y-2 overflow-y-auto pr-1">
              {!pickerProvince
                ? filteredProvinces.map((prov) => (
                    <button
                      key={prov.plate}
                      type="button"
                      onClick={() => {
                        setPickerProvince(prov);
                        setCitySearch('');
                      }}
                      className="flex min-h-[54px] w-full items-center justify-between rounded-xl border border-[#216651] bg-[#0C3529] px-4 py-3 text-left text-lg font-semibold text-[#FAF8F3] hover:border-[#D4AF37]"
                    >
                      <span>
                        {String(prov.plate).padStart(2, '0')} · {prov.name}
                      </span>
                      <span className="text-sm text-[#B7CFC6]">{prov.districts.length} ilçe</span>
                    </button>
                  ))
                : filteredDistricts.map((dist) => (
                    <button
                      key={dist}
                      type="button"
                      onClick={() => {
                        setSelectedProvince(pickerProvince);
                        setSelectedDistrict(dist);
                        setCityPickerOpen(false);
                      }}
                      className="flex min-h-[54px] w-full items-center justify-between rounded-xl border border-[#216651] bg-[#0C3529] px-4 py-3 text-left text-lg font-semibold text-[#FAF8F3] hover:border-[#D4AF37]"
                    >
                      <span>{dist}</span>
                      <span className="text-sm font-bold text-[#D4AF37]">Seç</span>
                    </button>
                  ))}
            </div>
          </div>
        </div>
      )}

      {/* iOS Safari Home Screen Install Modal */}
      {showIOSInstallModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4 backdrop-blur-sm">
          <div className="w-full max-w-sm rounded-2xl border border-[#D4AF37] bg-[#0C3529] p-6">
            <h3 className="text-xl font-bold text-[#F3E5AB]">iPhone Ana Ekranına Ekle</h3>
            <p className="mt-3 space-y-2 text-base leading-relaxed text-[#FAF8F3]">
              1. Safari alt menüsündeki <strong>Paylaş</strong> simgesine dokunun.
              <br />
              2. Aşağı kaydırıp <strong>Ana Ekrana Ekle</strong> seçeneğine dokunun.
            </p>
            <button
              type="button"
              onClick={() => setShowIOSInstallModal(false)}
              className="mt-5 min-h-[48px] w-full rounded-xl bg-[#D4AF37] text-base font-bold text-[#06231B]"
            >
              Tamam
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
