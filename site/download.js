// Подставляет в кнопки [data-apk] прямую ссылку на APK последнего релиза, версию и размер.
// Без JS или при ошибке API кнопка ведёт на страницу последнего релиза.
(async () => {
  const buttons = document.querySelectorAll('[data-apk]');
  if (!buttons.length) return;
  try {
    const res = await fetch('https://api.github.com/repos/ivanosh/TabexTracker/releases/latest', {
      headers: { Accept: 'application/vnd.github+json' },
    });
    if (!res.ok) return;
    const release = await res.json();
    const apk = (release.assets || []).find((a) => a.name.toLowerCase().endsWith('.apk'));
    if (!apk) return;
    const size = (apk.size / 1048576).toFixed(1);
    buttons.forEach((b) => {
      b.href = apk.browser_download_url;
      const label = b.querySelector('[data-ver]');
      if (label) label.textContent = `v${release.tag_name} · ${size} MB`;
    });
  } catch (e) {
    /* оставляем ссылку на страницу релиза */
  }
})();
