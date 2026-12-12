export type PhoneNotificationStatus = NotificationPermission | 'unsupported';

export function getNotificationStatus(): PhoneNotificationStatus {
  if (typeof window === 'undefined' || !('Notification' in window)) {
    return 'unsupported';
  }
  return Notification.permission;
}

export async function sendPhoneNotification(
  title: string,
  body: string,
  tag = 'ezan-vakti'
): Promise<boolean> {
  if (typeof window === 'undefined' || !('Notification' in window)) {
    return false;
  }
  if (Notification.permission !== 'granted') {
    return false;
  }

  const options: NotificationOptions & { vibrate?: number[]; renotify?: boolean } = {
    body,
    icon: '/pwa-192x192.png',
    badge: '/pwa-192x192.png',
    tag,
    requireInteraction: true,
    vibrate: [400, 200, 400, 200, 400],
    renotify: true,
  };

  try {
    if ('serviceWorker' in navigator) {
      const registration = await navigator.serviceWorker.ready;
      if (registration && typeof registration.showNotification === 'function') {
        await registration.showNotification(title, options);
        return true;
      }
    }
  } catch {
    // Fall back to standard Notification constructor
  }

  try {
    new Notification(title, options);
    return true;
  } catch {
    return false;
  }
}

export async function requestNotificationPermission(): Promise<PhoneNotificationStatus> {
  if (typeof window === 'undefined' || !('Notification' in window)) {
    return 'unsupported';
  }
  try {
    const result = await Notification.requestPermission();
    if (result === 'granted') {
      await sendPhoneNotification(
        'EZAN VAKTİ Bildirimleri Açık',
        'Namaz vakitleri geldiğinde telefonunuza bildirim gönderilecektir.',
        'ezan-vakti-welcome'
      );
    }
    return result;
  } catch {
    return Notification.permission;
  }
}
