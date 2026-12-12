export type PhoneNotificationStatus = NotificationPermission | 'unsupported';

export function getNotificationStatus(): PhoneNotificationStatus {
  if (typeof window === 'undefined' || !('Notification' in window)) {
    return 'unsupported';
  }
  return Notification.permission;
}

interface ExtendedNotificationOptions extends NotificationOptions {
  vibrate?: number[];
  renotify?: boolean;
  actions?: Array<{ action: string; title: string }>;
}

export async function sendPhoneNotification(
  title: string,
  body: string,
  tag = 'ezan-playing',
  withStopAction = true
): Promise<boolean> {
  if (typeof window === 'undefined' || !('Notification' in window)) {
    return false;
  }
  if (Notification.permission !== 'granted') {
    return false;
  }

  const options: ExtendedNotificationOptions = {
    body,
    icon: '/pwa-192x192.png',
    badge: '/pwa-192x192.png',
    tag,
    requireInteraction: withStopAction,
    vibrate: [400, 200, 400, 200, 400],
    renotify: true,
    ...(withStopAction
      ? {
          actions: [
            {
              action: 'stop-ezan',
              title: 'Ezanı Kapat',
            },
          ],
        }
      : {}),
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
    // Fall back to standard Notification constructor (without actions)
  }

  try {
    const basicOptions: NotificationOptions = {
      body,
      icon: '/pwa-192x192.png',
      tag,
      requireInteraction: withStopAction,
    };
    const n = new Notification(title, basicOptions);
    if (withStopAction) {
      n.onclick = () => {
        window.dispatchEvent(new CustomEvent('ezan-stop-requested'));
        n.close();
      };
    }
    return true;
  } catch {
    return false;
  }
}

export async function closeAdhanNotifications(): Promise<void> {
  try {
    if ('serviceWorker' in navigator) {
      const registration = await navigator.serviceWorker.ready;
      const list = await registration.getNotifications();
      for (const n of list) {
        if (n.tag && n.tag.startsWith('ezan-')) {
          n.close();
        }
      }
    }
  } catch {
    // ignore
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
        'Vakit girdiğinde bildirim üzerinden Ezanı Kapat düğmesiyle sesi kapatabilirsiniz.',
        'ezan-welcome',
        false
      );
    }
    return result;
  } catch {
    return Notification.permission;
  }
}
