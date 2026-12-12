import turkeyCitiesRaw from './turkeyCities.json';

export interface ProvinceItem {
  plate: number;
  name: string;
  lat: number;
  lng: number;
  districts: string[];
}

export type PrayerKey = 'sabah' | 'gunes' | 'ogle' | 'ikindi' | 'aksam' | 'yatsi';

export interface PrayerTimesRecord {
  dateKey: string;
  gregorianReadable: string;
  hijriReadable: string;
  province: string;
  district: string;
  sabah: string;
  gunes: string;
  ogle: string;
  ikindi: string;
  aksam: string;
  yatsi: string;
}

export const TURKEY_PROVINCES: ProvinceItem[] = turkeyCitiesRaw as ProvinceItem[];

export const PRAYER_META: Array<{ key: PrayerKey; label: string; hasAlarm: boolean }> = [
  { key: 'sabah', label: 'Sabah', hasAlarm: true },
  { key: 'gunes', label: 'Güneş', hasAlarm: false },
  { key: 'ogle', label: 'Öğle', hasAlarm: true },
  { key: 'ikindi', label: 'İkindi', hasAlarm: true },
  { key: 'aksam', label: 'Akşam', hasAlarm: true },
  { key: 'yatsi', label: 'Yatsı', hasAlarm: true },
];

export const ADHAN_SOUNDS = [
  { id: 'gercek_ezan', title: 'Gerçek Ezan Kaydı (Varsayılan)', src: '/assets/aistudio/baab3a1b17ef_edd0dea1.mp3' },
  { id: 'klasik', title: 'İstanbul Hicaz Makamı', src: '/audio/ezan_klasik.mp3' },
  { id: 'sabah', title: 'Sabah Saba Makamı', src: '/audio/ezan_sabah.mp3' },
  { id: 'mekke', title: 'Mekke Rast Esintisi', src: '/audio/ezan_mekke.mp3' },
];

export const ZIKIR_LIST = [
  { name: 'Sübhanallah', meaning: 'Allah tüm noksanlıklardan münezzehtir' },
  { name: 'Elhamdülillah', meaning: 'Hamd yalnızca Allah’a mahsustur' },
  { name: 'Allahu Ekber', meaning: 'Allah en büyüktür' },
  { name: 'Lâ ilâhe illallah', meaning: 'Allah’tan başka ilah yoktur' },
];

export const DAILY_DUAS = [
  {
    title: 'Ezan Duası',
    occasion: 'Ezan okunduktan sonra okunur',
    arabic: 'اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ',
    pronunciation: 'Allâhümme Rabbe hâzihid-da’vetit-tâmmeh ves-salâtil-kâimeh, âti Muhammedenil-vesîlete vel-fadîleh.',
    meaning: 'Ey bu eksiksiz davetin ve kılınacak namazın Rabbi olan Allah’ım! Muhammed’e vesileyi ve fazileti ver.',
  },
  {
    title: 'Sıkıntı ve Huzur Duası',
    occasion: 'Gönül ferahlığı için',
    arabic: 'رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي',
    pronunciation: 'Rabbişrah lî sadrî ve yessir lî emrî.',
    meaning: 'Rabbim! Göğsüme genişlik ver ve işimi bana kolaylaştır.',
  },
  {
    title: 'Şifa ve Afiyet Duası',
    occasion: 'Hastalık ve halsizlik anında',
    arabic: 'اللَّهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ اشْفِ أَنْتَ الشَّافِي لَا شِفَاءَ إِلَّا شِفَاؤُكَ',
    pronunciation: 'Allâhümme Rabben-nâs ezhibil-be’se işfi enteş-şâfî lâ şifâe illâ şifâük.',
    meaning: 'Ey insanların Rabbi olan Allah’ım! Acıyı gider, şifa ver. Şifa veren ancak Sensin.',
  },
];

export const HIJRI_HOLIDAYS = [
  { name: 'Üç Ayların Başlangıcı', hijri: '1 Receb 1448', gregorian: '11 Aralık 2026' },
  { name: 'Regaip Kandili', hijri: '2 Receb 1448', gregorian: '12 Aralık 2026' },
  { name: 'Miraç Kandili', hijri: '27 Receb 1448', gregorian: '5 Ocak 2027' },
  { name: 'Berat Kandili', hijri: '15 Şaban 1448', gregorian: '24 Ocak 2027' },
  { name: 'Ramazan Başlangıcı', hijri: '1 Ramazan 1448', gregorian: '9 Şubat 2027' },
  { name: 'Kadir Gecesi', hijri: '27 Ramazan 1448', gregorian: '7 Mart 2027' },
];

export const HIJRI_MONTHS_TR: Record<number, string> = {
  1: 'Muharrem',
  2: 'Safer',
  3: 'Rebiülevvel',
  4: 'Rebiülahir',
  5: 'Cemaziyelevvel',
  6: 'Cemaziyelahir',
  7: 'Receb',
  8: 'Şaban',
  9: 'Ramazan',
  10: 'Şevval',
  11: 'Zilkade',
  12: 'Zilhicce',
};

export const GREGORIAN_MONTHS_TR: Record<number, string> = {
  1: 'Ocak',
  2: 'Şubat',
  3: 'Mart',
  4: 'Nisan',
  5: 'Mayıs',
  6: 'Haziran',
  7: 'Temmuz',
  8: 'Ağustos',
  9: 'Eylül',
  10: 'Ekim',
  11: 'Kasım',
  12: 'Aralık',
};

export function calculateQiblaBearing(lat: number, lng: number): number {
  const kaabaLat = (21.4225 * Math.PI) / 180;
  const kaabaLng = (39.8262 * Math.PI) / 180;
  const phi = (lat * Math.PI) / 180;
  const lambda = (lng * Math.PI) / 180;
  const dLambda = kaabaLng - lambda;
  const y = Math.sin(dLambda) * Math.cos(kaabaLat);
  const x = Math.cos(phi) * Math.sin(kaabaLat) - Math.sin(phi) * Math.cos(kaabaLat) * Math.cos(dLambda);
  return ((Math.atan2(y, x) * 180) / Math.PI + 360) % 360;
}

export function normalizeTrForApi(value: string): string {
  return value
    .replace(/İ/g, 'I')
    .replace(/ı/g, 'i')
    .replace(/Ş/g, 'S')
    .replace(/ş/g, 's')
    .replace(/Ğ/g, 'G')
    .replace(/ğ/g, 'g')
    .replace(/Ü/g, 'U')
    .replace(/ü/g, 'u')
    .replace(/Ö/g, 'O')
    .replace(/ö/g, 'o')
    .replace(/Ç/g, 'C')
    .replace(/ç/g, 'c');
}
