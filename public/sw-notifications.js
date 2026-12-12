function notifyClientsToStop() {
  try {
    if (typeof BroadcastChannel !== 'undefined') {
      const ch = new BroadcastChannel('ezan-vakti-control');
      ch.postMessage({ type: 'STOP_ADHAN' });
      ch.close();
    }
  } catch (e) {
    // ignore BroadcastChannel failures
  }

  return self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then((clients) => {
    for (const client of clients) {
      client.postMessage({ type: 'STOP_ADHAN' });
    }
    return clients;
  });
}

self.addEventListener('notificationclick', (event) => {
  const action = event.action;
  event.notification.close();

  if (action === 'stop-ezan') {
    event.waitUntil(notifyClientsToStop());
    return;
  }

  // Clicking the notification body opens/focuses the app (and stops ezan if tagged)
  event.waitUntil(
    notifyClientsToStop().then((clients) => {
      if (clients && clients.length > 0 && 'focus' in clients[0]) {
        return clients[0].focus();
      }
      if (self.clients.openWindow) {
        return self.clients.openWindow('/');
      }
      return undefined;
    })
  );
});

self.addEventListener('notificationclose', (event) => {
  const tag = event.notification && event.notification.tag;
  if (tag && tag.startsWith('ezan-')) {
    event.waitUntil(notifyClientsToStop());
  }
});
