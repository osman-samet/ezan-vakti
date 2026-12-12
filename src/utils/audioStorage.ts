const DB_NAME = 'ezan_vakti_audio_db';
const STORE_NAME = 'custom_sounds';
const KEY_ACTIVE = 'user_ezan_mp3';

export interface StoredCustomAudio {
  name: string;
  blob: Blob;
  savedAt: number;
}

function openAudioDb(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, 1);
    request.onupgradeneeded = () => {
      const db = request.result;
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME);
      }
    };
    request.onsuccess = () => resolve(request.result);
    request.onerror = () => reject(request.error);
  });
}

export async function saveCustomAudioFile(file: File): Promise<StoredCustomAudio> {
  const db = await openAudioDb();
  const payload: StoredCustomAudio = {
    name: file.name,
    blob: file,
    savedAt: Date.now(),
  };
  await new Promise<void>((resolve, reject) => {
    const tx = db.transaction(STORE_NAME, 'readwrite');
    tx.objectStore(STORE_NAME).put(payload, KEY_ACTIVE);
    tx.oncomplete = () => resolve();
    tx.onerror = () => reject(tx.error);
  });
  return payload;
}

export async function loadCustomAudioFile(): Promise<StoredCustomAudio | null> {
  try {
    const db = await openAudioDb();
    return await new Promise<StoredCustomAudio | null>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readonly');
      const req = tx.objectStore(STORE_NAME).get(KEY_ACTIVE);
      req.onsuccess = () => resolve((req.result as StoredCustomAudio) || null);
      req.onerror = () => reject(req.error);
    });
  } catch {
    return null;
  }
}

export async function clearCustomAudioFile(): Promise<void> {
  try {
    const db = await openAudioDb();
    await new Promise<void>((resolve, reject) => {
      const tx = db.transaction(STORE_NAME, 'readwrite');
      tx.objectStore(STORE_NAME).delete(KEY_ACTIVE);
      tx.oncomplete = () => resolve();
      tx.onerror = () => reject(tx.error);
    });
  } catch {
    // ignore
  }
}
