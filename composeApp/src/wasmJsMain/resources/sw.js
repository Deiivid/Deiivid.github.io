// Service worker del portfolio: hace casi instantáneas las visitas repetidas.
// GitHub Pages solo deja 10 minutos de caché; esto guarda la app en el navegador.
//
// - .wasm con hash en el nombre: nunca cambian, se sirven de caché para siempre.
// - Imágenes y tipografías: de caché al momento y se refrescan por detrás.
// - HTML, JS y todo lo demás: red primero (petición condicional, barata con 304)
//   y caché solo si no hay red. Así un despliegue nuevo se ve en la siguiente carga.

const CACHE = 'portfolio-v1';
const WASM_CON_HASH = /\/[0-9a-f]{16,}\.wasm$/;
const RECURSO = /\/composeResources\//;
const WASM_GUARDADOS = 4;

self.addEventListener('install', () => self.skipWaiting());

self.addEventListener('activate', (evento) => {
  evento.waitUntil((async () => {
    for (const nombre of await caches.keys()) {
      // Solo las nuestras: Compose tiene su propia caché (compose_web_resources_cache).
      if (nombre.startsWith('portfolio-') && nombre !== CACHE) await caches.delete(nombre);
    }
    await self.clients.claim();
  })());
});

// La primera visita aún no pasa por aquí: la página nos manda lo que ya ha
// descargado y lo guardamos (sale de la caché HTTP, sin volver a la red).
self.addEventListener('message', (evento) => {
  const urls = (evento.data && evento.data.guarda) || [];
  evento.waitUntil((async () => {
    const cache = await caches.open(CACHE);
    for (const texto of urls) {
      const url = new URL(texto, self.location.href);
      if (url.origin !== self.location.origin) continue;
      if (!WASM_CON_HASH.test(url.pathname) && !RECURSO.test(url.pathname)) continue;
      if (await cache.match(url.href, { ignoreSearch: true })) continue;
      try {
        const respuesta = await fetch(url.href);
        if (respuesta.ok) await cache.put(url.href, respuesta);
      } catch (error) { /* sin red: se guardará en la próxima visita */ }
    }
    await podaWasm(cache);
  })());
});

self.addEventListener('fetch', (evento) => {
  const peticion = evento.request;
  if (peticion.method !== 'GET') return;
  const url = new URL(peticion.url);
  if (url.origin !== self.location.origin) return;

  if (WASM_CON_HASH.test(url.pathname)) {
    evento.respondWith(primeroCache(peticion, true));
  } else if (RECURSO.test(url.pathname)) {
    evento.respondWith(cacheYRefresca(peticion, evento));
  } else {
    evento.respondWith(primeroRed(peticion));
  }
});

async function primeroCache(peticion, esWasm) {
  const cache = await caches.open(CACHE);
  const guardada = await cache.match(peticion, { ignoreSearch: true });
  if (guardada) return guardada;
  const respuesta = await fetch(peticion);
  if (respuesta.ok) {
    await cache.put(peticion, respuesta.clone());
    if (esWasm) podaWasm(cache);
  }
  return respuesta;
}

async function cacheYRefresca(peticion, evento) {
  const cache = await caches.open(CACHE);
  const guardada = await cache.match(peticion, { ignoreSearch: true });
  const deRed = fetch(peticion).then(async (respuesta) => {
    if (respuesta.ok) await cache.put(peticion, respuesta.clone());
    return respuesta;
  });
  if (guardada) {
    evento.waitUntil(deRed.catch(() => {}));
    return guardada;
  }
  return deRed;
}

async function primeroRed(peticion) {
  const cache = await caches.open(CACHE);
  try {
    const respuesta = await fetch(peticion, { cache: 'no-cache' });
    if (respuesta.ok) await cache.put(peticion, respuesta.clone());
    return respuesta;
  } catch (error) {
    const guardada = await cache.match(peticion, { ignoreSearch: peticion.mode === 'navigate' });
    if (guardada) return guardada;
    throw error;
  }
}

// Deja solo los últimos .wasm: los de despliegues antiguos no se volverán a pedir.
async function podaWasm(cache) {
  const wasm = (await cache.keys()).filter((p) => WASM_CON_HASH.test(new URL(p.url).pathname));
  for (const sobrante of wasm.slice(0, Math.max(0, wasm.length - WASM_GUARDADOS))) {
    await cache.delete(sobrante);
  }
}
